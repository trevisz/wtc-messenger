package br.com.fiap.wtcmessenger

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import br.com.fiap.wtcmessenger.data.MockRepository
import br.com.fiap.wtcmessenger.data.SessionManager
import br.com.fiap.wtcmessenger.model.Campaign
import br.com.fiap.wtcmessenger.ui.screens.*
import br.com.fiap.wtcmessenger.ui.theme.WTCMessengerTheme
import br.com.fiap.wtcmessenger.vm.MainViewModel
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        createNotifChannel()

        val repo = MockRepository(this@MainActivity)

        val customerId = "6a0a4e89f4f150f867596c27"
        var lastMessageCount = -1

        lifecycleScope.launch {
            while (true) {
                try {
                    val messages = repo.getChat(customerId)

                    if (messages != null && messages.isNotEmpty()) {
                        if (lastMessageCount == -1) {
                            lastMessageCount = messages.size
                        } else if (messages.size > lastMessageCount) {

                            val novaMensagem = messages.first()

                            if (novaMensagem.senderId != "operador_app") {
                                val vm: MainViewModel by viewModels()
                                vm.simulateIncomingChat()

                                postLocalNotification(
                                    title = "WTC Chat",
                                    body = "Você recebeu uma nova mensagem no chat.",
                                    destination = NavRoutes.ChatList
                                )
                            }

                            lastMessageCount = messages.size
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                delay(3000)
            }
        }
        setContent {
            WTCMessengerTheme {
                val vm: MainViewModel = viewModel()
                val nav = rememberNavController()
                val chatUnread by vm.chatUnread.collectAsState()

                val isLogged by vm.isLogged.collectAsState()
                val isLoading by vm.isLoading.collectAsState()
                val loginError by vm.loginError.collectAsState()

                var dynamicCampaigns by remember { mutableStateOf(emptyList<Campaign>()) }
                var usuarioSegmentoId by remember { mutableStateOf("TODOS") }

                LaunchedEffect(isLogged) {
                    if (isLogged) {
                        try {
                            dynamicCampaigns = repo.getCampaigns()

                            val meuId = br.com.fiap.wtcmessenger.data.SessionManager.customerId
                            val minhaRole = br.com.fiap.wtcmessenger.data.SessionManager.role

                            if (minhaRole != "ADMIN_CRM" && !meuId.isNullOrBlank()) {
                                val listaClientes = repo.getClients()
                                val dadosDoCliente = listaClientes.find { it.id == meuId }

                                dadosDoCliente?.let { cliente ->
                                    usuarioSegmentoId = cliente.segmentId ?: "TODOS"
                                    android.util.Log.d("WTC_MAIN", "SegmentId do cliente logado encontrado: $usuarioSegmentoId")
                                }
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }

                LaunchedEffect(loginError) {
                    loginError?.let { erro ->
                        Toast.makeText(this@MainActivity, erro, Toast.LENGTH_LONG).show()
                    }
                }

                LaunchedEffect(isLogged) {
                    if (isLogged) {
                        nav.navigate(NavRoutes.Home) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }

                NavHost(navController = nav, startDestination = NavRoutes.Login) {

                    composable(NavRoutes.Login) {
                        LoginScreen(
                            isLoading = isLoading,
                            onLogin = { email, pass ->
                                vm.login(email, pass)
                            }
                        )
                    }

                    composable(NavRoutes.Home) {
                        val currentRole = if (br.com.fiap.wtcmessenger.data.SessionManager.role == "ADMIN_CRM") {
                            UserRole.ADMIN_CRM
                        } else {
                            UserRole.CLIENTE
                        }

                        val coroutineScope = rememberCoroutineScope()

                        HomeScreen(
                            campaigns = dynamicCampaigns,
                            unreadChatCount = chatUnread,
                            userRole = currentRole,
                            userSegmentId = usuarioSegmentoId,
                            onOpenDetail = { campaign ->
                                val json = Uri.encode(Gson().toJson(campaign))
                                nav.navigate("${NavRoutes.Detail}/$json")
                            },
                            onOpenUrl = { url ->
                                if (isLikelyImageUrl(url)) {
                                    nav.navigate("${NavRoutes.Image}/${Uri.encode(url)}")
                                } else {
                                    safeOpenUrl(url)
                                }
                            },
                            onOpenCustomers = { nav.navigate(NavRoutes.Customers) },
                            onNotify = {
                                vm.simulateIncomingChat()
                                postLocalNotification(
                                    title = "Nova mensagem",
                                    body = "Você recebeu uma nova mensagem no chat.",
                                    destination = NavRoutes.ChatList
                                )
                            },
                            onLogout = {
                                vm.logout()
                                nav.navigate(NavRoutes.Login) { popUpTo(0) { inclusive = true } }
                            },
                            onOpenChatList = {
                                vm.clearChatUnread()

                                if (currentRole == UserRole.CLIENTE) {
                                    val myCustomerId = br.com.fiap.wtcmessenger.data.SessionManager.customerId ?: "6a0a4e89f4f150f867596c27"
                                    nav.navigate("${NavRoutes.Chat}/$myCustomerId")
                                } else {
                                    nav.navigate(NavRoutes.ChatList)
                                }
                            },

                            onDeleteCampaign = { campaign ->
                                coroutineScope.launch {
                                    try {
                                        val tokenSalvo = br.com.fiap.wtcmessenger.data.SessionManager.token
                                        val tokenFormatado = "Bearer $tokenSalvo"
                                        val idCampanha = campaign.id ?: ""

                                        android.util.Log.d("WTC_DELETE", "Enviando comando DELETE para o ID: $idCampanha")

                                        val response = br.com.fiap.wtcmessenger.data.RetrofitClient.apiService.deletarCampanha(
                                            token = tokenFormatado,
                                            id = idCampanha
                                        )

                                        android.util.Log.d("WTC_DELETE", "Status retornado pelo Spring: ${response.code()}")

                                        if (response.isSuccessful) {
                                            android.util.Log.d("WTC_DELETE", "Deletado com sucesso no banco!")

                                            dynamicCampaigns = dynamicCampaigns.filter { it.id != campaign.id }

                                        } else {
                                            android.util.Log.e("WTC_DELETE", "Erro do servidor: ${response.errorBody()?.string()}")
                                        }
                                    } catch (e: Exception) {
                                        android.util.Log.e("WTC_DELETE", "Falha na requisição: ${e.message}", e)
                                    }
                                }
                            },

                            onCampaignCreated = { newCampaign ->
                                dynamicCampaigns = dynamicCampaigns + newCampaign

                                lifecycleScope.launch {
                                    try {
                                        repo.triggerCampaignReal(
                                            title = newCampaign.title,
                                            body = newCampaign.body,
                                            segmentId = newCampaign.targetSegment?.name ?: "TODOS",
                                            senderId = "admin_crm",
                                            imageUrl = newCampaign.imageUrl ?: ""
                                        )
                                    } catch (e: Exception) {
                                        e.printStackTrace()
                                    }
                                }
                            }
                        )
                    }

                    composable(
                        route = "${NavRoutes.Detail}/{campaignJson}",
                        arguments = listOf(navArgument("campaignJson") { type = NavType.StringType })
                    ) { back ->
                        val json = Uri.decode(back.arguments?.getString("campaignJson") ?: "")
                        val campaign = try {
                            Gson().fromJson(json, Campaign::class.java)
                        } catch (_: JsonSyntaxException) { null }

                        if (campaign != null) {
                            DetailScreen(
                                campaign = campaign,
                                onOpenUrl = { url ->
                                    if (isLikelyImageUrl(url))
                                        nav.navigate("${NavRoutes.Image}/${Uri.encode(url)}")
                                    else safeOpenUrl(url)
                                },
                                onOpenImage = { img ->
                                    nav.navigate("${NavRoutes.Image}/${Uri.encode(img)}")
                                },
                                onBack = { nav.popBackStack() }
                            )
                        } else nav.popBackStack()
                    }

                    composable(
                        route = "${NavRoutes.Image}/{imageUrl}",
                        arguments = listOf(navArgument("imageUrl") { type = NavType.StringType })
                    ) { back ->
                        val img = Uri.decode(back.arguments?.getString("imageUrl") ?: "")
                        ImagePreviewScreen(
                            title = "Visualização",
                            imageUrl = img,
                            onClose = { nav.popBackStack() }
                        )
                    }

                    composable(NavRoutes.ChatList) {
                        ChatListScreen(
                            onOpenChat = { clientId ->
                                vm.clearChatUnread()
                                nav.navigate("${NavRoutes.Chat}/$clientId")
                            }
                        )
                    }

                    composable(
                        route = "${NavRoutes.Chat}/{clientId}",
                        arguments = listOf(navArgument("clientId") { type = NavType.StringType })
                    ) { back ->
                        val clientId = back.arguments?.getString("clientId") ?: return@composable
                        vm.clearChatUnread()

                        var clientName by remember { mutableStateOf("Cliente") }
                        LaunchedEffect(clientId) {
                            val list = repo.getClients()
                            list.find { it.id == clientId }?.let {
                                clientName = it.name
                            }
                        }

                        ChatScreen(
                            repo = repo,
                            clientId = clientId,
                            clientName = clientName,
                            userRole = if (br.com.fiap.wtcmessenger.data.SessionManager.role == "ADMIN_CRM") UserRole.ADMIN_CRM else UserRole.CLIENTE,
                            onBack = { nav.popBackStack() }
                        )
                    }

                    composable(NavRoutes.Customers) {
                        CustomersScreen(repo = repo)
                    }
                }
            }
        }
    }

    private fun postLocalNotification(title: String, body: String, destination: String) {
        val manager = NotificationManagerCompat.from(this)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    100
                )
                return
            }
        }

        val notif = NotificationCompat.Builder(this, NOTIF_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_notify_chat)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setAutoCancel(true)
            .build()

        manager.notify(System.currentTimeMillis().toInt(), notif)
    }

    private fun createNotifChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                NOTIF_CHANNEL_ID,
                "WTC Messenger",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notificações de mensagens em tempo real"
            }
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(channel)
        }
    }

    private fun safeOpenUrl(raw: String) {
        val fixed = if (raw.startsWith("http://") || raw.startsWith("https://")) raw else "https://$raw"
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(fixed)))
        } catch (_: Exception) {
        }
    }

    private fun isLikelyImageUrl(url: String): Boolean {
        val u = url.lowercase()
        return u.endsWith(".png") || u.endsWith(".jpg") || u.endsWith(".jpeg") || u.endsWith(".webp")
    }

    companion object {
        private const val NOTIF_CHANNEL_ID = "wtc_channel"
    }
}

object NavRoutes {
    const val Login = "login"
    const val Home = "home"
    const val Detail = "detail"
    const val Image = "image"
    const val ChatList = "chat_list"
    const val Chat = "chat"
    const val Customers = "customers"
}