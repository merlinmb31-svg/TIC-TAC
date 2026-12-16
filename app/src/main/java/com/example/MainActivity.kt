package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.DataStoreGameRepository
import com.example.data.neonTicTacToeDataStore
import com.example.ui.NeonTicTacToeApp
import com.example.ui.theme.NeonTicTacToeTheme
import com.example.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            NeonTicTacToeTheme {
                val repository = remember {
                    DataStoreGameRepository(applicationContext.neonTicTacToeDataStore)
                }
                val gameViewModel: GameViewModel = viewModel(
                    factory = GameViewModel.factory(repository)
                )
                NeonTicTacToeApp(viewModel = gameViewModel)
            }
        }
    }
}
