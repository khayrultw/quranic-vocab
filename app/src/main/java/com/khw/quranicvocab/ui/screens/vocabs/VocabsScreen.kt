package com.khw.quranicvocab.ui.screens.vocabs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.khw.quranicvocab.data.model.Vocab
import com.khw.quranicvocab.ui.screens.vocabs.viewModel.VocabsViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun VocabsScreen(
    viewModel: VocabsViewModel = koinViewModel()
) {
    val items by viewModel.getAllVocabs().collectAsState(initial = emptyList())
    val query by viewModel.query.collectAsState()
    val filter by viewModel.filter.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .padding(horizontal = 12.dp)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = viewModel::setQuery,
            label = { Text("Search vocabulary") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = filter == VocabsViewModel.VocabFilter.ALL,
                onClick = { viewModel.setFilter(VocabsViewModel.VocabFilter.ALL) },
                label = { Text("All") }
            )
            FilterChip(
                selected = filter == VocabsViewModel.VocabFilter.LEARNED,
                onClick = { viewModel.setFilter(VocabsViewModel.VocabFilter.LEARNED) },
                label = { Text("Learned") }
            )
            FilterChip(
                selected = filter == VocabsViewModel.VocabFilter.NEW,
                onClick = { viewModel.setFilter(VocabsViewModel.VocabFilter.NEW) },
                label = { Text("New") }
            )
        }
        Spacer(Modifier.height(8.dp))

        if (items.isEmpty()) {
            Text(
                "No vocabulary matches",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 48.dp),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleMedium
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(280.dp),
                state = rememberLazyGridState(),
                contentPadding = PaddingValues(bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(items, key = { it.id }) { vocab ->
                    VocabItem(vocab)
                }
            }
        }
    }
}

@Composable
fun VocabItem(vocab: Vocab) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = vocab.word, style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = vocab.meanings, style = MaterialTheme.typography.bodyLarge)
            if (vocab.status) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Learned",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
