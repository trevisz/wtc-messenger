package br.com.fiap.wtcmessenger.model

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

data class ChatMessage(
    val id: String?,
    val clientId: String,
    val fromMe: Boolean,
    val text: String,

    // Envia a data atual formatada em texto compatível com LocalDateTime do Spring
    val timestamp: String = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),

    val senderId: String = if (fromMe) "operador_app" else clientId,
    val recipientId: String = if (fromMe) clientId else "operador_app",
    val body: String = text,
    val title: String = "Mensagem do App",
    val status: String? = "enviado",
    val isGroup: Boolean = false
)