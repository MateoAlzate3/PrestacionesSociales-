package com.example.prestacionessociales.ui.prestaciones

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.prestacionessociales.viewmodel.PrestacionesViewModel
import java.text.NumberFormat
import java.util.*

@Composable
fun PrestacionesScreen(viewModel: PrestacionesViewModel = viewModel()) {
    val salario by remember { derivedStateOf { viewModel.salario } }
    val dias by remember { derivedStateOf { viewModel.diasTrabajados } }
    val tieneAuxilio by remember { derivedStateOf { viewModel.tieneAuxilioTransporte } }
    val resultado by remember { derivedStateOf { viewModel.resultado } }
    val mostrarError by viewModel.mostrarError
    val mensajeError by viewModel.mensajeError

    val scrollState = rememberScrollState()
    val nf = remember { NumberFormat.getCurrencyInstance(Locale("es", "CO")) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "CALCULADORA DE PRESTACIONES SOCIALES",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        OutlinedTextField(
            value = salario,
            onValueChange = { viewModel.onSalarioChanged(it) },
            label = { Text("Salario Mensual ($)") },
            placeholder = { Text("Ingrese salario (ej. 1300000)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = dias,
            onValueChange = { viewModel.onDiasChanged(it) },
            label = { Text("Días Trabajados (máx ${PrestacionesViewModel.DIAS_ANIO})") },
            placeholder = { Text("Ingrese días (ej. 360)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Text("Recibe Auxilio de Transporte")
            Spacer(modifier = Modifier.width(8.dp))
            Switch(
                checked = tieneAuxilio,
                onCheckedChange = { viewModel.onTieneAuxilioChanged(it) }
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = { viewModel.calcularPrestaciones() },
                modifier = Modifier.weight(1f)
            ) {
                Text("CALCULAR")
            }
            OutlinedButton(
                onClick = { viewModel.limpiarCampos() },
                modifier = Modifier.weight(1f)
            ) {
                Text("LIMPIAR")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Divider()
        Spacer(modifier = Modifier.height(12.dp))

        Text("RESULTADOS", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(10.dp))

        ResultRow("Prima de Servicios:", resultado.prima, nf)
        ResultRow("Cesantías:", resultado.cesantias, nf)
        ResultRow("Intereses s/Cesantías:", resultado.interesesCesantias, nf)
        ResultRow("Vacaciones:", resultado.vacaciones, nf)

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("TOTAL PRESTACIONES", style = MaterialTheme.typography.titleMedium)
                }
                Text(nf.format(resultado.total), style = MaterialTheme.typography.titleMedium)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    if (mostrarError) {
        AlertDialog(
            onDismissRequest = { },
            confirmButton = {
                TextButton(onClick = { viewModel.ocultarError() }) {
                    Text("OK")
                }
            },
            title = { Text("Error") },
            text = { Text(mensajeError) }
        )
    }
}

@Composable
private fun ResultRow(label: String, value: Double, nf: NumberFormat) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label)
        Text(nf.format(value))
    }
}
