package com.example.raportmandiri.ui.master

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.raportmandiri.R
import com.example.raportmandiri.data.remote.MasterDto
import com.example.raportmandiri.data.remote.MasterRequest

private val MasterTab.title
    get() = when (this) {
        MasterTab.SEMESTER -> R.string.tab_semester
        MasterTab.KELAS -> R.string.tab_kelas
        MasterTab.MAPEL -> R.string.tab_mapel
    }

private fun MasterDto.judul() = nama ?: "$jenis $tahunAjaran"

@Composable
fun MasterScreen(onBack: () -> Unit, viewModel: MasterViewModel = viewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val pad = dimensionResource(R.dimen.spacing_medium)
    var showForm by remember { mutableStateOf(false) }
    var edit by remember { mutableStateOf<MasterDto?>(null) }
    var hapus by remember { mutableStateOf<MasterDto?>(null) }
    fun tutup() { showForm = false; edit = null; hapus = null; viewModel.tutup() }
    var lastDone by remember { mutableIntStateOf(state.done) }
    LaunchedEffect(state.done) { if (state.done != lastDone) { lastDone = state.done; tutup() } }

    if (showForm) MasterForm(state, edit, viewModel::simpan, ::tutup)
    state.atur?.let { AturMapelDialog(it, state, viewModel, ::tutup) }
    hapus?.let { item ->
        AlertDialog(
            onDismissRequest = ::tutup,
            title = { Text(stringResource(R.string.master_delete_title)) },
            text = { Text(state.formError ?: stringResource(R.string.master_delete_message, item.judul())) },
            confirmButton = {
                TextButton(enabled = !state.saving, onClick = { viewModel.hapus(item.id) }) {
                    Text(stringResource(R.string.action_delete))
                }
            },
            dismissButton = { TextButton(onClick = ::tutup) { Text(stringResource(R.string.action_cancel)) } }
        )
    }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = { showForm = true }) {
                Text(stringResource(R.string.action_add))
            }
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(pad),
            verticalArrangement = Arrangement.spacedBy(pad)
        ) {
            TextButton(onClick = onBack) { Text(stringResource(R.string.action_back)) }
            Text(stringResource(R.string.master_title), style = MaterialTheme.typography.headlineMedium)
            TabRow(selectedTabIndex = state.tab.ordinal) {
                MasterTab.entries.forEach { tab ->
                    Tab(
                        selected = tab == state.tab,
                        onClick = { viewModel.selectTab(tab) },
                        text = { Text(stringResource(tab.title)) }
                    )
                }
            }
            OutlinedTextField(
                value = state.search,
                onValueChange = viewModel::onSearch,
                label = { Text(stringResource(R.string.master_search)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            when {
                state.isLoading -> LinearProgressIndicator(Modifier.fillMaxWidth())
                state.error != null -> {
                    Text(state.error.orEmpty(), color = MaterialTheme.colorScheme.error)
                    Button(onClick = { viewModel.load() }) { Text(stringResource(R.string.action_retry)) }
                }
                state.items.isEmpty() -> Text(stringResource(R.string.master_empty))
                // Ruang bawah agar kartu terakhir tidak tertutup tombol Tambah
                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(pad),
                    contentPadding = PaddingValues(bottom = pad * 6)
                ) {
                    items(state.items, key = { it.id }) { item ->
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(pad)) {
                                Text(item.judul(), style = MaterialTheme.typography.titleMedium)
                                if (state.tab == MasterTab.KELAS) {
                                    Text(stringResource(R.string.kelas_info, item.tahunAjaran.orEmpty(), item.jumlahSiswa ?: 0))
                                }
                                if (item.aktif == true) Text(stringResource(R.string.semester_active))
                                Row {
                                    TextButton(onClick = { edit = item; showForm = true }) {
                                        Text(stringResource(R.string.action_edit))
                                    }
                                    TextButton(onClick = { hapus = item }) {
                                        Text(stringResource(R.string.action_delete))
                                    }
                                    if (state.tab == MasterTab.KELAS) {
                                        TextButton(onClick = { viewModel.bukaAtur(item) }) {
                                            Text(stringResource(R.string.kelas_subjects))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MasterForm(
    state: MasterUiState,
    edit: MasterDto?,
    onSave: (Int?, MasterRequest) -> Unit,
    onClose: () -> Unit
) {
    val tab = state.tab
    var nama by remember { mutableStateOf(edit?.nama.orEmpty()) }
    var tahun by remember { mutableStateOf(edit?.tahunAjaran.orEmpty()) }
    var jenis by remember { mutableStateOf(edit?.jenis ?: "Ganjil") }
    var aktif by remember { mutableStateOf(edit?.aktif ?: true) }

    AlertDialog(
        onDismissRequest = onClose,
        title = {
            val action = if (edit == null) R.string.action_add else R.string.action_edit
            Text("${stringResource(action)} ${stringResource(tab.title)}")
        },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                if (tab != MasterTab.SEMESTER) {
                    OutlinedTextField(nama, { nama = it }, label = { Text(stringResource(R.string.master_name)) }, singleLine = true)
                }
                if (tab != MasterTab.MAPEL) {
                    OutlinedTextField(tahun, { tahun = it }, label = { Text(stringResource(R.string.master_year)) }, singleLine = true)
                }
                if (tab == MasterTab.SEMESTER) {
                    Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small))) {
                        listOf("Ganjil", "Genap").forEach {
                            FilterChip(selected = jenis == it, onClick = { jenis = it }, label = { Text(it) })
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(aktif, { aktif = it })
                        Text(stringResource(R.string.semester_active))
                    }
                }
                state.formError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(enabled = !state.saving, onClick = {
                val body = when (tab) {
                    MasterTab.SEMESTER -> MasterRequest(jenis = jenis, tahunAjaran = tahun.trim(), aktif = aktif)
                    MasterTab.KELAS -> MasterRequest(nama = nama.trim(), tahunAjaran = tahun.trim())
                    MasterTab.MAPEL -> MasterRequest(nama = nama.trim())
                }
                onSave(edit?.id, body)
            }) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = { TextButton(onClick = onClose) { Text(stringResource(R.string.action_cancel)) } }
    )
}

@Composable
private fun AturMapelDialog(atur: AturMapel, state: MasterUiState, viewModel: MasterViewModel, onClose: () -> Unit) {
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("${stringResource(R.string.kelas_subjects)} ${atur.kelas.judul()}") },
        text = {
            Column {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small))) {
                    items(atur.semester, key = { it.id }) { s ->
                        FilterChip(
                            selected = s.id == atur.semesterId,
                            onClick = { viewModel.muatAtur(s.id) },
                            label = { Text(s.judul()) }
                        )
                    }
                }
                state.formError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                when {
                    !atur.siap -> if (state.formError == null) LinearProgressIndicator(Modifier.fillMaxWidth())
                    atur.semester.isEmpty() -> Text(stringResource(R.string.kelas_no_semester))
                    else -> LazyColumn(Modifier.weight(1f, fill = false)) {
                        items(atur.mapel, key = { it.id }) { m ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(m.id in atur.dipilih, { viewModel.toggle(m.id) })
                                Text(m.judul())
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = atur.siap && atur.semesterId != null && !state.saving,
                onClick = viewModel::simpanAtur
            ) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = { TextButton(onClick = onClose) { Text(stringResource(R.string.action_cancel)) } }
    )
}
