package br.com.fiap.wtcmessenger.model

import com.google.gson.annotations.SerializedName

enum class CampaignType {
    ANUNCIO, EVENTO, BOLETO
}

enum class CrmSegment {
    TODOS, ATIVO, INATIVO, HIGH_SCORE  // No singular!
}

data class Campaign(
    @SerializedName("id") val id: String? = null,
    val title: String,
    val body: String,
    val url: String? = null,
    val imageUrl: String? = null,

    // Se no seu banco o campo se chamar 'targetSegment', o Gson mapeia aqui.
    // Se no banco estiver como 'segment', mude para @SerializedName("segment")
    @SerializedName("targetSegment")
    val targetSegment: CrmSegment? = CrmSegment.TODOS,

    val type: CampaignType = CampaignType.ANUNCIO,
    val segmentId: String? = null, // Tire o "premium" fixo daqui!

    val actions: List<CampaignAction>? = null,
    val actionUrls: Map<String, String>? = null,
    val previewUrl: String? = null
)

data class CampaignAction(
    val action: String,
    val title: String
)