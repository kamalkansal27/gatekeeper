package com.kkansal.gatekeeper.smart_gateway_service.service;

import com.kkansal.gatekeeper.smart_gateway_service.client.UpstreamClient;
import com.kkansal.gatekeeper.smart_gateway_service.data.RouteMatch;
import com.kkansal.gatekeeper.smart_gateway_service.data.RouteRegistry;
import com.kkansal.gatekeeper.smart_gateway_service.dto.event.RequestForwardedEvent;
import com.kkansal.gatekeeper.smart_gateway_service.producer.RequestEventPublisher;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class GatewayService {

    private final RouteRegistry routeRegistry;
    private final UpstreamClient upstreamClient;
    private final RequestEventPublisher requestEventPublisher;

    public GatewayService(RouteRegistry routeRegistry, UpstreamClient upstreamClient,
                          RequestEventPublisher requestEventPublisher) {
        this.routeRegistry = routeRegistry;
        this.upstreamClient = upstreamClient;
        this.requestEventPublisher = requestEventPublisher;
    }

    public ResponseEntity<byte[]> forward(String tenantSlug, String upstreamSlug, String remainingPath, HttpServletRequest request) throws IOException {

        RouteMatch routeMatch = routeRegistry.find(tenantSlug, upstreamSlug, request.getMethod(), remainingPath)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No Route found"));

        long start = System.nanoTime();
        int statusCode = HttpStatus.INTERNAL_SERVER_ERROR.value();
        try {
            if (!routeMatch.isActive()) {
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Service is disabled by tenant admins");
            }

            ResponseEntity<byte[]> response = upstreamClient.forward(routeMatch, request, remainingPath);
            statusCode = response.getStatusCode().value();
            return response;
        } catch (ResponseStatusException e) {
            statusCode = e.getStatusCode().value();
            throw e;
        } finally {
            long latencyMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
            requestEventPublisher.publish(toEvent(routeMatch, request.getMethod(), remainingPath, statusCode, latencyMs));
        }
    }

    private RequestForwardedEvent toEvent(RouteMatch match, String method, String path, int statusCode, long latencyMs) {
        return new RequestForwardedEvent(
                UUID.randomUUID(),
                Instant.now(),
                match.tenant().id(),
                match.tenant().slug(),
                match.upstream().id(),
                match.upstream().slug(),
                match.route().id(),
                method,
                match.route().registeredPath(),
                path,
                statusCode,
                latencyMs);
    }
}
