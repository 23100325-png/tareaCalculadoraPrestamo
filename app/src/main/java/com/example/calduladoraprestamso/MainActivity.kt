package com.example.calduladoraprestamso

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calduladoraprestamso.ui.theme.CalduladoraPrestamsoTheme
import kotlin.math.pow

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CalduladoraPrestamsoTheme {
                LoanCalculatorApp()
            }
        }
    }
}

data class LoanResult(
    val monthlyPayment: Double,
    val loanAmount: Double,
    val totalInterest: Double
)

@Composable
fun LoanCalculatorApp() {
    var result by remember { mutableStateOf<LoanResult?>(null) }

    if (result == null) {
        InputScreen(onCalculate = { res -> result = res })
    } else {
        ResultScreen(result = result!!, onBack = { result = null })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InputScreen(onCalculate: (LoanResult) -> Unit) {
    var amount by remember { mutableStateOf("") }
    var term by remember { mutableStateOf("") }
    var rate by remember { mutableStateOf("") }
    var isYears by remember { mutableStateOf(true) }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Calculadora de Préstamos") })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OutlinedTextField(
                value = amount,
                onValueChange = { if (it.isEmpty() || it.toDoubleOrNull() != null) amount = it },
                label = { Text("Monto del préstamo") },
                prefix = { Text("$ ") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = term,
                    onValueChange = { if (it.isEmpty() || it.toDoubleOrNull() != null) term = it },
                    label = { Text(if (isYears) "Plazo (años)" else "Plazo (meses)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(if (isYears) "Años" else "Meses", style = MaterialTheme.typography.labelSmall)
                    Switch(checked = isYears, onCheckedChange = { isYears = it })
                }
            }

            OutlinedTextField(
                value = rate,
                onValueChange = { if (it.isEmpty() || it.toDoubleOrNull() != null) rate = it },
                label = { Text("Tasa de interés anual") },
                suffix = { Text("%") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Button(
                onClick = {
                    val monto = amount.toDoubleOrNull() ?: 0.0
                    val plazo = term.toDoubleOrNull() ?: 0.0
                    val tasaAnual = rate.toDoubleOrNull() ?: 0.0

                    if (monto > 0 && plazo > 0) {
                        val meses = if (isYears) plazo * 12 else plazo
                        val tasaMensual = tasaAnual / 12 / 100

                        val cuota = if (tasaMensual == 0.0) {
                            monto / meses
                        } else {
                            monto * (tasaMensual * (1 + tasaMensual).pow(meses)) /
                                    ((1 + tasaMensual).pow(meses) - 1)
                        }

                        val totalPagado = cuota * meses
                        val interesTotal = totalPagado - monto

                        onCalculate(LoanResult(cuota, monto, interesTotal))
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = amount.isNotEmpty() && term.isNotEmpty() && rate.isNotEmpty()
            ) {
                Text("Calcular")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(result: LoanResult, onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Resultados") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(24.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ResultItem(label = "Cuota mensual", value = String.format("%.2f", result.monthlyPayment))
            ResultItem(label = "Monto del préstamo", value = String.format("%.2f", result.loanAmount))
            ResultItem(label = "Intereses totales", value = String.format("%.2f", result.totalInterest))

            Button(onClick = onBack, modifier = Modifier.padding(top = 32.dp)) {
                Text("Realizar otro cálculo")
            }
        }
    }
}

@Composable
fun ResultItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.secondary)
        Text(text = "$ $value", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
    }
}

@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    CalduladoraPrestamsoTheme {
        LoanCalculatorApp()
    }
}
