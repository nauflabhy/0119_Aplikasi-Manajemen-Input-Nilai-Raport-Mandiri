package com.example.raportmandiri.ui.persetujuan

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.raportmandiri.R
import com.example.raportmandiri.data.remote.PendaftarDto

@Composable
fun PersetujuanScreen(onBack: () -> Unit, viewModel: PersetujuanViewModel = viewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var ditolak by remember { mutableStateOf<PendaftarDto?>(null) }
    val pad = dimensionResource(R.dimen.spacing_medium)

    LaunchedEffect(Unit) { viewModel.load() }

    Scaffold { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(pad)) {
            TextButton(onClick = onBack) { Text(stringResource(R.string.action_back)) }
            Text(stringResource(R.string.persetujuan_title), style = MaterialTheme.typography.headlineSmall)
            if (state.isLoading) LinearProgressIndicator(Modifier.fillMaxWidth())
            state.error?.let {
                Text(stringResource(R.string.siswa_error, it), color = MaterialTheme.colorScheme.error)
                TextButton(onClick = viewModel::load) { Text(stringResource(R.string.action_retry)) }
            }
            if (!state.isLoading && state.error == null && state.pendaftar.isEmpty()) {
                Text(stringResource(R.string.persetujuan_empty))
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(pad)) {
                items(state.pendaftar, key = { it.id }) { p ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(pad)) {
                            Text(p.nama, style = MaterialTheme.typography.titleMedium)
                            Text(stringResource(R.string.persetujuan_info, p.nis, p.kelas))
                            Text(p.email)
                            Row(horizontalArrangement = Arrangement.spacedBy(pad)) {
                                Button(onClick = { viewModel.terima(p.id) }, enabled = !state.isLoading) {
                                    Text(stringResource(R.string.action_terima))
                                }
                                OutlinedButton(onClick = { ditolak = p }, enabled = !state.isLoading) {
                                    Text(stringResource(R.string.action_tolak))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    ditolak?.let { p ->
        AlertDialog(
            onDismissRequest = { ditolak = null },
            title = { Text(stringResource(R.string.persetujuan_tolak_title)) },
            text = { Text(stringResource(R.string.persetujuan_tolak_message, p.nama)) },
            confirmButton = {
                TextButton(onClick = { viewModel.tolak(p.id); ditolak = null }) {
                    Text(stringResource(R.string.action_tolak))
                }
            },
            dismissButton = {
                TextButton(onClick = { ditolak = null }) { Text(stringResource(R.string.action_back)) }
            }
        )
    }
}
