package com.example.raportmandiri.ui.raport

import android.content.ClipData
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.raportmandiri.R
import com.example.raportmandiri.ui.nilai.rapi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun RaportScreen(onBack: () -> Unit, viewModel: RaportViewModel = viewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val pad = dimensionResource(R.dimen.spacing_medium)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var tersimpan by rememberSaveable { mutableStateOf<String?>(null) }
    val gagal = stringResource(R.string.raport_save_failed)
    val tanpaAplikasi = stringResource(R.string.raport_no_viewer)

    val simpan = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        val data = viewModel.state.value.cetak
        if (uri == null) return@rememberLauncherForActivityResult // dibatalkan pengguna
        if (data == null) {
            viewModel.gagalSimpan(gagal)
            return@rememberLauncherForActivityResult
        }
        scope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)!!.use { tulisRaportPdf(data, it) }
                }
            }.onSuccess { tersimpan = uri.toString() }
                .onFailure { viewModel.gagalSimpan(gagal) }
        }
    }

    LaunchedEffect(state.pilihLokasi) {
        val data = state.cetak
        if (state.pilihLokasi && data != null) {
            viewModel.lokasiDiminta()
            simpan.launch("Raport_${data.siswa.nis}_${data.semester.jenis}_${data.semester.tahunAjaran.replace('/', '-')}.pdf")
        }
    }

    fun kirim(action: String) {
        val uri = Uri.parse(tersimpan ?: return)
        val intent = Intent(action).apply {
            if (action == Intent.ACTION_SEND) {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                clipData = ClipData.newRawUri("", uri)
            } else {
                setDataAndType(uri, "application/pdf")
            }
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        runCatching { context.startActivity(Intent.createChooser(intent, null)) }
            .onFailure { viewModel.gagalSimpan(tanpaAplikasi) }
    }

    if (tersimpan != null) {
        AlertDialog(
            onDismissRequest = { tersimpan = null },
            title = { Text(stringResource(R.string.raport_saved)) },
            confirmButton = {
                TextButton(onClick = { kirim(Intent.ACTION_VIEW); tersimpan = null }) {
                    Text(stringResource(R.string.raport_open))
                }
            },
            dismissButton = {
                TextButton(onClick = { kirim(Intent.ACTION_SEND); tersimpan = null }) {
                    Text(stringResource(R.string.raport_share))
                }
            }
        )
    }

    Scaffold(
        bottomBar = {
            state.data?.let { data ->
                Column(Modifier.navigationBarsPadding().padding(pad)) {
                    state.cetakError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    Button(
                        onClick = viewModel::siapkanCetak,
                        enabled = !state.menyiapkan && data.mataPelajaran.any { it.nilaiAkhir != null },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(stringResource(R.string.raport_print)) }
                }
            }
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(pad),
            verticalArrangement = Arrangement.spacedBy(pad)
        ) {
            TextButton(onClick = onBack) { Text(stringResource(R.string.action_back)) }
            Text(stringResource(R.string.raport_title), style = MaterialTheme.typography.headlineMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(pad)) {
                items(state.semester, key = { it.id }) { s ->
                    FilterChip(
                        selected = s.id == state.semesterId,
                        onClick = { viewModel.pilihSemester(s.id) },
                        label = { Text("${s.jenis} ${s.tahunAjaran}") }
                    )
                }
            }
            val data = state.data
            when {
                state.isLoading -> LinearProgressIndicator(Modifier.fillMaxWidth())
                state.error != null -> {
                    Text(state.error.orEmpty(), color = MaterialTheme.colorScheme.error)
                    Button(onClick = viewModel::load) { Text(stringResource(R.string.action_retry)) }
                }
                data == null -> Text(stringResource(R.string.raport_no_semester))
                else -> {
                    Column {
                        Text(data.siswa.nama, style = MaterialTheme.typography.titleMedium)
                        Text(stringResource(R.string.siswa_nis, data.siswa.nis))
                        Text(data.kelas.nama)
                    }
                    if (data.mataPelajaran.isEmpty()) Text(stringResource(R.string.raport_no_subject))
                    LazyColumn {
                        items(data.mataPelajaran, key = { it.mataPelajaranId }) { m ->
                            Row(
                                Modifier.fillMaxWidth().padding(vertical = pad),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(m.nama, Modifier.weight(1f))
                                Text(
                                    m.nilaiAkhir?.rapi() ?: stringResource(R.string.nilai_empty),
                                    style = if (m.nilaiAkhir != null) MaterialTheme.typography.titleLarge
                                    else MaterialTheme.typography.bodyMedium
                                )
                            }
                            HorizontalDivider()
                        }
                    }
                }
            }
        }
    }
}
