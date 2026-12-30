package com.example.raportmandiri.ui.siswa

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.example.raportmandiri.data.remote.SiswaDto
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

    var showForm by remember { mutableStateOf(false) }
    var edit by remember { mutableStateOf<SiswaDto?>(null) }
    var hapus by remember { mutableStateOf<SiswaDto?>(null) }
    fun tutup() { showForm = false; edit = null; hapus = null; viewModel.resetForm() }
    var lastDone by remember { mutableIntStateOf(state.done) }
    LaunchedEffect(state.done) { if (state.done != lastDone) { lastDone = state.done; tutup() } }

    if (showForm) SiswaForm(edit, state, viewModel, ::tutup)
    hapus?.let { s ->
        AlertDialog(
            onDismissRequest = ::tutup,
            title = { Text(stringResource(R.string.siswa_delete_title)) },
            text = { Text(state.formError ?: stringResource(R.string.siswa_delete_message, s.nama)) },
            confirmButton = {
                TextButton(onClick = { viewModel.hapus(s.id) }, enabled = !state.saving) {
                    Text(stringResource(R.string.action_delete))
                }
            },
            dismissButton = { TextButton(onClick = ::tutup) { Text(stringResource(R.string.action_cancel)) } }
        )
    }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = { showForm = true }) {
                Text(stringResource(R.string.siswa_add))
            }
        }
    ) { padding ->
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
                                Row {
                                    TextButton(onClick = { edit = s; showForm = true }) {
                                        Text(stringResource(R.string.action_edit))
                                    }
                                    TextButton(onClick = { hapus = s }) {
                                        Text(stringResource(R.string.action_delete))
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
private fun SiswaForm(edit: SiswaDto?, state: SiswaUiState, viewModel: SiswaViewModel, onClose: () -> Unit) {
    var nis by remember { mutableStateOf(edit?.nis.orEmpty()) }
    var nama by remember { mutableStateOf(edit?.nama.orEmpty()) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var kelasId by remember { mutableStateOf(state.selectedId) }

    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(stringResource(if (edit == null) R.string.siswa_add else R.string.siswa_edit)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(nis, { nis = it.filter(Char::isDigit) }, label = { Text("NIS") }, singleLine = true)
                OutlinedTextField(nama, { nama = it }, label = { Text(stringResource(R.string.siswa_name)) }, singleLine = true)
                if (edit == null) {
                    OutlinedTextField(email, { email = it }, label = { Text("Email") }, singleLine = true)
                    OutlinedTextField(
                        password, { password = it },
                        label = { Text(stringResource(R.string.siswa_password)) },
                        singleLine = true
                    )
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small))) {
                    items(state.kelas, key = { it.id }) { k ->
                        FilterChip(selected = k.id == kelasId, onClick = { kelasId = k.id }, label = { Text(k.nama) })
                    }
                }
                state.formError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !state.saving && kelasId != null,
                onClick = {
                    val kelas = kelasId ?: return@TextButton
                    if (edit == null) viewModel.tambah(nis, nama.trim(), kelas, email.trim(), password)
                    else viewModel.ubah(edit.id, nis, nama.trim(), kelas)
                }
            ) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = { TextButton(onClick = onClose) { Text(stringResource(R.string.action_cancel)) } }
    )
}
