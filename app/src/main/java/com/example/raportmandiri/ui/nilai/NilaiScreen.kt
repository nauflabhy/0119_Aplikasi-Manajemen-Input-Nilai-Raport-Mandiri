package com.example.raportmandiri.ui.nilai

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.raportmandiri.R
import com.example.raportmandiri.data.remote.MasterDto

@Composable
fun NilaiScreen(onBack: () -> Unit, viewModel: NilaiViewModel = viewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val pad = dimensionResource(R.dimen.spacing_medium)
    val kembali = { if (state.siswa == null) onBack() else viewModel.kembali() }
    var konfirmasi by remember { mutableStateOf(false) }
    BackHandler(onBack = kembali)

    if (konfirmasi) {
        AlertDialog(
            onDismissRequest = { konfirmasi = false },
            title = { Text(stringResource(R.string.nilai_delete_title)) },
            text = { Text(stringResource(R.string.nilai_delete_message)) },
            confirmButton = {
                TextButton(onClick = { konfirmasi = false; viewModel.hapus() }) {
                    Text(stringResource(R.string.action_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { konfirmasi = false }) { Text(stringResource(R.string.action_cancel)) }
            }
        )
    }

    val formSiap = state.mapel != null && !state.isLoading && state.error == null

    Scaffold(
        bottomBar = {
            // Tombol Simpan selalu terlihat tanpa menggulir (SRS 4.1)
            if (formSiap) {
                Row(
                    Modifier.fillMaxWidth().navigationBarsPadding().imePadding().padding(pad),
                    horizontalArrangement = Arrangement.spacedBy(pad)
                ) {
                    OutlinedButton(
                        onClick = viewModel::hitung,
                        enabled = !state.busy && state.input.all { nilaiValid(it) != null },
                        modifier = Modifier.weight(1f)
                    ) { Text(stringResource(R.string.nilai_total)) }
                    Button(
                        onClick = viewModel::simpan,
                        enabled = !state.busy && state.total != null,
                        modifier = Modifier.weight(1f)
                    ) { Text(stringResource(R.string.action_save)) }
                }
            }
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(pad),
            verticalArrangement = Arrangement.spacedBy(pad)
        ) {
            TextButton(onClick = kembali) { Text(stringResource(R.string.action_back)) }
            Text(stringResource(R.string.nilai_title), style = MaterialTheme.typography.headlineMedium)
            state.siswa?.let { Text("${it.nama} (${it.nis})", style = MaterialTheme.typography.titleMedium) }

            if (state.siswa == null) {
                Pilihan(state.kelas, state.kelasId, viewModel::pilihKelas) { it.nama.orEmpty() }
                Pilihan(state.semester, state.semesterId, viewModel::pilihSemester) { "${it.jenis} ${it.tahunAjaran}" }
                OutlinedTextField(
                    value = state.search,
                    onValueChange = viewModel::cari,
                    label = { Text(stringResource(R.string.siswa_search)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            when {
                state.isLoading -> LinearProgressIndicator(Modifier.fillMaxWidth())
                state.error != null -> {
                    Text(state.error.orEmpty(), color = MaterialTheme.colorScheme.error)
                    Button(onClick = { viewModel.load() }) { Text(stringResource(R.string.action_retry)) }
                }
                state.mapel != null -> FormNilai(state, viewModel::ubahInput) { konfirmasi = true }
                state.siswa != null -> {
                    if (state.saved) Text(stringResource(R.string.nilai_saved), color = MaterialTheme.colorScheme.primary)
                    if (state.daftarMapel.isEmpty()) Text(stringResource(R.string.nilai_no_subject))
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(pad)) {
                        items(state.daftarMapel, key = { it.mataPelajaranId }) { m ->
                            Card(onClick = { viewModel.pilihMapel(m) }, modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(pad)) {
                                    Text(m.nama, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        m.nilaiAkhir?.let { stringResource(R.string.nilai_final, it.rapi()) }
                                            ?: stringResource(R.string.nilai_empty)
                                    )
                                }
                            }
                        }
                    }
                }
                state.daftarSiswa.isEmpty() -> Text(stringResource(R.string.siswa_empty))
                else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(pad)) {
                    items(state.daftarSiswa, key = { it.id }) { s ->
                        Card(onClick = { viewModel.pilihSiswa(s) }, modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(pad)) {
                                Text(s.nama, style = MaterialTheme.typography.titleMedium)
                                Text(stringResource(R.string.siswa_nis, s.nis))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Pilihan(items: List<MasterDto>, selected: Int?, onPick: (Int) -> Unit, label: (MasterDto) -> String) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small))) {
        items(items, key = { it.id }) {
            FilterChip(selected = it.id == selected, onClick = { onPick(it.id) }, label = { Text(label(it)) })
        }
    }
}

@Composable
private fun FormNilai(state: NilaiUiState, onChange: (Int, String) -> Unit, onDelete: () -> Unit) {
    Column(
        Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small))
    ) {
        Text(state.mapel?.nama.orEmpty(), style = MaterialTheme.typography.titleLarge)
        listOf("Tugas", "UTS", "UAS").forEachIndexed { i, label ->
            val text = state.input[i]
            val salah = text.isNotEmpty() && nilaiValid(text) == null
            OutlinedTextField(
                value = text,
                onValueChange = { onChange(i, it) },
                label = { Text(label) },
                singleLine = true,
                enabled = !state.busy,
                isError = salah,
                supportingText = if (salah) {
                    { Text(stringResource(R.string.nilai_invalid)) }
                } else null,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = if (i < 2) ImeAction.Next else ImeAction.Done
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
        val total = state.total
        Text(
            if (total != null) stringResource(R.string.nilai_final, total.rapi())
            else stringResource(R.string.nilai_press_total),
            style = MaterialTheme.typography.titleMedium
        )
        state.formError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        if (state.tersimpan != null) {
            TextButton(onClick = onDelete, enabled = !state.busy) { Text(stringResource(R.string.nilai_delete)) }
        }
    }
}
