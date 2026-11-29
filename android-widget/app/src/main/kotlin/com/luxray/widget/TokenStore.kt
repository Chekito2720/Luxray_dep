package com.luxray.widget

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

/** Guarda el JWT del usuario cifrado en el dispositivo. */
object TokenStore {
    private const val PREFS = "luxray_secure_prefs"
    private const val TOKEN = "jwt"

    private fun prefs(context: Context) = EncryptedSharedPreferences.create(
        context.applicationContext,
        PREFS,
        MasterKey.Builder(context.applicationContext)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun save(context: Context, token: String) {
        prefs(context).edit().putString(TOKEN, token).apply()
    }

    fun get(context: Context): String? = prefs(context).getString(TOKEN, null)

    fun clear(context: Context) {
        prefs(context).edit().remove(TOKEN).apply()
    }
}
