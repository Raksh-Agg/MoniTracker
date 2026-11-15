package com.monitracker.app.data.local.encryption

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

object SecurePreferences {
    private const val PREFS_NAME = "monitracker_secure_prefs"
    private const val KEY_DARK_MODE = "dark_mode"

    fun getInstance(context: Context): SharedPreferences {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        return EncryptedSharedPreferences.create(
            context,
            PREFS_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    fun isDarkMode(context: Context): Boolean =
        getInstance(context).getBoolean(KEY_DARK_MODE, false)

    fun setDarkMode(context: Context, dark: Boolean) {
        getInstance(context).edit().putBoolean(KEY_DARK_MODE, dark).apply()
    }
}
