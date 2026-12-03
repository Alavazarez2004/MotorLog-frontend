package com.universidad.motorlog.data.local

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

data class BiometricAccount(
    val email: String,
    val fullName: String,
    val savedPassword: String
)

class SessionManager(context: Context) {

    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val prefs = EncryptedSharedPreferences.create(
        context,
        "motorlog_secure_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    private val _userNameFlow = MutableStateFlow(prefs.getString("active_full_name", null))
    val userNameFlow: StateFlow<String?> = _userNameFlow.asStateFlow()

    private val _userEmailFlow = MutableStateFlow(prefs.getString("active_email", null))
    val userEmailFlow: StateFlow<String?> = _userEmailFlow.asStateFlow()

    private val _biometricAccountsFlow = MutableStateFlow(loadBiometricAccounts())
    val biometricAccountsFlow: StateFlow<List<BiometricAccount>> = _biometricAccountsFlow.asStateFlow()

    // Credenciales temporales en RAM mientras el usuario decide si vincula su huella
    private var pendingBioAccount: BiometricAccount? = null

    fun setPendingBiometricCredentials(email: String, fullName: String, password: String) {
        pendingBioAccount = BiometricAccount(
            email = email.trim().lowercase(),
            fullName = fullName.trim(),
            savedPassword = password
        )
    }

    fun confirmPendingBiometricBinding() {
        val pending = pendingBioAccount ?: return
        if (pending.savedPassword.isNotBlank()) {
            bindBiometricAccount(pending.email, pending.fullName, pending.savedPassword)
        }
        pendingBioAccount = null
    }

    fun clearPendingBiometricCredentials() {
        pendingBioAccount = null
    }

    // --- SESIÓN ACTIVA ---
    fun saveSession(token: String, email: String, fullName: String = "") {
        prefs.edit()
            .putString("active_token", token)
            .putString("active_email", email)
            .putString("active_full_name", fullName)
            .apply()
        _userEmailFlow.value = email
        _userNameFlow.value = fullName
    }

    fun getToken(): String? = prefs.getString("active_token", null)
    fun getActiveEmail(): String? = prefs.getString("active_email", null)
    fun getActiveFullName(): String? = prefs.getString("active_full_name", null)

    fun clearSession() {
        pendingBioAccount = null
        prefs.edit()
            .remove("active_token")
            .remove("active_email")
            .remove("active_full_name")
            .apply()
        _userEmailFlow.value = null
        _userNameFlow.value = null
    }

    fun logout() = clearSession()

    // --- HUELLAS POR USUARIO ---
    fun bindBiometricsToCurrentUser() {
        confirmPendingBiometricBinding()
    }

    fun bindBiometricAccount(email: String, fullName: String, password: String) {
        val current = loadBiometricAccounts()
            .filterNot { it.email.equals(email, ignoreCase = true) }
            .toMutableList()
        current.add(
            BiometricAccount(
                email = email.trim().lowercase(),
                fullName = fullName.trim(),
                savedPassword = password
            )
        )
        saveBiometricAccounts(current)
    }

    fun removeBiometricAccount(email: String) {
        val updated = loadBiometricAccounts().filterNot { it.email.equals(email, ignoreCase = true) }
        saveBiometricAccounts(updated)
    }

    fun isBiometricEnabledFor(email: String): Boolean =
        loadBiometricAccounts().any { it.email.equals(email.trim(), ignoreCase = true) }

    private fun saveBiometricAccounts(list: List<BiometricAccount>) {
        val array = JSONArray()
        list.forEach { acc ->
            val obj = JSONObject().apply {
                put("email", acc.email)
                put("fullName", acc.fullName)
                put("savedPassword", acc.savedPassword)
            }
            array.put(obj)
        }
        prefs.edit().putString("biometric_accounts_json", array.toString()).apply()
        _biometricAccountsFlow.value = list
    }

    private fun loadBiometricAccounts(): List<BiometricAccount> {
        val raw = prefs.getString("biometric_accounts_json", null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            List(array.length()) { i ->
                val obj = array.getJSONObject(i)
                BiometricAccount(
                    email = obj.getString("email"),
                    fullName = obj.getString("fullName"),
                    savedPassword = obj.getString("savedPassword")
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
    fun registerBiometricAccount(email: String, fullName: String) {}

    fun getOrCreateDeviceId(): String {
        val existing = prefs.getString("device_uuid", null)
        if (!existing.isNullOrBlank()) return existing
        val created = java.util.UUID.randomUUID().toString()
        prefs.edit().putString("device_uuid", created).apply()
        return created
    }

    fun getDeviceModelLabel(): String {
        val raw = "${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}".trim()
        return raw.split(" ")
            .filter { it.isNotBlank() }
            .joinToString(" ") { word ->
                word.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
            }
            .ifBlank { "Dispositivo Android" }
    }

    fun getOsVersionLabel(): String = "Android ${android.os.Build.VERSION.RELEASE}"
}