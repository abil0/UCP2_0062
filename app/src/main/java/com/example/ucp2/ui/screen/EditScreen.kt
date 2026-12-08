package com.example.ucp2.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ucp2.viewmodel.HewanViewModel
import com.example.ucp2.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditScreen(
    viewModel: HewanViewModel,
    id: Int,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    onSessionExpired: () -> Unit
) {
    val detailState by viewModel.detailState.collectAsState()
    val saveState by viewModel.saveState.collectAsState()

    LaunchedEffect(id) {
        viewModel.resetSaveState()
        viewModel.loadDetail(id)
    }
    SessionExpiredEffect(detailState, onSessionExpired)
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
                title = { Text("Edit Hewan") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Kembali") } }
            )
        }
    ) { innerPadding ->
        val state = detailState
        val centerModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .padding(16.dp)

        when {
            // Form baru ditampilkan setelah data lama selesai dimuat, supaya kolom terisi
            state is UiState.Success && state.data.id == id -> HewanForm(
                initial = state.data,
                isSaving = saveState is UiState.Loading,
                errorMessage = (saveState as? UiState.Error)?.message,
                submitLabel = "Simpan Perubahan",
                onSubmit = { viewModel.updateHewan(id, it) },
                modifier = Modifier.padding(innerPadding)
            )

            state is UiState.Error -> Column(
                modifier = centerModifier,
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(state.message, color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(12.dp))
                Button(onClick = { viewModel.loadDetail(id) }) { Text("Coba lagi") }
            }

            else -> Column(
                modifier = centerModifier,
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) { CircularProgressIndicator() }
        }
    }
}