package com.example.ucp2.viewmodel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2.data.api.ApiException
import com.example.ucp2.data.model.Hewan
import com.example.ucp2.data.repository.HewanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HewanViewModel(private val repository: HewanRepository) : ViewModel() {

    // Status pengambilan data dari API (Idle / Loading / Success / Error)
    private val _listState = MutableStateFlow<UiState<List<Hewan>>>(UiState.Idle)
    val listState: StateFlow<UiState<List<Hewan>>> = _listState.asStateFlow()

    // Teks yang diketik di kolom pencarian
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    // Daftar yang sudah difilter: otomatis dihitung ulang saat data atau teks pencarian berubah
    val filteredList: StateFlow<List<Hewan>> = combine(_listState, _query) { state, q ->
        val list = if (state is UiState.Success) state.data else emptyList()
        val keyword = q.trim()
        if (keyword.isEmpty()) list
        else list.filter {
            it.nama.contains(keyword, ignoreCase = true) ||
                    it.jenis.contains(keyword, ignoreCase = true)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun loadHewan() {
        if (_listState.value is UiState.Loading) return
        viewModelScope.launch {
            _listState.value = UiState.Loading
            repository.getAll().fold(
                onSuccess = { _listState.value = UiState.Success(it) },
                onFailure = { e ->
                    _listState.value = UiState.Error(
                        e.message ?: "Gagal memuat data",
                        (e as? ApiException)?.code
                    )
                }
            )
        }
    }

    fun onQueryChange(newQuery: String) {
        _query.value = newQuery
    }
}