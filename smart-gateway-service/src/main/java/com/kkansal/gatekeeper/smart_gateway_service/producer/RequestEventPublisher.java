package com.kkansal.gatekeeper.smart_gateway_service.producer;

import com.kkansal.gatekeeper.smart_gateway_service.dto.event.RequestForwardedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import static com.kkansal.gatekeeper.smart_gateway_service.logging.Logger.REQUEST_EVENT_LOGGER;

/**
 * Fire-and-forget: analytics events are loss-tolerant, so a Kafka failure is logged
 * and never allowed to fail or delay the proxied request. Sent without a key since
 * ordering across events does not matter.
 */
@Component
public class RequestEventPublisher {

    public static final String TOPIC = "request-forwarded";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public RequestEventPublisher(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void publish(RequestForwardedEvent event) {
        try {
            kafkaTemplate.send(TOPIC, objectMapper.writeValueAsString(event))
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            REQUEST_EVENT_LOGGER.warn("Failed to publish request event {}", event.eventId(), ex);
                        }
                    });
        } catch (RuntimeException ex) {
            REQUEST_EVENT_LOGGER.warn("Failed to publish request event {}", event.eventId(), ex);
        }
    }
}
