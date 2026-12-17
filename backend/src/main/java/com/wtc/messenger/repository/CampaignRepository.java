package com.wtc.messenger.repository;

import com.wtc.messenger.model.Campaign;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CampaignRepository extends MongoRepository<Campaign, String> {

    @Query("{ '$or': [ { 'segmentId': { '$regex': ?0, '$options': 'i' } }, { 'segmentId': { '$regex': '^TODOS$', '$options': 'i' } } ] }")
    List<Campaign> findByCustomerStatus(String status);
}