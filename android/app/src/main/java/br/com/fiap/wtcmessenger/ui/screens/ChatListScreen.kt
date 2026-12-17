package br.com.fiap.wtcmessenger.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.fiap.wtcmessenger.data.MockRepository
import br.com.fiap.wtcmessenger.model.Client

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatListScreen(
    onOpenChat: (String) -> Unit
) {
    val context = LocalContext.current
    val repo = remember { MockRepository(context) }

    var clients by remember { mutableStateOf<List<Client>>(emptyList()) }

    LaunchedEffect(Unit) {
        clients = repo.getClients()
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Conversas") })
        }
    ) { inner ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items = clients, key = { it.id }) { c ->
                ElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenChat(c.id) }
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(c.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(4.dp))
                        Text("Tag: ${c.tags.firstOrNull() ?: "Geral"}  •  Score: ${c.score}  •  Status: ${c.status}",
                            style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}