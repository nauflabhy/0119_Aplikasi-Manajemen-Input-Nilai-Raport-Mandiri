package com.example.raportmandiri.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import com.example.raportmandiri.R

@Composable
fun DashboardScreen(name: String, role: String, onKelolaSiswa: () -> Unit, onInputNilai: () -> Unit, onLihatNilai: () -> Unit, onDataMaster: () -> Unit, onPersetujuan: () -> Unit, onLogout: () -> Unit) {
    val isGuru = role == "guru"
    val menus = stringArrayResource(if (isGuru) R.array.menu_guru else R.array.menu_siswa)
    val pad = dimensionResource(R.dimen.spacing_medium)

    Scaffold { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(dimensionResource(R.dimen.spacing_large)),
            verticalArrangement = Arrangement.spacedBy(pad)
        ) {
            Text(stringResource(R.string.dashboard_greeting, name), style = MaterialTheme.typography.headlineMedium)
            Text(stringResource(if (isGuru) R.string.role_guru else R.string.role_siswa))
            menus.forEachIndexed { index, menu ->
                if (isGuru && index <= 3) {
                    val buka = listOf(onKelolaSiswa, onInputNilai, onDataMaster, onPersetujuan)[index]
                    Card(onClick = buka, modifier = Modifier.fillMaxWidth()) {
                        Text(menu, Modifier.padding(pad))
                    }
                } else if (!isGuru) {
                    // Lihat nilai dan cetak ada di layar yang sama
                    Card(onClick = onLihatNilai, modifier = Modifier.fillMaxWidth()) { Text(menu, Modifier.padding(pad)) }
                } else {
                    Card(Modifier.fillMaxWidth()) { Text(menu, Modifier.padding(pad)) }
                }
            }
            Button(onClick = onLogout) { Text(stringResource(R.string.action_logout)) }
        }
    }
}
