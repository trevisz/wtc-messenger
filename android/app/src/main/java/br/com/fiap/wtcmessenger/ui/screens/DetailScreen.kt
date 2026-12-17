package br.com.fiap.wtcmessenger.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.fiap.wtcmessenger.model.Campaign
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    campaign: Campaign,
    onOpenUrl: (String) -> Unit,
    onOpenImage: (String) -> Unit,
    onBack: () -> Unit
) {
    val isBoleto = campaign.title.contains("boleto", ignoreCase = true)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(campaign.title, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                }
            )
        }
    ) { inner ->
        Column(
            modifier = Modifier
                .padding(inner)
                .padding(16.dp)
        ) {

            if (!campaign.imageUrl.isNullOrBlank()) {
                AsyncImage(
                    model = campaign.imageUrl,
                    contentDescription = campaign.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 160.dp)
                )
                Spacer(Modifier.height(12.dp))
            }

            Text(campaign.body, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(20.dp))

            if (isBoleto) {

                val boletoImg = campaign.previewUrl ?: campaign.imageUrl
                if (!boletoImg.isNullOrBlank()) {
                    Button(onClick = { onOpenImage(boletoImg) }) {
                        Text("Ver boleto")
                    }
                }
            } else {
                val siteUrl = campaign.actionUrls?.get("abrir") ?: campaign.url
                if (!siteUrl.isNullOrBlank()) {
                    Button(onClick = { onOpenUrl(siteUrl) }) {
                        Text("Entrar em nosso site")
                    }
                }
            }
        }
    }
}
