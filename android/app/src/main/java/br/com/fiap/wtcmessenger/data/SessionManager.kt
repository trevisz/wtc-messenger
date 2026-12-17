package br.com.fiap.wtcmessenger.data

object SessionManager {
    var token: String? = null
    var role: String? = null
    var customerId: String? = null

    fun startSession(token: String, role: String, customerId: String?) {
        this.token = token
        this.role = role
        this.customerId = customerId
    }

    fun clear() {
        token = null
        role = null
        customerId = null
    }
}