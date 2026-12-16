package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.GameOutcome
import com.example.domain.Player
import com.example.domain.ScoreBoard
import com.example.domain.UserSettings
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

val Context.neonTicTacToeDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "neon_tic_tac_toe_preferences"
)

interface GameRepository {
    val scoresFlow: Flow<ScoreBoard>
    val settingsFlow: Flow<UserSettings>

    suspend fun recordOutcome(outcome: GameOutcome)
    suspend fun resetScores()
    suspend fun setSoundEnabled(enabled: Boolean)
    suspend fun setVibrationEnabled(enabled: Boolean)
}

class DataStoreGameRepository(
    private val dataStore: DataStore<Preferences>
) : GameRepository {

    private object Keys {
        val PLAYER_X_WINS = intPreferencesKey("player_x_wins")
        val PLAYER_O_AI_WINS = intPreferencesKey("player_o_ai_wins")
        val DRAWS = intPreferencesKey("draws")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
    }

    private val safePreferences: Flow<Preferences> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }

    override val scoresFlow: Flow<ScoreBoard> = safePreferences.map { prefs ->
        ScoreBoard(
            playerXWins = prefs[Keys.PLAYER_X_WINS] ?: 0,
            playerOOrAiWins = prefs[Keys.PLAYER_O_AI_WINS] ?: 0,
            draws = prefs[Keys.DRAWS] ?: 0
        )
    }

    override val settingsFlow: Flow<UserSettings> = safePreferences.map { prefs ->
        UserSettings(
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: true
        )
    }

    override suspend fun recordOutcome(outcome: GameOutcome) {
        dataStore.edit { prefs ->
            when (outcome) {
                is GameOutcome.Win -> {
                    when (outcome.winner) {
                        Player.X -> {
                            prefs[Keys.PLAYER_X_WINS] = (prefs[Keys.PLAYER_X_WINS] ?: 0) + 1
                        }
                        Player.O -> {
                            prefs[Keys.PLAYER_O_AI_WINS] = (prefs[Keys.PLAYER_O_AI_WINS] ?: 0) + 1
                        }
                    }
                }
                GameOutcome.Draw -> {
                    prefs[Keys.DRAWS] = (prefs[Keys.DRAWS] ?: 0) + 1
                }
                GameOutcome.InProgress -> Unit
            }
        }
    }

    override suspend fun resetScores() {
        dataStore.edit { prefs ->
            prefs[Keys.PLAYER_X_WINS] = 0
            prefs[Keys.PLAYER_O_AI_WINS] = 0
            prefs[Keys.DRAWS] = 0
        }
    }

    override suspend fun setSoundEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = enabled
        }
    }

    override suspend fun setVibrationEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.VIBRATION_ENABLED] = enabled
        }
    }
}
