package br.com.fiap.wtcmessenger.data.network

import br.com.fiap.wtcmessenger.model.Campaign
import br.com.fiap.wtcmessenger.model.Client
import br.com.fiap.wtcmessenger.model.ChatMessage
import br.com.fiap.wtcmessenger.model.LoginRequest
import br.com.fiap.wtcmessenger.model.LoginResponse
import retrofit2.Response
import retrofit2.http.*
import retrofit2.http.Body
import retrofit2.http.POST

interface WtcApiService {

    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>

    // Lista clientes com filtros opcionais de nome, tag e status
    @GET("api/customers")
    suspend fun getCustomers(
        @Query("name") name: String? = null,
        @Query("tag") tag: String? = null,
        @Query("status") status: String? = null
    ): Response<List<Client>>

    // Atualiza as anotações de um cliente específico
    @PATCH("api/customers/{id}/notes")
    suspend fun addCustomerNote(
        @Path("id") id: String,
        @Body body: Map<String, String>
    ): Response<Client>

    // Retorna o histórico de mensagens de um cliente
    @GET("api/messages/inbox/{customerId}")
    suspend fun getCustomerInbox(
        @Path("customerId") customerId: String
    ): Response<List<ChatMessage>>

    // Envia uma mensagem individual
    @POST("api/messages")
    suspend fun sendMessage(
        @Body message: ChatMessage
    ): Response<ChatMessage>

    @GET("api/segments/campaigns")
    suspend fun getCampaigns(
        @Query("customerId") customerId: String? = null // Esse "= null" é o segredo para aceitar chamadas vazias!
    ): retrofit2.Response<List<br.com.fiap.wtcmessenger.model.Campaign>>

    // Dispara uma campanha para todos os clientes de um segmento e salva no banco
    @POST("api/segments/campaigns")
    suspend fun triggerCampaign(
        @Body campaignData: Map<String, String>
    ): Response<Void>

    // Deleta um cliente específico
    @DELETE("api/customers/{id}")
    suspend fun deleteCustomer(@Path("id") id: String): Response<Void>

    @DELETE("api/segments/campaigns/{id}")
    suspend fun deletarCampanha(
        @Header("Authorization") token: String,
        @Path("id") id: String
    ): Response<Void>
}