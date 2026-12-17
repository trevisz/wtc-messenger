package br.com.fiap.wtcmessenger.ui.screens

import android.util.Log // 🔥 Importado para os Logs
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.fiap.wtcmessenger.model.Campaign
import br.com.fiap.wtcmessenger.model.CampaignType
import br.com.fiap.wtcmessenger.model.CrmSegment
import coil.compose.AsyncImage

enum class UserRole { ADMIN_CRM, CLIENTE }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    campaigns: List<Campaign>,
    unreadChatCount: Int,
    userRole: UserRole,
    userSegmentId: String,
    onOpenDetail: (Campaign) -> Unit,
    onOpenUrl: (String) -> Unit,
    onOpenCustomers: () -> Unit,
    onNotify: () -> Unit,
    onLogout: () -> Unit,
    onOpenChatList: () -> Unit,
    onCampaignCreated: (Campaign) -> Unit,
    onDeleteCampaign: (Campaign) -> Unit // Callback do delete
) {
    var showMenu by remember { mutableStateOf(false) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var viewedCampaigns by remember { mutableStateOf(setOf<String>()) }

    var titleInput by remember { mutableStateOf("") }
    var bodyInput by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(CampaignType.ANUNCIO) }
    var selectedSegment by remember { mutableStateOf(CrmSegment.TODOS) }
    var deeplinkInput by remember { mutableStateOf("") }
    var imageInput by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("WTC Messenger", fontWeight = FontWeight.Bold) },
                actions = {
                    BadgedBox(
                        badge = {
                            if (unreadChatCount > 0) {
                                Badge { Text(unreadChatCount.toString()) }
                            }
                        }
                    ) {
                        IconButton(onClick = onOpenChatList) {
                            Icon(Icons.Filled.Notifications, contentDescription = "Conversas")
                        }
                    }

                    Box {
                        IconButton(onClick = { showMenu = true }) {
                            Icon(Icons.Filled.MoreVert, contentDescription = "Menu")
                        }

                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false }
                        ) {
                            if (userRole == UserRole.ADMIN_CRM) {
                                DropdownMenuItem(
                                    text = { Text("Abrir CRM (Clientes)") },
                                    onClick = { showMenu = false; onOpenCustomers() }
                                )
                            }
                            DropdownMenuItem(
                                text = { Text("Sair") },
                                onClick = { showMenu = false; onLogout() }
                            )
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            if (userRole == UserRole.ADMIN_CRM) {
                FloatingActionButton(
                    onClick = { showCreateDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Nova Campanha", tint = Color.White)
                }
            }
        }
    ) { inner ->
        Box(Modifier.padding(inner)) {
            if (campaigns.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Sem campanhas no momento.")
                }
            }

            val campanhasFiltradas = if (userRole == UserRole.CLIENTE) {
                campaigns.filter { campaign ->
                    val campSegName = campaign.targetSegment?.name?.uppercase()?.trim() ?: "TODOS"
                    val userSeg = userSegmentId.uppercase().trim()

                    if (campSegName == "TODOS") {
                        true
                    } else {
                        val cleanCampSeg = campSegName.removeSuffix("S")
                        val cleanUserSeg = userSeg.removeSuffix("S")
                        cleanCampSeg == cleanUserSeg
                    }
                }
            } else {
                campaigns
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(campanhasFiltradas) { campaign ->
                    val isViewed = viewedCampaigns.contains(campaign.title)

                    CampaignCard(
                        campaign = campaign,
                        isViewed = isViewed,
                        userRole = userRole,
                        onOpenDetail = {
                            viewedCampaigns = viewedCampaigns + (campaign.title ?: "")
                            onOpenDetail(campaign)
                        },
                        onOpenUrl = onOpenUrl,
                        onDeleteClick = {
                            // 🔍 LOG 1: Verifica o clique e o ID enviado pela View
                            Log.d("WTC_DELETE", "Clique na lixeira detectado! Título: ${campaign.title} | ID: ${campaign.id}")
                            onDeleteCampaign(campaign)
                        }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(85.dp))
                }
            }

            if (showCreateDialog) {
                AlertDialog(
                    onDismissRequest = { showCreateDialog = false },
                    title = { Text("Disparar Campanha 360°") },
                    text = {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            item {
                                OutlinedTextField(value = titleInput, onValueChange = { titleInput = it }, label = { Text("Título") }, modifier = Modifier.fillMaxWidth())
                            }
                            item {
                                OutlinedTextField(value = bodyInput, onValueChange = { bodyInput = it }, label = { Text("Mensagem") }, modifier = Modifier.fillMaxWidth())
                            }
                            item {
                                Text("Tipo de Disparo:", style = MaterialTheme.typography.labelLarge)
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    CampaignType.values().forEach { type ->
                                        FilterChip(
                                            selected = selectedType == type,
                                            onClick = { selectedType = type },
                                            label = { Text(type.name) }
                                        )
                                    }
                                }
                            }
                            item {
                                Text("Filtrar Público (CRM):", style = MaterialTheme.typography.labelLarge)
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(vertical = 4.dp)
                                ) {
                                    CrmSegment.values().forEach { segment ->
                                        FilterChip(
                                            selected = selectedSegment == segment,
                                            onClick = { selectedSegment = segment },
                                            label = { Text(segment.name) }
                                        )
                                    }
                                }
                            }
                            item {
                                OutlinedTextField(value = deeplinkInput, onValueChange = { deeplinkInput = it }, label = { Text("URL / Deep Link (Opcional)") }, modifier = Modifier.fillMaxWidth())
                            }
                            item {
                                OutlinedTextField(value = imageInput, onValueChange = { imageInput = it }, label = { Text("URL da Imagem (Opcional)") }, modifier = Modifier.fillMaxWidth())
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                val newCampaign = Campaign(
                                    title = titleInput,
                                    body = bodyInput,
                                    type = selectedType,
                                    targetSegment = selectedSegment,
                                    url = deeplinkInput.ifBlank { null },
                                    imageUrl = imageInput.ifBlank { null }
                                )
                                onCampaignCreated(newCampaign)
                                showCreateDialog = false
                                titleInput = ""; bodyInput = ""; deeplinkInput = ""; imageInput = ""; selectedSegment = CrmSegment.TODOS
                            },
                            enabled = titleInput.isNotBlank() && bodyInput.isNotBlank()
                        ) { Text("Enviar para Segmento") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showCreateDialog = false }) { Text("Cancelar") }
                    }
                )
            }
        }
    }
}

@Composable
private fun CampaignCard(
    campaign: Campaign,
    isViewed: Boolean,
    userRole: UserRole,
    onOpenDetail: () -> Unit,
    onOpenUrl: (String) -> Unit,
    onDeleteClick: () -> Unit
) {
    val campaignType = campaign.type ?: CampaignType.ANUNCIO
    val targetSegment = campaign.targetSegment ?: CrmSegment.TODOS

    Surface(
        tonalElevation = 2.dp,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = campaign.title ?: "Sem título",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (isViewed) {
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = "Visto",
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                }

                Surface(
                    color = when(campaignType) {
                        CampaignType.BOLETO -> Color(0xFFFFEBEE)
                        CampaignType.EVENTO -> Color(0xFFE8F5E9)
                        CampaignType.ANUNCIO -> Color(0xFFE3F2FD)
                    },
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = campaignType.name,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.DarkGray
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            if (!campaign.imageUrl.isNullOrBlank()) {
                AsyncImage(
                    model = campaign.imageUrl,
                    contentDescription = campaign.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 180.dp)
                )
                Spacer(Modifier.height(12.dp))
            }

            Text(text = campaign.body ?: "", style = MaterialTheme.typography.bodyMedium)

            if (!campaign.url.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Acesse: ${campaign.url}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Button(onClick = onOpenDetail) { Text("Visualizar") }
                    if (!campaign.url.isNullOrBlank()) {
                        Spacer(Modifier.width(8.dp))
                        OutlinedButton(onClick = { onOpenUrl(campaign.url) }) {
                            Text(if (campaignType == CampaignType.BOLETO) "Pagar Agora" else "Abrir Link")
                        }
                    }
                }

                if (userRole == UserRole.ADMIN_CRM) {
                    IconButton(onClick = onDeleteClick) {
                        Icon(
                            painter = painterResource(id = android.R.drawable.ic_menu_delete),
                            contentDescription = "Deletar Campanha",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

private fun Int.bindp() = this.dp