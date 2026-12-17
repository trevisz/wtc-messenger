package br.com.fiap.wtcmessenger.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.fiap.wtcmessenger.model.LoginRequest
import br.com.fiap.wtcmessenger.model.LoginResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {

    private val _isLogged = MutableStateFlow(false)
    val isLogged = _isLogged.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError = _loginError.asStateFlow()

    private val apiService = br.com.fiap.wtcmessenger.data.RetrofitClient.apiService

    fun login(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            _loginError.value = "Preencha todos os campos."
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _loginError.value = null

            try {
                val response = apiService.login(LoginRequest(email, pass))

                if (response.isSuccessful && response.body() != null) {
                    val loginBody: br.com.fiap.wtcmessenger.model.LoginResponse = response.body()!!

                    br.com.fiap.wtcmessenger.data.SessionManager.startSession(
                        token = loginBody.token,
                        role = loginBody.role,
                        customerId = loginBody.customerId
                    )

                    _isLogged.value = true
                } else {
                    _loginError.value = "E-mail ou senha inválidos."
                }
            } catch (e: Exception) {
                _loginError.value = "Erro ao conectar ao servidor. Verifique o backend!"
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun logout() {
        br.com.fiap.wtcmessenger.data.SessionManager.clear()
        _isLogged.value = false
    }

    private val _chatUnread = MutableStateFlow(0)
    val chatUnread = _chatUnread.asStateFlow()

    fun simulateIncomingChat() { _chatUnread.value = _chatUnread.value + 1 }
    fun clearChatUnread() { _chatUnread.value = 0 }
    fun markOpened(any: Any) { /* no-op p/ Sprint 1 */ }
}