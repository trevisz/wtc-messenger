package br.com.fiap.wtcmessenger.model

data class LoginResponse(
    val token: String,
    val role: String,
    val customerId: String? // Pode vir nulo se for ADMIN_CRM
)