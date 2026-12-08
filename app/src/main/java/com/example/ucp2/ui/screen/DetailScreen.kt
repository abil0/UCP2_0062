package com.example.ucp2.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ucp2.data.model.Hewan
import com.example.ucp2.viewmodel.HewanViewModel
import com.example.ucp2.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    viewModel: HewanViewModel,
    id: Int,
    onBack: () -> Unit,
    onEdit: (Int) -> Unit,
    onDeleted: () -> Unit,
    onSessionExpired: () -> Unit
) {
    val detailState by viewModel.detailState.collectAsState()
    val deleteState by viewModel.deleteState.collectAsState()
    var showConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(id) {
        viewModel.resetDeleteState()
        viewModel.loadDetail(id)
    }
    SessionExpiredEffect(detailState, onSessionExpired)
    SessionExpiredEffect(deleteState, onSessionExpired)
    LaunchedEffect(deleteState) {
        if (deleteState is UiState.Success) {
            viewModel.resetDeleteState()
            onDeleted()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Hewan") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Kembali") } }
            )
        }
    ) { innerPadding ->
        val state = detailState
        val modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .padding(16.dp)

        when {
            // id dicek agar data hewan lain yang tersisa tidak sempat tampil
            state is UiState.Success && state.data.id == id -> DetailContent(
                hewan = state.data,
                isDeleting = deleteState is UiState.Loading,
                deleteError = (deleteState as? UiState.Error)?.message,
                onEdit = { onEdit(id) },
                onDelete = { showConfirm = true },
                modifier = modifier
            )

            state is UiState.Error -> Column(
                modifier = modifier,
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(state.message, color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(12.dp))
                Button(onClick = { viewModel.loadDetail(id) }) { Text("Coba lagi") }
            }

            else -> Column(
                modifier = modifier,
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) { CircularProgressIndicator() }
        }
    }

    if (showConfirm) {
        val nama = (detailState as? UiState.Success)?.data?.nama.orEmpty()
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            title = { Text("Hapus data hewan?") },
            text = { Text("Data \"$nama\" akan dihapus permanen dan tidak bisa dikembalikan.") },
            confirmButton = {
                TextButton(onClick = {
                    showConfirm = false
                    viewModel.deleteHewan(id)
                }) { Text("Hapus") }
            },
            dismissButton = {
                TextButton(onClick = { showConfirm = false }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun DetailContent(
    hewan: Hewan,
    isDeleting: Boolean,
    deleteError: String?,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.verticalScroll(rememberScrollState())) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    hewan.nama,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                DetailRow("Jenis", hewan.jenis)
                DetailRow("Tanggal lahir", hewan.tanggalLahir?.take(10) ?: "-")
                DetailRow("Harga", formatRupiah(hewan.harga))
                DetailRow("Status", formatStatus(hewan.status))
            }
        }

        deleteError?.let {
            Spacer(Modifier.height(12.dp))
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onEdit,
            enabled = !isDeleting,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) { Text("Edit") }

        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = onDelete,
            enabled = !isDeleting,
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.error
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            if (isDeleting) {
                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
            } else {
                Text("Hapus")
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.width(120.dp)
        )
        Text(
            value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium
        )
    }
}