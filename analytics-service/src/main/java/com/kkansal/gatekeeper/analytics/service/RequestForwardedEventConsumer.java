package com.kkansal.gatekeeper.analytics.service;

import com.kkansal.gatekeeper.analytics.entity.RequestForwardedEvent;
import com.kkansal.gatekeeper.analytics.logger.Logger;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

@Service
public class RequestForwardedEventConsumer {

    private ObjectMapper objectMapper;
    private ReqFwdEventService reqFwdEventService;

    public RequestForwardedEventConsumer(ObjectMapper objectMapper, ReqFwdEventService reqFwdEventService) {
        this.objectMapper = objectMapper;
        this.reqFwdEventService = reqFwdEventService;
    }

    @Transactional
    @KafkaListener(topics = "request-forwarded", groupId = "request-notification-group")
    public void consumeRequestForwardedEvent(String message) {

        Logger.REQUEST_EVENT_LOGGER.info("Kafka message received : {}", message);
        RequestForwardedEvent event = objectMapper.readValue(message, RequestForwardedEvent.class);
        Logger.REQUEST_EVENT_LOGGER.info("Event Constructed: {}", event.toString());

        reqFwdEventService.saveEvent(event);
    }
}
