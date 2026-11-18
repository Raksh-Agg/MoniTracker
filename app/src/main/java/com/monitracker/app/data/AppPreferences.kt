package com.monitracker.app.data

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/** Tiny key-value app settings, backed by SharedPreferences but exposed as a
 *  live StateFlow so every screen sees changes immediately. */
@Singleton
class AppPreferences @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs = context.getSharedPreferences("monitracker_prefs", Context.MODE_PRIVATE)

    private val _highlightEnabled = MutableStateFlow(
        prefs.getBoolean(KEY_HIGHLIGHT_ENABLED, false)
    )

    /** "Review highlights" feature: long-press a transaction to mark it and
     *  everything since the last highlight as reviewed. */
    val highlightEnabled: StateFlow<Boolean> = _highlightEnabled.asStateFlow()

    fun setHighlightEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_HIGHLIGHT_ENABLED, enabled).apply()
        _highlightEnabled.value = enabled
    }

    private companion object {
        const val KEY_HIGHLIGHT_ENABLED = "highlight_enabled"
    }
}
