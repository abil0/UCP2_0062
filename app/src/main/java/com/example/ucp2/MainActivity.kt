package com.example.ucp2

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
import com.example.ucp2.ui.navigation.AppNavGraph
import com.example.ucp2.ui.theme.TernakKUTheme
import com.example.ucp2.viewmodel.AuthViewModel
import com.example.ucp2.viewmodel.HewanViewModel
import com.example.ucp2.viewmodel.ViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as TernakKUApp).container

        setContent {
            TernakKUTheme {
                val factory = remember { ViewModelFactory(container) }
                val authViewModel: AuthViewModel = viewModel(factory = factory)
                val hewanViewModel: HewanViewModel = viewModel(factory = factory)
                val isLoggedIn by authViewModel.isLoggedIn.collectAsState()

                Surface(modifier = Modifier.fillMaxSize()) {
                    val loggedIn = isLoggedIn
                    if (loggedIn == null) {
                        // Sedang mengecek token di DataStore
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    } else {
                        AppNavGraph(
                            authViewModel = authViewModel,
                            hewanViewModel = hewanViewModel,
                            isLoggedInAtStart = loggedIn
                        )
                    }
                }
            }
        }
    }
}