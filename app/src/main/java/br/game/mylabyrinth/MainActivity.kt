package br.game.mylabyrinth

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import br.game.mylabyrinth.ui.theme.MyLabyrinthTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MyLabyrinthTheme {
                MyLabyrinthApp()
            }
        }
    }
}