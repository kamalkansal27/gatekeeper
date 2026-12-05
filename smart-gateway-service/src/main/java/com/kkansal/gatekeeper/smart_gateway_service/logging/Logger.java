package com.kkansal.gatekeeper.smart_gateway_service.logging;

import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class Logger {

    public static final org.slf4j.Logger DATA_SEED_LOGGER = LoggerFactory.getLogger("DATA_SEEDING");
    public static final org.slf4j.Logger AUTH_LOGGER = LoggerFactory.getLogger("AUTH");
    public static final org.slf4j.Logger DATA_CHANGE_LOGGER = LoggerFactory.getLogger("DATA_CHANGE");
    public static final org.slf4j.Logger REQUEST_EVENT_LOGGER = LoggerFactory.getLogger("REQUEST_EVENT");
}
