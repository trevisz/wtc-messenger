package br.com.fiap.wtcmessenger.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import br.com.fiap.wtcmessenger.data.MockRepository
import br.com.fiap.wtcmessenger.model.Client
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomersScreen(repo: MockRepository) {
    var selectedClient by remember { mutableStateOf<Client?>(null) }

    if (selectedClient != null) {
        CustomerDetailScreen(client = selectedClient!!, onBack = { selectedClient = null })
    } else {
        var filteredClients by remember { mutableStateOf<List<Client>>(emptyList()) }
        var query by remember { mutableStateOf("") }
        var tag by remember { mutableStateOf<String?>(null) }
        var status by remember { mutableStateOf<String?>(null) }

        val allTags = listOf("VIP", "Novo", "Recorr.")
        val allStatuses = listOf("ATIVO", "INATIVO")

        LaunchedEffect(query, tag, status) {
            val searchName = query.ifBlank { null }
            filteredClients = repo.getClients(name = searchName, tag = tag, status = status)
        }

        Scaffold(
            topBar = { TopAppBar(title = { Text("CRM - Clientes") }) }
        ) { inner ->
            Column(
                Modifier
                    .padding(inner)
                    .fillMaxSize()
            ) {
                Row(
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Filled.Search, null) },
                        placeholder = { Text("Buscar por nome…") }
                    )
                    Button(onClick = {
                        query = ""
                        tag = null
                        status = null
                    }) { Text("Limpar") }
                }

                Text(text = "Tags", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(start = 16.dp, bottom = 6.dp))
                LazyRow(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { FilterChip(selected = tag == null, onClick = { tag = null }, label = { Text("Todas") }) }
                    items(allTags) { t -> FilterChip(selected = tag == t, onClick = { tag = t }, label = { Text(t) }) }
                }
                Spacer(Modifier.height(10.dp))

                Text(text = "Status", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(start = 16.dp, bottom = 6.dp))
                LazyRow(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { FilterChip(selected = status == null, onClick = { status = null }, label = { Text("Todos") }) }
                    items(allStatuses) { s -> FilterChip(selected = status == s, onClick = { status = s }, label = { Text(s.lowercase().replaceFirstChar { it.uppercase() }) }) }
                }
                Spacer(Modifier.height(8.dp))

                Text(text = "Resultados: ${filteredClients.size}", style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(start = 16.dp, top = 6.dp, bottom = 8.dp))

                if (filteredClients.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Nenhum cliente encontrado.")
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredClients, key = { it.id }) { c ->
                            CustomerCard(
                                c = c,
                                onCardClick = { selectedClient = c },
                                onSaveNote = { newNote ->
                                    repo.updateNote(c.id, newNote)
                                    val searchName = query.ifBlank { null }
                                    filteredClients = repo.getClients(name = searchName, tag = tag, status = status)
                                },
                                onDelete = {
                                    repo.deleteCustomer(c.id)
                                    val searchName = query.ifBlank { null }
                                    filteredClients = repo.getClients(name = searchName, tag = tag, status = status)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomerCard(
    c: Client,
    onCardClick: () -> Unit,
    onSaveNote: suspend (String) -> Unit,
    onDelete: suspend () -> Unit
) {
    var noteInput by remember(c.id) { mutableStateOf(c.notes.lastOrNull().orEmpty()) }
    val scope = rememberCoroutineScope()
    var isSaving by remember { mutableStateOf(false) }
    var isDeleting by remember { mutableStateOf(false) }

    val isButtonEnabled = noteInput.isNotBlank() && noteInput != c.notes.lastOrNull().orEmpty() && !isSaving && !isDeleting

    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCardClick() }
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(c.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                if (isDeleting) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    IconButton(
                        onClick = {
                            scope.launch {
                                isDeleting = true
                                try { onDelete() } catch (e: Exception) { e.printStackTrace() } finally { isDeleting = false }
                            }
                        },
                        enabled = !isSaving
                    ) {
                        Icon(painter = painterResource(id = android.R.drawable.ic_menu_delete), contentDescription = "Deletar Cliente", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
            Spacer(Modifier.height(2.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                c.tags.forEach { tag -> AssistChip(onClick = {}, label = { Text(tag) }) }
                AssistChip(onClick = {}, label = { Text(c.status.lowercase().replaceFirstChar { it.uppercase() }) })
                AssistChip(onClick = {}, label = { Text("score ${c.score}") })
            }
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = noteInput,
                onValueChange = { noteInput = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {},
                label = { Text("Nova Anotação") },
                enabled = !isSaving && !isDeleting
            )
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    if (isButtonEnabled) {
                        scope.launch {
                            isSaving = true
                            try { onSaveNote(noteInput) } catch (e: Exception) { e.printStackTrace() } finally { isSaving = false }
                        }
                    }
                },
                enabled = isButtonEnabled
            ) {
                if (isSaving) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text(if (noteInput == c.notes.lastOrNull().orEmpty() && noteInput.isNotBlank()) "Salvo" else "Salvar")
                }
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerDetailScreen(client: Client, onBack: () -> Unit) {
    var listaGeralDeCampanhas by remember { mutableStateOf<List<br.com.fiap.wtcmessenger.model.Campaign>>(emptyList()) }

    LaunchedEffect(Unit) {
        try {
            val response = br.com.fiap.wtcmessenger.data.RetrofitClient.apiService.getCampaigns()
            if (response.isSuccessful) {
                val lista = response.body() ?: emptyList()
                listaGeralDeCampanhas = lista
                android.util.Log.d("WTC_DEBUG", "Campanhas recebidas: ${lista.size}")
            } else {
                android.util.Log.e("WTC_DEBUG", "Erro na API: ${response.code()}")
            }
        } catch (e: Exception) {
            android.util.Log.e("WTC_DEBUG", "Erro de rede: ${e.message}")
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Perfil 360°") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Voltar")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(text = client.name, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)

            Text("Dados Básicos", style = MaterialTheme.typography.titleMedium)
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("E-mail: ${client.email?.ifBlank { "Não cadastrado" } ?: "Não cadastrado"}")
                    Text("Status Atual: ${client.status ?: "ATIVO"}")
                    Text("Score do CRM: ${client.score ?: 0} / 100")
                }
            }

            Text("Últimas Mensagens (wtcmessenger)", style = MaterialTheme.typography.titleMedium)
            if (client.lastMessages.isNullOrEmpty()) {
                Text("Nenhuma mensagem recente encontrada.", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
            } else {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        client.lastMessages.forEach { msg ->
                            val text = msg.text ?: ""
                            val fromMe = msg.fromMe ?: false
                            val alignment = if (fromMe) Alignment.End else Alignment.Start
                            val containerColor = if (fromMe) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer

                            Column(modifier = Modifier.fillMaxWidth()) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = containerColor,
                                    modifier = Modifier.align(alignment)
                                ) {
                                    Text(text, modifier = Modifier.padding(8.dp), style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }
            }

            Text("Campanhas Disparadas", style = MaterialTheme.typography.titleMedium)

            val statusDoCliente = client?.status?.uppercase()?.trim() ?: "ATIVO"

            val campanhasExibidas = remember(listaGeralDeCampanhas, client?.status) {
                listaGeralDeCampanhas.filter { c ->
                    val target = c.targetSegment?.name?.uppercase()?.trim() ?: "TODOS"

                    target == "TODOS" || target == statusDoCliente
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (campanhasExibidas.isEmpty()) {
                Text("Nenhuma campanha vinculada a este cliente.", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    campanhasExibidas.forEach { itemCampanha ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Row(Modifier.padding(12.dp)) {
                                Text(
                                    text = itemCampanha.title ?: "Campanha sem título",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }
            Text("Tarefas Operacionais Abertas", style = MaterialTheme.typography.titleMedium)
            if (client.openTasks.isNullOrEmpty()) {
                Text("Nenhuma tarefa pendente.", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
            } else {
                client.openTasks.forEach { task ->
                    val rawDate = task.dueDate ?: ""
                    val cleanDate = if (rawDate.contains("T")) rawDate.split("T")[0] else rawDate

                    Card(Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(12.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(task.title ?: "Tarefa sem título", style = MaterialTheme.typography.bodyMedium)
                                if (cleanDate.isNotBlank()) {
                                    Text("Vence em: $cleanDate", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                }
                            }
                            AssistChip(onClick = {}, label = { Text(task.priority ?: "MEDIA") })
                        }
                    }
                }
            }
        }
    }
}