package com.kkansal.gatekeeper.analytics.repository;

import com.kkansal.gatekeeper.analytics.entity.RequestForwardedEvent;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ReqFwdEventRepository extends MongoRepository<RequestForwardedEvent, String> {
}
