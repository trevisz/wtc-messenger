package com.wtc.messenger.controller;

import com.wtc.messenger.model.Campaign;
import com.wtc.messenger.model.SegmentDocument;
import com.wtc.messenger.repository.CampaignRepository;
import com.wtc.messenger.service.SegmentService;
import com.wtc.messenger.service.CustomerService; // Importar o seu serviço de clientes
import com.wtc.messenger.model.CustomerDocument;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/segments")
@CrossOrigin(origins = "*")
public class SegmentController {

    private final SegmentService segmentService;
    private final CampaignRepository campaignRepository;
    private final CustomerService customerService; // Injetado aqui para descobrir o status do cliente

    // Atualizado o construtor com os três serviços
    public SegmentController(SegmentService segmentService, CampaignRepository campaignRepository, CustomerService customerService) {
        this.segmentService = segmentService;
        this.campaignRepository = campaignRepository;
        this.customerService = customerService;
    }

    // Rota que o Android chama para disparar e salvar a campanha (Mantém igual)
    @PostMapping("/campaigns")
    public ResponseEntity<?> triggerCampaign(@RequestBody Map<String, String> payload) {
        try {
            Campaign campaign = new Campaign();
            campaign.setTitle(payload.get("title"));
            campaign.setBody(payload.get("body"));
            campaign.setSegmentId(payload.get("segmentId")); // Grava "INATIVOS" no DB
            campaign.setSenderId(payload.get("senderId"));
            campaign.setSentAt(LocalDateTime.now());
            campaign.setImageUrl(payload.get("imageUrl"));

            Campaign saved = campaignRepository.save(campaign);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }


    @GetMapping("/campaigns")
    public ResponseEntity<?> getCampaigns(@RequestParam(required = false) String customerId) {
        List<Campaign> allCampaigns = campaignRepository.findAll();

        // Mapeia garantindo o mapeamento idêntico ao Enum do Kotlin (SINGULAR e CAIXA ALTA)
        List<Map<String, Object>> mappedCampaigns = allCampaigns.stream().map(c -> {
            Map<String, Object> map = new java.util.HashMap<>();
            map.put("id", c.getId());
            map.put("title", c.getTitle());
            map.put("body", c.getBody());
            map.put("senderId", c.getSenderId());
            map.put("sentAt", c.getSentAt());
            map.put("imageUrl", c.getImageUrl());

            String segId = c.getSegmentId();
            String target = "TODOS";

            if (segId != null) {
                String upper = segId.toUpperCase().trim();
                if (upper.contains("INATIVO")) {
                    target = "INATIVO"; // Força singular puro para o Enum casar
                } else if (upper.contains("ATIVO")) {
                    target = "ATIVO";   // Força singular puro para o Enum casar
                }
            }

            map.put("targetSegment", target);
            return map;
        }).collect(Collectors.toList());

        // Se for Admin ou se o ID não veio, manda tudo
        if (customerId == null || customerId.isEmpty() || "ADMIN".equalsIgnoreCase(customerId)) {
            return ResponseEntity.ok(mappedCampaigns);
        }

        // Se for cliente logado, filtra antes de mandar
        CustomerDocument customer = customerService.getCustomerById(customerId);
        if (customer == null) {
            return ResponseEntity.ok(mappedCampaigns);
        }

        String customerStatus = customer.getStatus().toUpperCase().trim(); // EX: "ATIVO"

        List<Map<String, Object>> filteredResponse = mappedCampaigns.stream()
                .filter(c -> {
                    String segment = (String) c.get("targetSegment");
                    if ("TODOS".equalsIgnoreCase(segment)) return true;

                    // Compara "ATIVO" com "ATIVO"
                    return segment.equals(customerStatus.replace("S", ""));
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(filteredResponse);
    }

    // O restante dos métodos (POST e GET de segmentos) continuam iguais lá embaixo...
    @PostMapping
    public ResponseEntity<SegmentDocument> createSegment(@RequestBody SegmentDocument segment) {
        return ResponseEntity.ok(segmentService.saveSegment(segment));
    }

    @GetMapping
    public ResponseEntity<List<SegmentDocument>> getAllSegments() {
        return ResponseEntity.ok(segmentService.getAllSegments());
    }

    @DeleteMapping("/campaigns/{id}")
    public ResponseEntity<Void> deleteCampaign(@PathVariable String id) {
        segmentService.deleteCampaign(id);
        return ResponseEntity.noContent().build();
    }

}