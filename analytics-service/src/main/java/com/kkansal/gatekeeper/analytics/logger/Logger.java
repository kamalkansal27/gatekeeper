package com.kkansal.gatekeeper.analytics.logger;

import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class Logger {

    public static final org.slf4j.Logger REQUEST_EVENT_LOGGER = LoggerFactory.getLogger("REQUEST_EVENT");
}
