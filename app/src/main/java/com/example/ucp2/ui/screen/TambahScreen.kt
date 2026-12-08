package com.example.ucp2.ui.screen

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.ucp2.viewmodel.HewanViewModel
import com.example.ucp2.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TambahScreen(
    viewModel: HewanViewModel,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    onSessionExpired: () -> Unit
) {
    val saveState by viewModel.saveState.collectAsState()

    // Bersihkan sisa status dari form sebelumnya
    LaunchedEffect(Unit) { viewModel.resetSaveState() }
    SessionExpiredEffect(saveState, onSessionExpired)
    LaunchedEffect(saveState) {
        if (saveState is UiState.Success) {
            viewModel.resetSaveState()
            onSaved()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tambah Hewan") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Kembali") } }
            )
        }
    ) { innerPadding ->
        HewanForm(
            initial = null,
            isSaving = saveState is UiState.Loading,
            errorMessage = (saveState as? UiState.Error)?.message,
            submitLabel = "Simpan",
            onSubmit = { viewModel.createHewan(it) },
            modifier = Modifier.padding(innerPadding)
        )
    }
}
