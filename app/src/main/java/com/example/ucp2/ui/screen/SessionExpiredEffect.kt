package com.example.ucp2.ui.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.example.ucp2.viewmodel.UiState

@Composable
fun SessionExpiredEffect(state: UiState<*>, onSessionExpired: () -> Unit) {
    LaunchedEffect(state) {
        if (state is UiState.Error && (state.code == 401 || state.code == 403)) {
            onSessionExpired()
        }
    }
}