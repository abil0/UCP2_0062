package com.example.ternakku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.ui.screen.KatalogScreen
import com.example.ternakku.ui.screen.LoginScreen
import com.example.ternakku.ui.theme.TernakKUTheme
import com.example.ternakku.viewmodel.AuthViewModel
import com.example.ternakku.viewmodel.HewanViewModel
import com.example.ternakku.viewmodel.ViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as TernakKUApp).container

        setContent {
            TernakKUTheme {
                val factory = remember { ViewModelFactory(container) }
                val authViewModel: AuthViewModel = viewModel(factory = factory)
                val isLoggedIn by authViewModel.isLoggedIn.collectAsState()

                Surface(modifier = Modifier.fillMaxSize()) {
                    when (isLoggedIn) {
                        null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                        false -> LoginScreen(authViewModel)
                        true -> {
                            val hewanViewModel: HewanViewModel = viewModel(factory = factory)
                            // SEMENTARA: diganti Navigation Compose di Tahap 8
                            KatalogScreen(
                                viewModel = hewanViewModel,
                                onSessionExpired = { authViewModel.onSessionExpired() }
                            )
                        }
                    }
                }
            }
        }
    }
}