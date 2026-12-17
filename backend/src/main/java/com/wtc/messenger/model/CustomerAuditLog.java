package com.wtc.messenger.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "customer_audit_logs")
public class CustomerAuditLog {
    @Id
    private String id;
    private String customerId;     // ID do cliente afetado
    private String action;         // Ex: "ADD_NOTE", "UPDATE_STATUS"
    private String operatorId;     // Quem fez a alteração (ex: "operador_app")
    private String details;        // O conteúdo da alteração (a nota em si)
    private LocalDateTime timestamp; // Data e hora exata da ação
}
