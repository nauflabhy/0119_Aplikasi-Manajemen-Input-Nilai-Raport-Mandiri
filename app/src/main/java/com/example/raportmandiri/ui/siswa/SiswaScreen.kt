package com.example.raportmandiri.ui.siswa

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.raportmandiri.R

@Composable
fun SiswaScreen(onBack: () -> Unit, viewModel: SiswaViewModel = viewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val pad = dimensionResource(R.dimen.spacing_medium)

    Scaffold { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(pad),
            verticalArrangement = Arrangement.spacedBy(pad)
        ) {
            TextButton(onClick = onBack) { Text(stringResource(R.string.action_back)) }
            Text(stringResource(R.string.siswa_title), style = MaterialTheme.typography.headlineMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(pad)) {
                items(state.semester, key = { it.id }) { item ->
                    FilterChip(
                        selected = item.id == state.semesterId,
                        onClick = { viewModel.selectSemester(item.id) },
                        label = { Text(item.label) }
                    )
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(pad)) {
                items(state.kelas, key = { it.id }) { k ->
                    FilterChip(
                        selected = k.id == state.selectedId,
                        onClick = { viewModel.selectKelas(k.id) },
                        label = { Text(k.nama) }
                    )
                }
            }
            OutlinedTextField(
                value = state.search,
                onValueChange = viewModel::onSearch,
                label = { Text(stringResource(R.string.siswa_search)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            when {
                state.isLoading -> LinearProgressIndicator(Modifier.fillMaxWidth())
                state.error != null -> {
                    Text(stringResource(R.string.siswa_error, state.error.orEmpty()))
                    Button(onClick = { viewModel.load() }) { Text(stringResource(R.string.action_retry)) }
                }
                state.siswa.isEmpty() -> Text(stringResource(R.string.siswa_empty))
                else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(pad)) {
                    items(state.siswa, key = { it.id }) { s ->
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(pad)) {
                                Text(s.nama, style = MaterialTheme.typography.titleMedium)
                                Text(stringResource(R.string.siswa_nis, s.nis))
                                s.email?.let { Text(it) }
                            }
                        }
                    }
                }
            }
        }
    }
}
