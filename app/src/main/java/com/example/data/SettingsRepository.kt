package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.PersonalityMode
import com.example.model.UserSettings
import com.example.model.VoiceLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.priyaDataStore: DataStore<Preferences> by preferencesDataStore(name = "priya_settings")

class SettingsRepository(private val context: Context) {
    private object Keys {
        val USER_NAME = stringPreferencesKey("user_name")
        val ASSISTANT_NAME = stringPreferencesKey("assistant_name")
        val PERSONALITY = stringPreferencesKey("personality_mode")
        val VOICE_LANGUAGE = stringPreferencesKey("voice_language")
        val VOICE_PITCH = floatPreferencesKey("voice_pitch")
        val SPEECH_RATE = floatPreferencesKey("speech_rate")
        val SELECTED_VOICE_NAME = stringPreferencesKey("selected_voice_name")
        val CONTINUOUS_VOICE = booleanPreferencesKey("continuous_voice")
        val HAPTIC_PULSES = booleanPreferencesKey("haptic_pulses")
        val SAVE_ACCESS_KEY = booleanPreferencesKey("save_access_key")
        val SAVED_ACCESS_KEY = stringPreferencesKey("saved_access_key")
        val PURCHASE_WEBSITE_URL = stringPreferencesKey("purchase_website_url")
        val KEY_VALIDATION_ENDPOINT = stringPreferencesKey("key_validation_endpoint")
        val YOUTUBE_TOKEN = stringPreferencesKey("youtube_token")
        val YOUTUBE_CHANNEL_ID = stringPreferencesKey("youtube_channel_id")
        val INSTAGRAM_TOKEN = stringPreferencesKey("instagram_token")
        val INSTAGRAM_ACCOUNT_ID = stringPreferencesKey("instagram_account_id")
        val GEMINI_API_KEY = stringPreferencesKey("gemini_api_key")
    }

    val settingsFlow: Flow<UserSettings> = context.priyaDataStore.data.map { prefs ->
        UserSettings(
            userName = prefs[Keys.USER_NAME] ?: "Shivam",
            assistantName = prefs[Keys.ASSISTANT_NAME] ?: "Priya",
            personalityMode = enumValues<PersonalityMode>().firstOrNull {
                it.name == prefs[Keys.PERSONALITY]
            } ?: PersonalityMode.SWEET,
            voiceLanguage = enumValues<VoiceLanguage>().firstOrNull {
                it.name == prefs[Keys.VOICE_LANGUAGE]
            } ?: VoiceLanguage.HINGLISH,
            voicePitch = (prefs[Keys.VOICE_PITCH] ?: 1.05f).coerceIn(0.6f, 1.6f),
            speechRate = (prefs[Keys.SPEECH_RATE] ?: 1.0f).coerceIn(0.6f, 1.6f),
            selectedVoiceName = prefs[Keys.SELECTED_VOICE_NAME] ?: "",
            continuousVoiceMode = prefs[Keys.CONTINUOUS_VOICE] ?: false,
            hapticPulses = prefs[Keys.HAPTIC_PULSES] ?: true,
            saveAccessKey = prefs[Keys.SAVE_ACCESS_KEY] ?: false,
            savedAccessKey = prefs[Keys.SAVED_ACCESS_KEY] ?: "",
            purchaseWebsiteUrl = prefs[Keys.PURCHASE_WEBSITE_URL]
                ?: "https://priya-ai.shivam-studio.example/plans",
            keyValidationEndpointUrl = prefs[Keys.KEY_VALIDATION_ENDPOINT] ?: "",
            youtubeAccessToken = prefs[Keys.YOUTUBE_TOKEN] ?: "",
            youtubeChannelId = prefs[Keys.YOUTUBE_CHANNEL_ID] ?: "",
            instagramAccessToken = prefs[Keys.INSTAGRAM_TOKEN] ?: "",
            instagramAccountId = prefs[Keys.INSTAGRAM_ACCOUNT_ID] ?: "",
            geminiApiKey = prefs[Keys.GEMINI_API_KEY] ?: ""
        )
    }

    suspend fun saveSettings(settings: UserSettings) {
        context.priyaDataStore.edit { prefs ->
            prefs[Keys.USER_NAME] = settings.userName.ifBlank { "Shivam" }
            prefs[Keys.ASSISTANT_NAME] = settings.assistantName.ifBlank { "Priya" }
            prefs[Keys.PERSONALITY] = settings.personalityMode.name
            prefs[Keys.VOICE_LANGUAGE] = settings.voiceLanguage.name
            prefs[Keys.VOICE_PITCH] = settings.voicePitch.coerceIn(0.6f, 1.6f)
            prefs[Keys.SPEECH_RATE] = settings.speechRate.coerceIn(0.6f, 1.6f)
            prefs[Keys.SELECTED_VOICE_NAME] = settings.selectedVoiceName
            prefs[Keys.CONTINUOUS_VOICE] = settings.continuousVoiceMode
            prefs[Keys.HAPTIC_PULSES] = settings.hapticPulses
            prefs[Keys.SAVE_ACCESS_KEY] = settings.saveAccessKey
            prefs[Keys.SAVED_ACCESS_KEY] = if (settings.saveAccessKey) settings.savedAccessKey else ""
            prefs[Keys.PURCHASE_WEBSITE_URL] = settings.purchaseWebsiteUrl
            prefs[Keys.KEY_VALIDATION_ENDPOINT] = settings.keyValidationEndpointUrl
            prefs[Keys.YOUTUBE_TOKEN] = settings.youtubeAccessToken
            prefs[Keys.YOUTUBE_CHANNEL_ID] = settings.youtubeChannelId
            prefs[Keys.INSTAGRAM_TOKEN] = settings.instagramAccessToken
            prefs[Keys.INSTAGRAM_ACCOUNT_ID] = settings.instagramAccountId
            prefs[Keys.GEMINI_API_KEY] = settings.geminiApiKey
        }
    }

    suspend fun updatePersonality(mode: PersonalityMode) {
        context.priyaDataStore.edit { prefs ->
            prefs[Keys.PERSONALITY] = mode.name
        }
    }

    suspend fun updateContinuousVoice(enabled: Boolean) {
        context.priyaDataStore.edit { prefs ->
            prefs[Keys.CONTINUOUS_VOICE] = enabled
        }
    }

    suspend fun updateSavedKey(save: Boolean, key: String) {
        context.priyaDataStore.edit { prefs ->
            prefs[Keys.SAVE_ACCESS_KEY] = save
            prefs[Keys.SAVED_ACCESS_KEY] = if (save) key else ""
        }
    }
}
