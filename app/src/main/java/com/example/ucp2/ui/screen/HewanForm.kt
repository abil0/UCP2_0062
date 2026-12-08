package com.example.ucp2.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ucp2.data.model.Hewan
import com.example.ucp2.data.model.HewanRequest
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Locale

// Pesan error per kolom (null = kolom valid)
data class HewanFormErrors(
    val nama: String? = null,
    val jenis: String? = null,
    val harga: String? = null,
    val tanggal: String? = null
) {
    val hasError: Boolean
        get() = nama != null || jenis != null || harga != null || tanggal != null
}

private fun isValidDate(text: String): Boolean {
    if (!Regex("""\d{4}-\d{2}-\d{2}""").matches(text)) return false
    return try {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }.parse(text) != null
    } catch (e: ParseException) {
        false
    }
}

fun validateHewanForm(nama: String, jenis: String, harga: String, tanggal: String): HewanFormErrors {
    val hargaInt = harga.toIntOrNull()
    return HewanFormErrors(
        nama = if (nama.isBlank()) "Nama hewan wajib diisi" else null,
        jenis = if (jenis.isBlank()) "Jenis hewan wajib diisi" else null,
        harga = when {
            harga.isBlank() -> "Harga wajib diisi"
            hargaInt == null -> "Harga terlalu besar"
            hargaInt <= 0 -> "Harga harus lebih dari 0"
            else -> null
        },
        tanggal = if (tanggal.isNotBlank() && !isValidDate(tanggal.trim()))
            "Tanggal tidak valid, gunakan format YYYY-MM-DD" else null
    )
}

@Composable
fun HewanForm(
    initial: Hewan?,
    isSaving: Boolean,
    errorMessage: String?,
    submitLabel: String,
    onSubmit: (HewanRequest) -> Unit,
    modifier: Modifier = Modifier
) {
    var nama by remember { mutableStateOf(initial?.nama ?: "") }
    var jenis by remember { mutableStateOf(initial?.jenis ?: "") }
    var harga by remember { mutableStateOf(initial?.harga?.toString() ?: "") }
    var tanggal by remember { mutableStateOf(initial?.tanggalLahir?.take(10) ?: "") }
    var status by remember { mutableStateOf(initial?.status ?: "tersedia") }
    var errors by remember { mutableStateOf(HewanFormErrors()) }

    Column(
        modifier = modifier
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = nama,
            onValueChange = { nama = it },
            label = { Text("Nama hewan") },
            singleLine = true,
            enabled = !isSaving,
            isError = errors.nama != null,
            supportingText = errors.nama?.let { { Text(it) } },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = jenis,
            onValueChange = { jenis = it },
            label = { Text("Jenis (contoh: Sapi, Kambing)") },
            singleLine = true,
            enabled = !isSaving,
            isError = errors.jenis != null,
            supportingText = errors.jenis?.let { { Text(it) } },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = harga,
            onValueChange = { input -> harga = input.filter { it.isDigit() }.take(10) },
            label = { Text("Harga (Rp)") },
            singleLine = true,
            enabled = !isSaving,
            isError = errors.harga != null,
            supportingText = errors.harga?.let { { Text(it) } },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = tanggal,
            onValueChange = { tanggal = it },
            label = { Text("Tanggal lahir (YYYY-MM-DD)") },
            singleLine = true,
            enabled = !isSaving,
            isError = errors.tanggal != null,
            supportingText = { Text(errors.tanggal ?: "Boleh dikosongkan") },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            modifier = Modifier.fillMaxWidth()
        )

        Text("Status", style = MaterialTheme.typography.labelLarge)
        Row {
            StatusOption("Tersedia", status == "tersedia", !isSaving) { status = "tersedia" }
            Spacer(Modifier.padding(horizontal = 8.dp))
            StatusOption("Terjual", status == "terjual", !isSaving) { status = "terjual" }
        }

        // Error dari server (misal koneksi gagal atau data ditolak backend)
        errorMessage?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.height(4.dp))
        Button(
            onClick = {
                val result = validateHewanForm(nama, jenis, harga, tanggal)
                errors = result
                if (!result.hasError) {
                    onSubmit(
                        HewanRequest(
                            nama = nama.trim(),
                            jenis = jenis.trim(),
                            tanggalLahir = tanggal.trim().ifEmpty { null },
                            harga = harga.toInt(),
                            status = status
                        )
                    )
                }
            },
            enabled = !isSaving,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            if (isSaving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text(submitLabel)
            }
        }
    }
}

@Composable
private fun StatusOption(label: String, selected: Boolean, enabled: Boolean, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.clickable(enabled = enabled, onClick = onClick)
    ) {
        RadioButton(selected = selected, onClick = onClick, enabled = enabled)
        Text(label)
    }
}