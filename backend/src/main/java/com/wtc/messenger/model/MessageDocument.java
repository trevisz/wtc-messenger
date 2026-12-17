package com.wtc.messenger.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "messages")
public class MessageDocument {
    @Id
    private String id;
    private String title;          // Título da notificação/mensagem
    private String body;           // Conteúdo de texto
    private String url;            // URL geral ou deeplink [cite: 27]

    private List<Action> actions;  // Botões interativos [cite: 39]
    private Map<String, String> actionUrls; // URLs mapeadas para cada ação/botão


    private String status;         // enviado, entregue, lido, falha
    private String senderId;       // ID do Operador que disparou
    private String recipientId;    // ID do Cliente ou ID do Segmento (caso seja em grupo)
    private boolean isGroup;       // Define se foi enviado para um segmento ou 1:1
    private LocalDateTime timestamp;


    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Action {
        private String action;     // ex: "btn1"
        private String title;      // ex: "Inscrever-se" [cite: 40]
    }
}