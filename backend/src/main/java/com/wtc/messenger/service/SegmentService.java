package com.wtc.messenger.service;

import com.wtc.messenger.model.SegmentDocument;
import com.wtc.messenger.repository.CampaignRepository;
import com.wtc.messenger.repository.SegmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SegmentService {

    private final SegmentRepository segmentRepository;

    public SegmentService(SegmentRepository segmentRepository) {
        this.segmentRepository = segmentRepository;
    }

    public SegmentDocument saveSegment(SegmentDocument segment) {
        return segmentRepository.save(segment);
    }

    public List<SegmentDocument> getAllSegments() {
        return segmentRepository.findAll();
    }

    public SegmentDocument getSegmentById(String id) {
        return segmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Segmento não encontrado"));
    }

    public void deleteSegment(String id) {
        segmentRepository.deleteById(id);
    }

    @Autowired
    private CampaignRepository campaignRepository;

    public void deleteCampaign(String id) {
        campaignRepository.deleteById(id);
    }

}