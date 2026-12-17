package com.wtc.messenger.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import com.wtc.messenger.model.MessageDocument;
import com.wtc.messenger.repository.MessageRepository;

@RestController
@RequestMapping("/api/test")
public class MockController {

    @Autowired
    private MessageRepository repository;

    @Autowired(required = false)
    private SimpMessagingTemplate messagingTemplate;

    @PostMapping("/mock-client")
    public ResponseEntity<?> simulateClientReply(
            @RequestParam String clientId,
            @RequestParam String text) {

        try {
            MessageDocument mockMessage = new MessageDocument();

            // Injetando o clientId em ambos os campos para garantir que caia no filtro do getInbox do Android
            mockMessage.setSenderId(clientId);
            mockMessage.setRecipientId(clientId); // Garante o mapeamento caso o service filtre por recipientId
            mockMessage.setBody(text);
            mockMessage.setTimestamp(LocalDateTime.now());
            mockMessage.setGroup(false);
            mockMessage.setTitle("Resposta do Cliente");
            mockMessage.setStatus("enviado");

            // 1. Salva diretamente no banco MongoDB
            MessageDocument saved = repository.save(mockMessage);

            // 2. Notifica o Android via WebSocket em tempo real (se configurado)
            if (messagingTemplate != null) {
                messagingTemplate.convertAndSend("/topic/chat/" + clientId, saved);
            }

            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}