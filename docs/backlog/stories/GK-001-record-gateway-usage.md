# GK-001: Record gateway usage and let us query a tenant's traffic summary

| Field | Value |
|---|---|
| Epic | Event pipeline & analytics |
| Priority | P0 |
| Size | L |
| Status | To Do |
| Depends on | none |

## User story

As the **GateKeeper platform team**, I want **every request the gateway proxies to be
recorded accurately in our analytics service**, so that **we can show tenants their API
usage and later bill them by usage**.

## Background

The gateway already emits a usage event for every request it handles, but nothing
consumes those events yet, so we currently have no usage data at all. Sales wants to
offer usage-based pricing next quarter, so **accuracy matters more than speed**:
overcounting a tenant's traffic means overbilling them, which is a trust problem. We
accept that a small number of events can be lost if the messaging system itself is
down when the gateway tries to publish (this is existing, accepted gateway
behaviour). We do **not** accept losses or double-counting caused by our own
services restarting, crashing or retrying.

## In scope

- The analytics service picks up the gateway's usage events and stores one usage
  record per proxied request.
- A usage-summary endpoint on the analytics service for one tenant over a time range.
- Automatic deletion of usage records older than the retention period.

## Out of scope

- Authentication/authorisation for the analytics endpoint. Assume it only runs
  locally for now; a later story will secure it.
- Dashboards, UI or charts.
- Billing calculations.
- Requests for which the gateway found no matching route (the gateway doesn't emit
  events for these today; don't change that).
- Any change to how the gateway publishes events, unless it is needed to meet an
  acceptance criterion below (if so, explain why in the design note).

## Acceptance criteria

1. **Recording.** **Given** a request is proxied through the gateway, **when** the
   analytics service is healthy, **then** within 5 seconds a usage record exists
   containing: tenant, upstream, route, HTTP method, the registered route pattern,
   the actual request path, response status code, latency, and the time the gateway
   handled the request.
2. **Disabled routes are recorded.** **Given** a route is disabled and a consumer calls
   it, **then** the request is recorded with the status the consumer received.
3. **No double counting.** **Given** the same usage event is delivered to the analytics
   service more than once (for any reason), **then** it is counted exactly once in
   stored records and in the summary.
4. **Analytics service downtime.** **Given** the analytics service is stopped for 10
   minutes while the gateway keeps serving traffic, **then** gateway responses and
   latency are unaffected, **and** once the analytics service restarts, every event
   published during the downtime is recorded exactly once.
5. **Crash mid-processing.** **Given** the analytics service is killed abruptly
   (`kill -9`) while processing a steady stream of events, **when** it restarts,
   **then** no event is lost and none is counted twice.
6. **Storage outage.** **Given** the analytics database is unavailable for 2 minutes,
   **then** no events are lost or duplicated, and recording resumes by itself within
   30 seconds of the database coming back, with no manual intervention.
7. **Bad events don't block good ones.** **Given** an event arrives that can't be
   understood (malformed or missing required fields), **then** later valid events keep
   being recorded without delay, **and** the bad event is kept somewhere an engineer
   can inspect and replay it later. It must not be silently discarded. A warning is
   logged with enough detail to find it.
8. **Scaling out.** **Given** two analytics-service instances run at the same time,
   **then** every event is still recorded exactly once, **and** both instances share
   the work. **When** one instance is stopped, **then** the other takes over its share
   within 1 minute without losing events.
9. **Usage summary.** **Given** a tenant slug and a `from`/`to` time range (ISO-8601,
   UTC), **when** the summary endpoint is called, **then** it returns for that tenant
   and range:
   - total request count
   - counts grouped by status class (2xx, 3xx, 4xx, 5xx)
   - average latency in ms
   - the same three figures broken down per upstream

   Time is the moment the **gateway** handled the request, not the moment analytics
   processed it. So events processed late after an outage (AC 4) count in the
   period they actually happened.
10. **Summary validation.** **Given** `from` is not before `to`, the range exceeds 31
    days, or a parameter is missing or malformed, **then** the endpoint returns `400`
    with a clear error message. **Given** an unknown tenant or a range with no
    traffic, **then** it returns `200` with zero counts (not an error).
11. **Retention.** Usage records older than **30 days** (by gateway handling time) are
    removed automatically, without a manual job or downtime.

## Non-functional requirements

- **Freshness:** 95% of events are recorded within 5 s of the gateway handling the request.
- **Throughput:** a single analytics instance sustains at least **300 events/second**
  on a developer laptop without falling further and further behind.
- **Query performance:** the summary endpoint responds in **under 1 second** for a
  tenant with **1 million** usage records in the requested range.
- **Gateway isolation:** nothing in this story may add latency to proxied requests or
  make the gateway fail when the analytics service or its database is down.

## Open questions (engineer decides, documents trade-off)

- What exactly makes two deliveries "the same event"? Document the rule you rely on
  and what would break it.
- How will you *prove* AC 3, 5 and 8? PM wants a repeatable test or script, not a
  one-off manual check.
- What should happen to a bad event once it has been fixed and replayed? Is replaying
  it safe if it was somehow recorded already?

## Definition of done

- All acceptance criteria are demonstrably met, with automated tests where practical.
- The failure scenarios (AC 4–8) have either automated tests or a written,
  repeatable manual test procedure checked into the repo.
- A load-test script or procedure that demonstrates the throughput and query NFRs,
  with the numbers you measured.
- A short design note (commit/PR description or `docs/`) explaining the approach,
  the alternatives you considered and the trade-offs.
