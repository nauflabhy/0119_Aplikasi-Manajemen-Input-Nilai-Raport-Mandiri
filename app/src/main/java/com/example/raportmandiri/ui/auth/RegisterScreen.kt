package com.example.raportmandiri.ui.auth

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.raportmandiri.R
import com.example.raportmandiri.data.repository.AccountType
import com.example.raportmandiri.ui.components.AppDropdownField
import com.example.raportmandiri.ui.components.AppTextField
import com.example.raportmandiri.ui.components.AuthHeader
import com.example.raportmandiri.ui.components.FormSheet
import com.example.raportmandiri.ui.components.PasswordTextField
import com.example.raportmandiri.ui.components.PrimaryButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    onRegistered: () -> Unit,
    onNavigateToLogin: () -> Unit,
    viewModel: RegisterViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current
    val successMessage = stringResource(R.string.register_success)
    val spacingSmall = dimensionResource(R.dimen.spacing_small)
    val spacingMedium = dimensionResource(R.dimen.spacing_medium)

    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) {
            Toast.makeText(context, successMessage, Toast.LENGTH_LONG).show()
            onRegistered()
        }
    }
    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let {
            snackbar.showSnackbar(it.asString(context))
            viewModel.onErrorShown()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.primary,
        snackbarHost = { SnackbarHost(snackbar) }
    ) { paddingValues ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .imePadding()
        ) {
            AuthHeader(
                title = stringResource(R.string.register_title),
                subtitle = stringResource(R.string.register_subtitle),
                onBackClick = onNavigateToLogin,
                enabled = !state.isLoading
            )
            FormSheet {
                Text(stringResource(R.string.register_as), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(spacingSmall))
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    AccountType.entries.forEachIndexed { index, type ->
                        SegmentedButton(
                            selected = state.accountType == type,
                            onClick = { viewModel.onAccountTypeChange(type) },
                            shape = SegmentedButtonDefaults.itemShape(index, AccountType.entries.size),
                            enabled = !state.isLoading
                        ) { Text(type.label) }
                    }
                }
                Spacer(Modifier.height(spacingMedium))
                AppTextField(
                    value = state.name,
                    onValueChange = viewModel::onNameChange,
                    label = stringResource(R.string.label_full_name),
                    error = state.nameError?.asString(),
                    enabled = !state.isLoading
                )
                Spacer(Modifier.height(spacingSmall))
                AppTextField(
                    value = state.identity,
                    onValueChange = viewModel::onIdentityChange,
                    label = state.accountType.idLabel,
                    error = state.identityError?.asString(),
                    keyboardType = KeyboardType.Number,
                    enabled = !state.isLoading
                )
                if (state.accountType == AccountType.SISWA) {
                    Spacer(Modifier.height(spacingSmall))
                    AppDropdownField(
                        value = state.selectedKelas?.nama.orEmpty(),
                        onValueChange = viewModel::onKelasSelected,
                        label = stringResource(R.string.label_kelas),
                        options = state.kelasOptions.map { it.nama },
                        error = state.kelasError?.asString(),
                        enabled = !state.isLoading && !state.isKelasLoading
                    )
                    if (state.kelasOptions.isEmpty() && !state.isKelasLoading) {
                        TextButton(onClick = viewModel::loadKelas) {
                            Text(stringResource(R.string.action_reload_kelas))
                        }
                    }
                }
                if (state.accountType == AccountType.GURU) {
                    Spacer(Modifier.height(spacingSmall))
                    PasswordTextField(
                        value = state.kode,
                        onValueChange = viewModel::onKodeChange,
                        label = stringResource(R.string.label_kode_sekolah),
                        error = state.kodeError?.asString(),
                        enabled = !state.isLoading
                    )
                }
                Spacer(Modifier.height(spacingSmall))
                AppTextField(
                    value = state.email,
                    onValueChange = viewModel::onEmailChange,
                    label = stringResource(R.string.label_email),
                    error = state.emailError?.asString(),
                    keyboardType = KeyboardType.Email,
                    enabled = !state.isLoading
                )
                Spacer(Modifier.height(spacingSmall))
                PasswordTextField(
                    value = state.password,
                    onValueChange = viewModel::onPasswordChange,
                    label = stringResource(R.string.label_password),
                    error = state.passwordError?.asString(),
                    hint = stringResource(R.string.register_password_hint),
                    enabled = !state.isLoading
                )
                Spacer(Modifier.height(spacingSmall))
                PasswordTextField(
                    value = state.confirmPassword,
                    onValueChange = viewModel::onConfirmChange,
                    label = stringResource(R.string.label_confirm_password),
                    error = state.confirmError?.asString(),
                    imeAction = ImeAction.Done,
                    onDone = viewModel::register,
                    enabled = !state.isLoading
                )
                Spacer(Modifier.height(spacingMedium))
                PrimaryButton(
                    text = stringResource(R.string.action_register),
                    onClick = viewModel::register,
                    isLoading = state.isLoading
                )
                Spacer(Modifier.height(spacingSmall))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        stringResource(R.string.register_have_account),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(onClick = onNavigateToLogin, enabled = !state.isLoading) {
                        Text(stringResource(R.string.action_login))
                    }
                }
            }
        }
    }
}