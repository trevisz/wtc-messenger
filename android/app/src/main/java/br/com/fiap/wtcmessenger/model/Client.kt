package br.com.fiap.wtcmessenger.model

data class MessageSummary(
    val text: String = "",
    val fromMe: Boolean = false,
    val timestamp: String = ""
)

data class CampaignSummary(
    val title: String = "",
    val status: String = "",
    val sentAt: String = ""
)

data class TaskSummary(
    val title: String = "",
    val priority: String = "",
    val dueDate: String = ""
)


data class Client(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val status: String = "ATIVO",
    val score: Int = 0,
    val tags: List<String> = emptyList(),
    val segmentId: String? = null,
    val notes: List<String> = emptyList(),

    val lastMessages: List<MessageSummary> = emptyList(),
    val lastCampaigns: List<CampaignSummary> = emptyList(),
    val openTasks: List<TaskSummary> = emptyList()
)