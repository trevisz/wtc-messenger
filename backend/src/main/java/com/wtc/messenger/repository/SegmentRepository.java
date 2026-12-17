package com.wtc.messenger.repository;

import com.wtc.messenger.model.SegmentDocument;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SegmentRepository extends MongoRepository<SegmentDocument, String> {
}
