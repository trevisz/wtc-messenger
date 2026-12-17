package br.com.fiap.wtcmessenger.model

data class Customer(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val status: String = "ATIVO",
    val score: Int = 0,
    val tags: List<String> = emptyList(),
    val segmentId: String? = null,
    val notes: List<String> = emptyList()
)