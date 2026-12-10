package com.aaserai.freecore

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class SecureKeyStore(context: Context) {
    private val prefs = EncryptedSharedPreferences.create(
        context,
        "aaser_secure_keys",
        MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )
    fun save(provider: AiProvider, key: String) { prefs.edit().putString(provider.name, key).apply() }
    fun get(provider: AiProvider): String = prefs.getString(provider.name, "") ?: ""
}
