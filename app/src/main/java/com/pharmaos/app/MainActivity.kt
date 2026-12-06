package com.pharmaos.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.pharmaos.app.core.theme.PharmaOsTheme
import com.pharmaos.app.data.AppContainer
import com.pharmaos.app.ui.PharmaOsApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = AppContainer(applicationContext)
        setContent {
            PharmaOsTheme {
                PharmaOsApp(container = container)
            }
        }
    }
}
