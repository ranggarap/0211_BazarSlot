package com.example.bazarslot.penyimpanan

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * REQ-10 / SEC-4: Access Token dan Refresh Token disimpan terenkripsi AES-GCM
 * dengan kunci yang dibuat dan dijaga oleh Android Keystore.
 */
class TokenStore(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("bazarslot_secure", Context.MODE_PRIVATE)

    private val sessionExpired = MutableStateFlow(false)
    val sessionExpiredEvents: StateFlow<Boolean> = sessionExpired

    @Synchronized
    fun getAccessToken(): String? = read(KEY_ACCESS)

    @Synchronized
    fun getRefreshToken(): String? = read(KEY_REFRESH)

    @Synchronized
    fun getUserJson(): String? = read(KEY_USER)

    @Synchronized
    fun saveSession(accessToken: String, refreshToken: String, userJson: String?) {
        write(KEY_ACCESS, accessToken)
        write(KEY_REFRESH, refreshToken)
        if (userJson != null) write(KEY_USER, userJson) else prefs.edit().remove(KEY_USER).apply()
        sessionExpired.value = false
    }

    @Synchronized
    fun saveAccessToken(accessToken: String) {
        write(KEY_ACCESS, accessToken)
    }

    @Synchronized
    fun saveUserJson(userJson: String?) {
        if (userJson != null) write(KEY_USER, userJson) else prefs.edit().remove(KEY_USER).apply()
    }

    @Synchronized
    fun hasSession(): Boolean = getAccessToken() != null

    @Synchronized
    fun clear() {
        prefs.edit().remove(KEY_ACCESS).remove(KEY_REFRESH).remove(KEY_USER).apply()
    }

    fun markSessionExpired() {
        sessionExpired.value = true
    }

    fun consumeSessionExpired() {
        sessionExpired.value = false
    }

    private fun write(key: String, value: String) {
        try {
            prefs.edit().putString(key, encrypt(value)).apply()
        } catch (_: Exception) {
            /* Jangan pernah menyimpan token polos bila keystore bermasalah. */
            prefs.edit().remove(key).apply()
        }
    }

    private fun read(key: String): String? {
        val encoded = prefs.getString(key, null) ?: return null
        return try {
            decrypt(encoded)
        } catch (_: Exception) {
            prefs.edit().remove(key).apply()
            null
        }
    }

    private fun secretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE).apply { load(null) }
        (keyStore.getEntry(KEY_ALIAS, null) as? KeyStore.SecretKeyEntry)?.let { return it.secretKey }

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE)
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        generator.init(spec)
        return generator.generateKey()
    }

    private fun encrypt(plain: String): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, secretKey())
        val iv = cipher.iv
        val cipherText = cipher.doFinal(plain.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(iv, Base64.NO_WRAP) + ":" +
            Base64.encodeToString(cipherText, Base64.NO_WRAP)
    }

    private fun decrypt(encoded: String): String? {
        val parts = encoded.split(":", limit = 2)
        if (parts.size != 2) return null
        val iv = Base64.decode(parts[0], Base64.NO_WRAP)
        val cipherText = Base64.decode(parts[1], Base64.NO_WRAP)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, secretKey(), GCMParameterSpec(128, iv))
        return String(cipher.doFinal(cipherText), Charsets.UTF_8)
    }

    companion object {
        private const val KEYSTORE = "AndroidKeyStore"
        private const val KEY_ALIAS = "bazarslot_token_master_key"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val KEY_ACCESS = "access_token"
        private const val KEY_REFRESH = "refresh_token"
        private const val KEY_USER = "user_json"
    }
}
