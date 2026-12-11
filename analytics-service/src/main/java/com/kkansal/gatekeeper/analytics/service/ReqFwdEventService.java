package com.kkansal.gatekeeper.analytics.service;

import com.kkansal.gatekeeper.analytics.entity.RequestForwardedEvent;
import com.kkansal.gatekeeper.analytics.logger.Logger;
import com.kkansal.gatekeeper.analytics.repository.ReqFwdEventRepository;
import org.springframework.stereotype.Service;

@Service
public class ReqFwdEventService {

    private ReqFwdEventRepository reqFwdEventRepository;

    public ReqFwdEventService(ReqFwdEventRepository reqFwdEventRepository) {
        this.reqFwdEventRepository = reqFwdEventRepository;
    }

    public void saveEvent(RequestForwardedEvent event) {
        reqFwdEventRepository.save(event);
        Logger.REQUEST_EVENT_LOGGER.info("Request forwarded event saved");
    }

    public void deleteEvent(RequestForwardedEvent event) {
        reqFwdEventRepository.delete(event);
    }
}
