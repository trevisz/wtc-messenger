package com.wtc.messenger.controller;

import com.wtc.messenger.model.MessageDocument;
import com.wtc.messenger.service.MessageService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/messages")
@CrossOrigin(origins = "*")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    // POST http://localhost:8080/api/messages (Enviar mensagem individual 1:1)
    @PostMapping
    public ResponseEntity<MessageDocument> sendMessage(@RequestBody MessageDocument message) {
        return ResponseEntity.ok(messageService.processAndSendMessage(message));
    }

    // NEW: POST http://localhost:8080/api/messages/campaign (Disparar Campanha Segmentada Real)
    // Recebe no Body: {"title": "...", "body": "...", "segmentId": "premium", "senderId": "..."}
    @PostMapping("/campaign")
    public ResponseEntity<List<MessageDocument>> triggerCampaign(@RequestBody Map<String, String> campaignData) {
        String title = campaignData.get("title");
        String body = campaignData.get("body");
        String segmentId = campaignData.get("segmentId");
        String senderId = campaignData.get("senderId");

        List<MessageDocument> sentMessages = messageService.sendCampaignToSegment(title, body, segmentId, senderId);
        return ResponseEntity.ok(sentMessages);
    }

    // GET http://localhost:8080/api/messages/inbox/{customerId} (Puxar o histórico/caixa de entrada do app)
    @GetMapping("/inbox/{customerId}")
    public ResponseEntity<List<MessageDocument>> getInbox(@PathVariable String customerId) {
        return ResponseEntity.ok(messageService.getCustomerInbox(customerId));
    }

    // PATCH http://localhost:8080/api/messages/{messageId}/status (Atualizar para: lido, entregue)
    @PatchMapping("/{messageId}/status")
    public ResponseEntity<MessageDocument> updateStatus(@PathVariable String messageId, @RequestParam String status) {
        return ResponseEntity.ok(messageService.updateMessageStatus(messageId, status));
    }
}