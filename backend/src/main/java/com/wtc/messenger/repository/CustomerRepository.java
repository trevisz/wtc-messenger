package com.wtc.messenger.repository;

import com.wtc.messenger.model.CustomerDocument;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CustomerRepository extends MongoRepository<CustomerDocument, String> {
    // Buscar clientes que pertencem a um segmento específico (útil para os disparos em massa)
    List<CustomerDocument> findBySegmentId(String segmentId);
}