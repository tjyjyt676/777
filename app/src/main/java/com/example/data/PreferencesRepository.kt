package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.CrmReferenceData
import com.example.model.CrmRole
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.crmDataStore: DataStore<Preferences> by preferencesDataStore(name = "krinzh_crm_prefs")

data class CrmUserPreferences(
    val isDarkTheme: Boolean = false,
    val fontScale: Float = 1.0f,
    val role: CrmRole = CrmRole.ADMIN,
    val selectedSpecialistName: String = CrmReferenceData.SPECIALISTS.first().name,
    val soundAlertsEnabled: Boolean = true
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val ACTIVE_ROLE = stringPreferencesKey("active_role")
        val SPECIALIST_NAME = stringPreferencesKey("specialist_name")
        val SOUND_ALERTS = booleanPreferencesKey("sound_alerts")
    }

    val preferencesFlow: Flow<CrmUserPreferences> = context.crmDataStore.data.map { prefs ->
        val roleName = prefs[Keys.ACTIVE_ROLE] ?: CrmRole.ADMIN.name
        val parsedRole = CrmRole.entries.firstOrNull { it.name == roleName } ?: CrmRole.ADMIN
        CrmUserPreferences(
            isDarkTheme = prefs[Keys.DARK_THEME] ?: false,
            fontScale = (prefs[Keys.FONT_SCALE] ?: 1.0f).coerceIn(0.88f, 1.38f),
            role = parsedRole,
            selectedSpecialistName = prefs[Keys.SPECIALIST_NAME]
                ?: CrmReferenceData.SPECIALISTS.first().name,
            soundAlertsEnabled = prefs[Keys.SOUND_ALERTS] ?: true
        )
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.crmDataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun setFontScale(scale: Float) {
        context.crmDataStore.edit { it[Keys.FONT_SCALE] = scale.coerceIn(0.88f, 1.38f) }
    }

    suspend fun setRole(role: CrmRole) {
        context.crmDataStore.edit { it[Keys.ACTIVE_ROLE] = role.name }
    }

    suspend fun setSelectedSpecialist(name: String) {
        context.crmDataStore.edit { it[Keys.SPECIALIST_NAME] = name }
    }

    suspend fun setSoundAlerts(enabled: Boolean) {
        context.crmDataStore.edit { it[Keys.SOUND_ALERTS] = enabled }
    }
}
