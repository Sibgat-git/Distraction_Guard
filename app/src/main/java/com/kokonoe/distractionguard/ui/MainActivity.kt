package com.kokonoe.distractionguard.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.kokonoe.distractionguard.ui.navigation.NavGraph
import com.kokonoe.distractionguard.ui.theme.DistractionGuardTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DistractionGuardTheme {
                val navController = rememberNavController()
                NavGraph(navController = navController)
            }
        }
    }
}
