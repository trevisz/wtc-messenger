package br.com.fiap.wtcmessenger.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.com.fiap.wtcmessenger.data.MockRepository
import br.com.fiap.wtcmessenger.model.ChatMessage
import kotlinx.coroutines.launch
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    repo: MockRepository,
    clientId: String,
    clientName: String = "Cliente",
    userRole: UserRole,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var input by remember { mutableStateOf("") }
    var thread by remember { mutableStateOf(listOf<ChatMessage>()) }
    val listState = rememberLazyListState()

    val souAdmin = userRole == UserRole.ADMIN_CRM

    LaunchedEffect(clientId) {
        thread = repo.getChat(clientId)

        val quemEuNaoSou = if (souAdmin) "operador_app" else "admin_crm"
        thread.filter { it.senderId == quemEuNaoSou && it.status != "lido" }.forEach {
            it.id?.let { id -> repo.updateMessageStatus(id, "lido") }
        }
        thread = repo.getChat(clientId)
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text(clientName) }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Voltar") } }) },
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
                    .imePadding(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Digite...") }
                )
                Button(onClick = {
                    if (input.isBlank()) return@Button
                    val msg = input
                    input = ""
                    scope.launch {
                        repo.sendMessage(clientId, msg, fromMe = souAdmin)
                        thread = repo.getChat(clientId)
                    }
                }) { Text("Enviar") }
            }
        }
    ) { inner ->
        LazyColumn(
            state = listState,
            modifier = Modifier.padding(inner).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(thread.reversed(), key = { it.id!! }) { m ->

                val isMe = if (souAdmin) {
                    m.senderId == "operador_app"
                } else {
                    m.senderId != "operador_app"
                }

                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = if (isMe) Alignment.CenterEnd else Alignment.CenterStart) {
                    Surface(color = if (isMe) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(12.dp)) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(text = m.body.orEmpty())
                            if (isMe) {
                                Text(
                                    text = if (m.status == "lido") "Lido" else "Enviado",
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.align(Alignment.End)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}