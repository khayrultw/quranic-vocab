package com.khw.quranicvocab.ui.screens.vocabs.viewModel

import androidx.lifecycle.ViewModel
import com.khw.quranicvocab.data.model.Vocab
import com.khw.quranicvocab.data.repo.VocabRepo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.flatMapLatest

class VocabsViewModel(
    private val repo: VocabRepo
): ViewModel() {
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()
    private val _filter = MutableStateFlow(VocabFilter.ALL)
    val filter: StateFlow<VocabFilter> = _filter.asStateFlow()

    val vocabs: Flow<List<Vocab>> = combine(repo.getAll(), _query, _filter) { items, query, filter ->
        items.filter { vocab ->
            val matchesQuery = query.isBlank() ||
                vocab.word.contains(query, ignoreCase = true) ||
                vocab.meanings.contains(query, ignoreCase = true)
            val matchesFilter = when (filter) {
                VocabFilter.ALL -> true
                VocabFilter.LEARNED -> vocab.status
                VocabFilter.NEW -> !vocab.status
            }
            matchesQuery && matchesFilter
        }
    }

    fun getAllVocabs(): Flow<List<Vocab>> {
        return vocabs
    }

    fun setQuery(value: String) {
        _query.value = value
    }

    fun setFilter(value: VocabFilter) {
        _filter.value = value
    }

    enum class VocabFilter {
        ALL, LEARNED, NEW
    }
}
