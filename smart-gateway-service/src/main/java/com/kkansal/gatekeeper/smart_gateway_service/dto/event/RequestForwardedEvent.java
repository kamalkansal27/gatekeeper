package com.kkansal.gatekeeper.smart_gateway_service.dto.event;

import java.time.Instant;
import java.util.UUID;

public record RequestForwardedEvent(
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
