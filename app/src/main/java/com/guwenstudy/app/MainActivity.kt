package com.guwenstudy.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.guwenstudy.app.ui.GuwenTheme
import com.guwenstudy.app.ui.MainScreen
import com.guwenstudy.app.ui.MainViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val ui by viewModel.ui.collectAsState()
            GuwenTheme(darkTheme = ui.darkTheme) {
                MainScreen(viewModel = viewModel)
            }
        }
    }
}
