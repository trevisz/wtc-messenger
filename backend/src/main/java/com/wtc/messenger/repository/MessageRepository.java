package com.wtc.messenger.repository;

import com.wtc.messenger.model.MessageDocument;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends MongoRepository<MessageDocument, String> {

    // Buscar histórico de mensagens enviadas especificamente para um cliente (1:1) ordenadas por data
    List<MessageDocument> findByRecipientIdOrderByTimestampDesc(String recipientId);

    // Buscar mensagens enviadas para um segmento específico
    List<MessageDocument> findByRecipientIdAndIsGroupOrderByTimestampDesc(String segmentId, boolean isGroup);
}