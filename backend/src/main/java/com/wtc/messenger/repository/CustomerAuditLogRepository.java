package com.wtc.messenger.repository;

import com.wtc.messenger.model.CustomerAuditLog;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerAuditLogRepository extends MongoRepository<CustomerAuditLog, String> {
}
