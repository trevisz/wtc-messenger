package com.wtc.messenger.service;

import com.wtc.messenger.model.CustomerDocument;
import com.wtc.messenger.model.MessageDocument;
import com.wtc.messenger.repository.CustomerRepository;
import com.wtc.messenger.repository.MessageRepository;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MessageService {

    private final MessageRepository messageRepository;
    private final CustomerRepository customerRepository;
    private final SimpMessagingTemplate messagingTemplate; // Injeção do template de mensageria WebSocket

    public MessageService(MessageRepository messageRepository,
                          CustomerRepository customerRepository,
                          SimpMessagingTemplate messagingTemplate) {
        this.messageRepository = messageRepository;
        this.customerRepository = customerRepository;
        this.messagingTemplate = messagingTemplate;
    }

    // Envio direto de mensagens 1:1 integrado ao Perfil 360°
    public MessageDocument processAndSendMessage(MessageDocument message) {
        message.setTimestamp(LocalDateTime.now());
        message.setStatus("enviado");
        message.setGroup(false);

        // 1. Persiste a mensagem no repositório global
        MessageDocument saved = messageRepository.save(message);

        customerRepository.findById(saved.getRecipientId()).ifPresent(customer -> {
            // Valida se a lista de mensagens recentes está inicializada
            if (customer.getLastMessages() == null) {
                customer.setLastMessages(new java.util.ArrayList<>());
            }

            // Cria a estrutura de sumário para compor o Perfil 360°
            com.wtc.messenger.model.MessageSummary summary = new com.wtc.messenger.model.MessageSummary();
            summary.setText(saved.getBody() != null ? saved.getBody() : saved.getTitle());
            summary.setFromMe(true);
            summary.setTimestamp(saved.getTimestamp());

            // Adiciona a mensagem ao final da lista
            customer.getLastMessages().add(summary);

            // Limita o histórico mantido no documento a no máximo 10 mensagens
            if (customer.getLastMessages().size() > 10) {
                customer.getLastMessages().remove(0); // Remove o registro mais antigo
            }

            // Atualiza o perfil do cliente com o novo sumário de mensagens
            customerRepository.save(customer);
        });
        // ================================================================

        // Envio de notificação em tempo real via WebSocket
        messagingTemplate.convertAndSend("/topic/customers/" + saved.getRecipientId(), saved);

        return saved;
    }


    public List<MessageDocument> sendCampaignToSegment(String title, String body, String segmentId, String senderId) {
        // Busca todos os clientes
        List<CustomerDocument> allCustomers = customerRepository.findAll();

        List<CustomerDocument> targets = allCustomers.stream()
                .filter(c -> {
                    if ("TODOS".equalsIgnoreCase(segmentId)) return true;

                    return c.getStatus() != null && c.getStatus().equalsIgnoreCase(segmentId);
                })
                .collect(Collectors.toList());

        List<MessageDocument> savedMessages = new ArrayList<>();

        // Dispara uma cópia real da mensagem/notificação para cada cliente do segmento
        for (CustomerDocument customer : targets) {
            MessageDocument campaignMsg = new MessageDocument();
            campaignMsg.setTitle(title);
            campaignMsg.setBody(body);
            campaignMsg.setSenderId(senderId);
            campaignMsg.setRecipientId(customer.getId()); // Caixa de entrada individual do cliente
            campaignMsg.setGroup(true);
            campaignMsg.setStatus("enviado");
            campaignMsg.setTimestamp(LocalDateTime.now());

            MessageDocument savedMsg = messageRepository.save(campaignMsg);
            savedMessages.add(savedMsg);


            messagingTemplate.convertAndSend("/topic/customers/" + customer.getId(), savedMsg);
        }

        return savedMessages; // Retorna a lista de mensagens geradas para o histórico
    }

    // Recupera o histórico de mensagens (Inbox) de um cliente específico
    public List<MessageDocument> getCustomerInbox(String customerId) {
        return messageRepository.findByRecipientIdOrderByTimestampDesc(customerId);
    }

    // Atualiza o status da mensagem e transmite a alteração aos clientes conectados
    public MessageDocument updateMessageStatus(String messageId, String status) {
        MessageDocument msg = messageRepository.findById(messageId)
                .orElseThrow(() -> new RuntimeException("Mensagem não encontrada"));
        msg.setStatus(status);
        MessageDocument updated = messageRepository.save(msg);

        // Transmite a atualização de status via WebSocket
        messagingTemplate.convertAndSend("/topic/messages/status", updated);

        return updated;
    }
}