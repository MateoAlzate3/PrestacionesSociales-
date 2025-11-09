package com.example.prestacionessociales.viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import com.example.prestacionessociales.model.PrestacionesResult

class PrestacionesViewModel : ViewModel() {

    companion object {
        const val SALARIO_MINIMO = 1_300_000.0
        const val AUXILIO_TRANSPORTE = 162_000.0
        const val DIAS_ANIO = 360
    }

    var salario by mutableStateOf("")
        private set

    var diasTrabajados by mutableStateOf("")
        private set

    var tieneAuxilioTransporte by mutableStateOf(false)
        private set

    var resultado by mutableStateOf(PrestacionesResult())
        private set

    private val _mostrarError = mutableStateOf(false)
    val mostrarError: State<Boolean> = _mostrarError

    private val _mensajeError = mutableStateOf("")
    val mensajeError: State<String> = _mensajeError

    fun onSalarioChanged(value: String) {
        salario = value.filter { it.isDigit() || it == '.' }
    }

    fun onDiasChanged(value: String) {
        diasTrabajados = value.filter { it.isDigit() }
    }

    fun onTieneAuxilioChanged(value: Boolean) {
        tieneAuxilioTransporte = value
    }
    fun calcularPrestaciones() {
        _mostrarError.value = false
        _mensajeError.value = ""

        val salarioClean = salario.replace("[,\\s]".toRegex(), "")
        val diasClean = diasTrabajados.replace("[,\\s]".toRegex(), "")

        val salarioNum = salarioClean.toDoubleOrNull()
        val diasNum = diasClean.toIntOrNull()

        if (salarioNum == null || salarioNum <= 0.0) {
            _mensajeError.value = "Ingrese un salario válido (mayor que 0)."
            _mostrarError.value = true
            return
        }
        if (diasNum == null || diasNum < 1 || diasNum > DIAS_ANIO) {
            _mensajeError.value = "Ingrese días trabajados entre 1 y $DIAS_ANIO."
            _mostrarError.value = true
            return
        }

        // Regla del auxilio: solo aplica si salario <= 2 * SMLMV y además el usuario indicó que lo recibe
        val auxilioAplicaPorSalario = salarioNum <= 2 * SALARIO_MINIMO
        val auxilioUsado = auxilioAplicaPorSalario && tieneAuxilioTransporte

        // Fórmulas (según 3.3)
        // Prima de Servicios: (Salario × Días trabajados) / 360   -> sin auxilio
        val prima = (salarioNum * diasNum) / DIAS_ANIO.toDouble()

        // Cesantías:
        val cesantias = if (auxilioUsado) {
            ((salarioNum + AUXILIO_TRANSPORTE) * diasNum) / DIAS_ANIO.toDouble()
        } else {
            (salarioNum * diasNum) / DIAS_ANIO.toDouble()
        }

        // Intereses sobre cesantías: (Cesantías × Días trabajados × 0.12) / 360
        val interesesCesantias = (cesantias * diasNum * 0.12) / DIAS_ANIO.toDouble()

        // Vacaciones: (Salario × Días trabajados) / 720   -> NO incluye auxilio
        val vacaciones = (salarioNum * diasNum) / 720.0

        val total = prima + cesantias + interesesCesantias + vacaciones

        resultado = PrestacionesResult(
            prima = prima,
            cesantias = cesantias,
            interesesCesantias = interesesCesantias,
            vacaciones = vacaciones,
            total = total
        )
    }

    fun limpiarCampos() {
        salario = ""
        diasTrabajados = ""
        tieneAuxilioTransporte = false
        resultado = PrestacionesResult()
        _mostrarError.value = false
        _mensajeError.value = ""
    }

    fun ocultarError() {
        _mostrarError.value = false
    }
}
