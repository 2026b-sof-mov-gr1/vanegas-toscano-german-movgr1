package com.example.holamundokmp.secrets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.holamundokmp.BackHeader
import com.example.holamundokmp.GreenDark
import com.example.holamundokmp.GreenLightBg
import com.example.holamundokmp.GreenPrimary
import com.example.holamundokmp.RedDanger
import com.example.holamundokmp.RedSoftBg
import com.example.holamundokmp.TextSecondary

/** Módulo 3: guarda o recupera un dato en el compartimento elegido, siempre conociendo la llave. */
@Composable
fun SecretsScreen(
    stores: Map<SecretStorage, SecretStore>,
    onBack: () -> Unit,
    viewModel: SecretsViewModel = viewModel { SecretsViewModel(stores) }
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current
    // Sin autocorrección: el teclado no debe alterar ni aprender llaves o valores.
    val keyboardOptions = KeyboardOptions(
        capitalization = KeyboardCapitalization.None,
        autoCorrectEnabled = false
    )

    Column(Modifier.fillMaxSize().background(Color.White)) {
        BackHeader("Gestión de Secretos y Configuración", onBack)

        Column(
            Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = state.key,
                onValueChange = viewModel::onKeyChange,
                label = { Text("Llave (Key)") },
                enabled = !state.isBusy,
                singleLine = true,
                keyboardOptions = keyboardOptions,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.value,
                onValueChange = viewModel::onValueChange,
                label = { Text("Valor (Value)") },
                supportingText = { Text("Solo es necesario para guardar.") },
                enabled = !state.isBusy,
                keyboardOptions = keyboardOptions,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Text("Mecanismo de almacenamiento", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Column(Modifier.selectableGroup()) {
                SecretStorage.entries.forEach { storage ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = storage == state.storage,
                                enabled = !state.isBusy,
                                role = Role.RadioButton,
                                onClick = { viewModel.onStorageChange(storage) }
                            )
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        RadioButton(
                            selected = storage == state.storage,
                            onClick = null,
                            colors = RadioButtonDefaults.colors(selectedColor = GreenPrimary)
                        )
                        Column {
                            Text(storage.label, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            Text(storage.description, fontSize = 13.sp, color = TextSecondary)
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = {
                        focusManager.clearFocus()
                        viewModel.save()
                    },
                    enabled = !state.isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(50.dp)
                ) { Text("Guardar", fontWeight = FontWeight.SemiBold) }
                OutlinedButton(
                    onClick = {
                        focusManager.clearFocus()
                        viewModel.read()
                    },
                    enabled = !state.isBusy,
                    border = BorderStroke(1.dp, GreenPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(50.dp)
                ) { Text("Recuperar", color = GreenPrimary, fontWeight = FontWeight.SemiBold) }
            }

            when (val result = state.result) {
                null -> Unit
                is SecretResult.Saved -> ResultCard("Guardado en ${result.storage.label}.", isError = false)
                is SecretResult.Found -> ResultCard("Valor en ${result.storage.label}:", result.value, isError = false)
                is SecretResult.NotFound -> ResultCard("Secreto no encontrado en ${result.storage.label}.", isError = true)
                is SecretResult.Error -> ResultCard(result.message, isError = true)
            }
        }
    }
}

@Composable
private fun ResultCard(message: String, value: String? = null, isError: Boolean) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(if (isError) RedSoftBg else GreenLightBg, RoundedCornerShape(10.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(message, color = if (isError) RedDanger else GreenDark, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        if (value != null) Text(value, fontSize = 17.sp, fontWeight = FontWeight.Bold)
    }
}
