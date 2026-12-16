package com.example.ui

import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.feedback.NeonSoundEngine
import com.example.ui.components.NeonBackground
import com.example.ui.components.ResetScoresDialog
import com.example.ui.screens.GameScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.viewmodel.AppDestination
import com.example.viewmodel.FeedbackEvent
import com.example.viewmodel.GameViewModel

@Composable
fun NeonTicTacToeApp(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val view = LocalView.current
    val soundEngine = remember { NeonSoundEngine() }

    DisposableEffect(Unit) {
        onDispose {
            soundEngine.release()
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.feedbackEvents.collect { event ->
            val currentSettings = viewModel.uiState.value.settings
            if (currentSettings.soundEnabled) {
                soundEngine.play(event)
            }
            if (currentSettings.vibrationEnabled) {
                val hapticConstant = when (event) {
                    FeedbackEvent.WIN -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        HapticFeedbackConstants.CONFIRM
                    } else {
                        HapticFeedbackConstants.LONG_PRESS
                    }
                    FeedbackEvent.LOSS -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        HapticFeedbackConstants.REJECT
                    } else {
                        HapticFeedbackConstants.LONG_PRESS
                    }
                    FeedbackEvent.MOVE_X,
                    FeedbackEvent.MOVE_O,
                    FeedbackEvent.DRAW,
                    FeedbackEvent.BUTTON_TAP -> HapticFeedbackConstants.KEYBOARD_TAP
                }
                view.performHapticFeedback(hapticConstant)
            }
        }
    }

    NeonBackground(modifier = modifier) {
        AnimatedContent(
            targetState = uiState.currentDestination,
            transitionSpec = {
                fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(180))
            },
            label = "screen_transition"
        ) { destination ->
            when (destination) {
                AppDestination.HOME -> {
                    HomeScreen(
                        scores = uiState.scores,
                        onPlayMode = viewModel::startNewGame,
                        onOpenSettings = viewModel::openSettings,
                        onRequestResetScores = viewModel::requestResetScores
                    )
                }

                AppDestination.GAME -> {
                    GameScreen(
                        uiState = uiState,
                        onCellClick = viewModel::onCellClicked,
                        onRestartGame = viewModel::restartGame,
                        onNavigateHome = viewModel::navigateHome
                    )
                }

                AppDestination.SETTINGS -> {
                    SettingsScreen(
                        settings = uiState.settings,
                        scores = uiState.scores,
                        onToggleSound = viewModel::toggleSound,
                        onToggleVibration = viewModel::toggleVibration,
                        onRequestResetScores = viewModel::requestResetScores,
                        onNavigateBack = viewModel::navigateHome
                    )
                }
            }
        }

        if (uiState.showResetDialog) {
            ResetScoresDialog(
                onConfirm = viewModel::confirmResetScores,
                onDismiss = viewModel::dismissResetScoresDialog
            )
        }
    }
}
