package com.wtc.messenger.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "customers")
public class CustomerDocument {
    @Id
    private String id;
    private String name;
    private String email;
    private String status;       // ex: ATIVO, INATIVO [cite: 47]
    private int score;          // Score do cliente para segmentação
    private List<String> tags;   // ex: ["VIP", "Inadimplente", "Marketing"] [cite: 47]
    private String segmentId;    // Vinculado a um grupo/segmento
    private List<String> notes;  // Anotações rápidas do operador sobre o cliente [cite: 49]

    private List<MessageSummary> lastMessages;
    private List<CampaignSummary> lastCampaigns;
    private List<TaskSummary> openTasks;

}
