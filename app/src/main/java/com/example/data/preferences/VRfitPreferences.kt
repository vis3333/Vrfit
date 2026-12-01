package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.WeightUnit
import com.example.ui.theme.VRfitThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.vrfitDataStore: DataStore<Preferences> by preferencesDataStore(name = "vrfit_preferences")

data class UserSettings(
    val themeMode: VRfitThemeMode = VRfitThemeMode.MODERN_DARK,
    val weightUnit: WeightUnit = WeightUnit.KG,
    val defaultRestSeconds: Int = 90,
    val timerSoundEnabled: Boolean = true,
    val timerHapticsEnabled: Boolean = true,
    val healthConnectAutoExport: Boolean = true
)

class VRfitPreferences(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val WEIGHT_UNIT = stringPreferencesKey("weight_unit")
        val DEFAULT_REST_SECONDS = intPreferencesKey("default_rest_seconds")
        val TIMER_SOUND = booleanPreferencesKey("timer_sound")
        val TIMER_HAPTICS = booleanPreferencesKey("timer_haptics")
        val HC_AUTO_EXPORT = booleanPreferencesKey("hc_auto_export")
    }

    val settingsFlow: Flow<UserSettings> = context.vrfitDataStore.data.map { prefs ->
        UserSettings(
            themeMode = VRfitThemeMode.fromId(prefs[Keys.THEME_MODE]),
            weightUnit = if (prefs[Keys.WEIGHT_UNIT] == WeightUnit.LB.name) WeightUnit.LB else WeightUnit.KG,
            defaultRestSeconds = prefs[Keys.DEFAULT_REST_SECONDS] ?: 90,
            timerSoundEnabled = prefs[Keys.TIMER_SOUND] ?: true,
            timerHapticsEnabled = prefs[Keys.TIMER_HAPTICS] ?: true,
            healthConnectAutoExport = prefs[Keys.HC_AUTO_EXPORT] ?: true
        )
    }

    suspend fun setThemeMode(mode: VRfitThemeMode) {
        context.vrfitDataStore.edit { it[Keys.THEME_MODE] = mode.id }
    }

    suspend fun setWeightUnit(unit: WeightUnit) {
        context.vrfitDataStore.edit { it[Keys.WEIGHT_UNIT] = unit.name }
    }

    suspend fun setDefaultRestSeconds(seconds: Int) {
        context.vrfitDataStore.edit { it[Keys.DEFAULT_REST_SECONDS] = seconds.coerceIn(15, 600) }
    }

    suspend fun setTimerSoundEnabled(enabled: Boolean) {
        context.vrfitDataStore.edit { it[Keys.TIMER_SOUND] = enabled }
    }

    suspend fun setTimerHapticsEnabled(enabled: Boolean) {
        context.vrfitDataStore.edit { it[Keys.TIMER_HAPTICS] = enabled }
    }

    suspend fun setHealthConnectAutoExport(enabled: Boolean) {
        context.vrfitDataStore.edit { it[Keys.HC_AUTO_EXPORT] = enabled }
    }
}
