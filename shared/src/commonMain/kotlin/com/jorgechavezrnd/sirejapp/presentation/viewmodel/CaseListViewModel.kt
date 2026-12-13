package com.jorgechavezrnd.sirejapp.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jorgechavezrnd.sirejapp.domain.model.CaseMatter
import com.jorgechavezrnd.sirejapp.domain.repository.CaseRepository
import com.jorgechavezrnd.sirejapp.presentation.state.CaseListUiState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

class CaseListViewModel(
    private val repository: CaseRepository,
) : ViewModel() {

    var query by mutableStateOf("")
        private set

    var matterFilter by mutableStateOf(CaseMatter.ALL)
        private set

    private val retryTrigger = MutableStateFlow(0)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<CaseListUiState> =
        combine(
            snapshotFlow { query },
            snapshotFlow { matterFilter },
            retryTrigger,
        ) { query, matter, _ -> query to matter }
            .flatMapLatest { (query, matter) ->
                repository.searchCases(query, matter)
                    .map { cases ->
                        if (cases.isEmpty()) CaseListUiState.Empty() else CaseListUiState.Success(cases)
                    }
                    .catch { error ->
                        emit(CaseListUiState.Error(error.message ?: "Error desconocido al cargar los casos"))
                    }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = CaseListUiState.Loading,
            )

    fun onQueryChange(newQuery: String) {
        query = newQuery
    }

    fun onMatterFilterChange(newMatter: String) {
        matterFilter = newMatter
    }

    fun clearFilters() {
        query = ""
        matterFilter = CaseMatter.ALL
    }

    fun retry() {
        retryTrigger.update { it + 1 }
    }
}