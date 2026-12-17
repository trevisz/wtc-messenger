package com.wtc.messenger.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@Document(collection = "campaigns")
public class Campaign {
    @Id
    private String id;
    private String title;
    private String body;
    private String segmentId;
    private String senderId;
    private String imageUrl;
    private LocalDateTime sentAt = LocalDateTime.now(); // Grava a data/hora do disparo
}