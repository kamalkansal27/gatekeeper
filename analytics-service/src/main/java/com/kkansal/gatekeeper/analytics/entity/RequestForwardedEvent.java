package com.kkansal.gatekeeper.analytics.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.UUID;

@Document(collation = "request-forwarded-events")
public record RequestForwardedEvent(

        @Id
        String id,
        UUID eventId,
        Instant timestamp,
        UUID tenantId,
        String tenantSlug,
        UUID upstreamId,
        String upstreamSlug,
        UUID routeId,
        String httpMethod,
        String registeredPath,
        String requestPath,
        int statusCode,
        long latencyMs) {
}
