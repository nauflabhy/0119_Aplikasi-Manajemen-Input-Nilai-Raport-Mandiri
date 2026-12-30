package com.example.raportmandiri

import android.os.Bundle
import androidx.lifecycle.lifecycleScope
import com.example.raportmandiri.data.repository.SessionManager
import kotlinx.coroutines.launch
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.raportmandiri.navigation.AppNavGraph
import com.example.raportmandiri.ui.theme.RaportMandiriTheme

class MainActivity : ComponentActivity() {
    override fun onUserInteraction() {
        super.onUserInteraction()
        // Cek idle dulu, supaya sentuhan pertama tidak memperpanjang sesi kedaluwarsa
        lifecycleScope.launch {
            SessionManager.logoutIfIdle()
            SessionManager.touch()
        }
    }

    override fun onStop() {
        super.onStop()
        lifecycleScope.launch { SessionManager.saveActivity() }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RaportMandiriTheme {
                AppNavGraph()
            }
        }
    }
}