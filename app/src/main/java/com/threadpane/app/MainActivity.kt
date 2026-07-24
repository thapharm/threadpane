package com.threadpane.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.threadpane.app.ui.ThreadPaneApp
import com.threadpane.app.ui.theme.ThreadPaneTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ThreadPaneTheme {
                ThreadPaneApp(activity = this)
            }
        }
    }
}
