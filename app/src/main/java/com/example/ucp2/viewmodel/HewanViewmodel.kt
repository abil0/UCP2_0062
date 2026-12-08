package com.example.ucp2.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2.data.api.ApiException
import com.example.ucp2.data.model.Hewan
import com.example.ucp2.data.model.HewanRequest
import com.example.ucp2.data.repository.HewanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HewanViewModel(private val repository: HewanRepository) : ViewModel() {

    // ---------- Daftar + pencarian ----------
    private val _listState = MutableStateFlow<UiState<List<Hewan>>>(UiState.Idle)
    val listState: StateFlow<UiState<List<Hewan>>> = _listState.asStateFlow()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    val filteredList: StateFlow<List<Hewan>> = combine(_listState, _query) { state, q ->
        val list = if (state is UiState.Success) state.data else emptyList()
        val keyword = q.trim()
        if (keyword.isEmpty()) list
        else list.filter {
            it.nama.contains(keyword, ignoreCase = true) ||
                    it.jenis.contains(keyword, ignoreCase = true)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // ---------- Detail, simpan (tambah/edit), hapus ----------
    private val _detailState = MutableStateFlow<UiState<Hewan>>(UiState.Idle)
    val detailState: StateFlow<UiState<Hewan>> = _detailState.asStateFlow()

    private val _saveState = MutableStateFlow<UiState<Hewan>>(UiState.Idle)
    val saveState: StateFlow<UiState<Hewan>> = _saveState.asStateFlow()

    private val _deleteState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val deleteState: StateFlow<UiState<String>> = _deleteState.asStateFlow()

    private fun Throwable.toUiError(default: String) =
        UiState.Error(message ?: default, (this as? ApiException)?.code)

    fun loadHewan() {
        if (_listState.value is UiState.Loading) return
        viewModelScope.launch {
            _listState.value = UiState.Loading
            repository.getAll().fold(
                onSuccess = { _listState.value = UiState.Success(it) },
                onFailure = { _listState.value = it.toUiError("Gagal memuat data") }
            )
        }
    }

    fun onQueryChange(newQuery: String) {
        _query.value = newQuery
    }

    fun loadDetail(id: Int) {
        viewModelScope.launch {
            _detailState.value = UiState.Loading
            repository.getById(id).fold(
                onSuccess = { _detailState.value = UiState.Success(it) },
                onFailure = { _detailState.value = it.toUiError("Gagal memuat detail") }
            )
        }
    }

    fun createHewan(request: HewanRequest) {
        if (_saveState.value is UiState.Loading) return
        viewModelScope.launch {
            _saveState.value = UiState.Loading
            repository.create(request).fold(
                onSuccess = { _saveState.value = UiState.Success(it) },
                onFailure = { _saveState.value = it.toUiError("Gagal menyimpan data") }
            )
        }
    }

    fun updateHewan(id: Int, request: HewanRequest) {
        if (_saveState.value is UiState.Loading) return
        viewModelScope.launch {
            _saveState.value = UiState.Loading
            repository.update(id, request).fold(
                onSuccess = { _saveState.value = UiState.Success(it) },
                onFailure = { _saveState.value = it.toUiError("Gagal mengubah data") }
            )
        }
    }

    fun deleteHewan(id: Int) {
        if (_deleteState.value is UiState.Loading) return
        viewModelScope.launch {
            _deleteState.value = UiState.Loading
            repository.delete(id).fold(
                onSuccess = { _deleteState.value = UiState.Success(it) },
                onFailure = { _deleteState.value = it.toUiError("Gagal menghapus data") }
            )
        }
    }

    fun resetSaveState() { _saveState.value = UiState.Idle }
    fun resetDeleteState() { _deleteState.value = UiState.Idle }

    // Dipanggil saat sesi berakhir agar tidak ada state lama yang tersisa
    fun resetAll() {
        _listState.value = UiState.Idle
        _detailState.value = UiState.Idle
        _saveState.value = UiState.Idle
        _deleteState.value = UiState.Idle
        _query.value = ""
    }
}
