package com.example.ucp2.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ucp2.viewmodel.HewanViewModel
import com.example.ucp2.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KatalogScreen(
    viewModel: HewanViewModel,
    onSessionExpired: () -> Unit,
    onAddClick: () -> Unit = {},        // disambungkan di Tahap 7-8
    onItemClick: (Int) -> Unit = {}     // disambungkan di Tahap 7-8
) {
    val listState by viewModel.listState.collectAsState()
    val filtered by viewModel.filteredList.collectAsState()
    val query by viewModel.query.collectAsState()

    // Ambil data setiap kali layar ini dibuka
    LaunchedEffect(Unit) { viewModel.loadHewan() }

    // 401/403 dari backend = token tidak ada/kedaluwarsa -> kembali ke Login
    LaunchedEffect(listState) {
        val s = listState
        if (s is UiState.Error && (s.code == 401 || s.code == 403)) onSessionExpired()
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Katalog Hewan") }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = onAddClick) { Text("+ Tambah") }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = viewModel::onQueryChange,
                label = { Text("Cari nama atau jenis hewan") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))

            when (val state = listState) {
                UiState.Idle, UiState.Loading -> CenterContent {
                    CircularProgressIndicator()
                }

                is UiState.Error -> CenterContent {
                    Text(
                        text = state.message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { viewModel.loadHewan() }) { Text("Coba lagi") }
                }

                is UiState.Success -> when {
                    state.data.isEmpty() -> CenterContent {
                        Text("Belum ada data hewan", style = MaterialTheme.typography.bodyLarge)
                    }
                    filtered.isEmpty() -> CenterContent {
                        Text(
                            "Tidak ada hasil untuk \"$query\"",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                    else -> LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 88.dp) // ruang untuk tombol Tambah
                    ) {
                        items(filtered, key = { it.id }) { hewan ->
                            Card(
                                onClick = { onItemClick(hewan.id) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(Modifier.padding(16.dp)) {
                                    Text(
                                        hewan.nama,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(hewan.jenis, style = MaterialTheme.typography.bodyMedium)
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        formatRupiah(hewan.harga),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        formatStatus(hewan.status),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// Pembungkus untuk konten di tengah layar (loading, error, kosong)
@Composable
private fun CenterContent(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content
    )
}