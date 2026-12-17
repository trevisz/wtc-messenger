package br.com.fiap.wtcmessenger.data

import android.content.Context
import br.com.fiap.wtcmessenger.data.RetrofitClient
import br.com.fiap.wtcmessenger.model.Campaign
import br.com.fiap.wtcmessenger.model.CampaignType
import br.com.fiap.wtcmessenger.model.CrmSegment
import br.com.fiap.wtcmessenger.model.Client
import br.com.fiap.wtcmessenger.model.ChatMessage
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class MockRepository(private val context: Context) {

    private val prefs = context.getSharedPreferences("wtc_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    val tokenSalvo = br.com.fiap.wtcmessenger.data.SessionManager.token
    val bearerToken = "Bearer $tokenSalvo"

    suspend fun getCampaigns(): List<Campaign> {
        return try {
            val customerIdLogado = br.com.fiap.wtcmessenger.data.SessionManager.customerId
            val response = br.com.fiap.wtcmessenger.data.RetrofitClient.apiService.getCampaigns(customerId = customerIdLogado)

            if (response.isSuccessful) {
                android.util.Log.d("WTC_API", "SUCESSO: Campanhas do MongoDB carregadas!")
                response.body() ?: emptyList()
            } else {
                android.util.Log.e("WTC_API", "ERRO HTTP: Código ${response.code()} - ${response.errorBody()?.string()}")
                val json = context.assets.open("campaigns.json")
                    .bufferedReader().use { it.readText() }
                val type = object : TypeToken<List<Campaign>>() {}.type
                gson.fromJson(json, type)
            }
        } catch (e: Exception) {
            android.util.Log.e("WTC_API", "EXCEPTION NA REQUISIÇÃO: ${e.message}", e)
            try {
                val json = context.assets.open("campaigns.json")
                    .bufferedReader().use { it.readText() }
                val type = object : TypeToken<List<Campaign>>() {}.type
                gson.fromJson(json, type)
            } catch (_: Exception) {
                emptyList()
            }
        }
    }
    suspend fun saveCampaign(campaign: Campaign) {
        try {
            val currentList = getCampaigns().toMutableList()
            currentList.add(campaign)
            val updatedJson = gson.toJson(currentList)
            prefs.edit().putString("custom_campaigns", updatedJson).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun getClients(name: String? = null, tag: String? = null, status: String? = null): List<Client> {
        return try {
            val response = br.com.fiap.wtcmessenger.data.RetrofitClient.apiService.getCustomers(name, tag, status)
            if (response.isSuccessful) response.body() ?: emptyList() else emptyList()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun updateNote(clientId: String, note: String) {
        try {
            val body = mapOf("note" to note)
            br.com.fiap.wtcmessenger.data.RetrofitClient.apiService.addCustomerNote(clientId, body)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun getChat(clientId: String): List<ChatMessage> {
        return try {
            val response = br.com.fiap.wtcmessenger.data.RetrofitClient.apiService.getCustomerInbox(clientId)
            if (response.isSuccessful) response.body() ?: emptyList() else emptyList()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun sendMessage(clientId: String, text: String, fromMe: Boolean): ChatMessage? {
        return try {
            val message = ChatMessage(
                id = null,
                clientId = clientId,
                fromMe = fromMe,
                text = text
            )
            val response = br.com.fiap.wtcmessenger.data.RetrofitClient.apiService.sendMessage(message)
            if (response.isSuccessful) response.body() else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun updateMessageStatus(messageId: String, status: String) {
        try {

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun triggerCampaignReal(
        title: String,
        body: String,
        segmentId: String,
        senderId: String,
        imageUrl: String
    ): Boolean {
        try {
            val targetEnum = try { CrmSegment.valueOf(segmentId) } catch (_: Exception) { CrmSegment.TODOS }
            val newCampaign = Campaign(
                title = title,
                body = body,
                type = CampaignType.ANUNCIO,
                targetSegment = targetEnum,
            )
            saveCampaign(newCampaign)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return try {
            val campaignData = mapOf(
                "title" to title,
                "body" to body,
                "segmentId" to segmentId,
                "senderId" to senderId,
                "imageUrl" to imageUrl
            )
            val response = br.com.fiap.wtcmessenger.data.RetrofitClient.apiService.triggerCampaign(campaignData)
            response.isSuccessful
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun deleteCustomer(clientId: String): Boolean {
        return try {
            val response = br.com.fiap.wtcmessenger.data.RetrofitClient.apiService.deleteCustomer(clientId)
            response.isSuccessful
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}