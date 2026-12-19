package com.example.pz9_kornilova_25_106

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pz9_kornilova_25_106.ui.theme.Pz9Theme

private const val MAX_DIGITS = 12

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            Pz9Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    CalculatorScreen()
                }
            }
        }
    }
}

@Composable
fun CalculatorScreen() {

    var display by remember { mutableStateOf("0") }
    var firstNumber by remember { mutableStateOf(0.0) }
    var operation by remember { mutableStateOf("") }
    var isNewNumber by remember { mutableStateOf(true) }
    var isError by remember { mutableStateOf(false) }

    fun clear() {
        display = "0"
        firstNumber = 0.0
        operation = ""
        isNewNumber = true
        isError = false
    }

    fun formatNumber(value: Double): String {
        return if (value % 1.0 == 0.0 && value < 1e15 && value > -1e15) {
            value.toLong().toString()
        } else {
            value.toString()
        }
    }

    fun showError() {
        display = "Ошибка"
        firstNumber = 0.0
        operation = ""
        isNewNumber = true
        isError = true
    }

    fun inputNumber(number: String) {
        if (isError) clear()

        if (isNewNumber) {
            display = if (number == ".") "0." else number
            isNewNumber = false
        } else {
            if (number == "." && display.contains(".")) return

            if (display.replace(".", "").length >= MAX_DIGITS) return

            display = if (display == "0" && number != ".") number else display + number
        }
    }

    fun calculate() {
        val secondNumber = display.toDoubleOrNull() ?: 0.0

        val result = when (operation) {
            "+" -> firstNumber + secondNumber
            "-" -> firstNumber - secondNumber
            "*" -> firstNumber * secondNumber
            "/" -> {
                if (secondNumber == 0.0) {
                    showError()
                    return
                }
                firstNumber / secondNumber
            }
            else -> secondNumber
        }

        if (result.isNaN() || result.isInfinite()) {
            showError()
            return
        }

        display = formatNumber(result)
        operation = ""
        isNewNumber = true
    }

    fun selectOperation(op: String) {
        if (isError) clear()

        if (operation.isNotEmpty() && !isNewNumber) {
            calculate()
            if (isError) return
        }

        firstNumber = display.toDoubleOrNull() ?: 0.0
        operation = op
        isNewNumber = true
    }

    fun percent() {
        if (isError) clear()

        val current = display.toDoubleOrNull() ?: 0.0
        val result = if (operation.isEmpty()) {
            current / 100.0
        } else {
            firstNumber * current / 100.0
        }

        display = formatNumber(result)
        isNewNumber = true
    }

    val rows = listOf(
        listOf("C", "%"),
        listOf("7", "8", "9", "/"),
        listOf("4", "5", "6", "*"),
        listOf("1", "2", "3", "-"),
        listOf("0", ".", "=", "+")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            text = stringResource(R.string.screen_title),
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = display,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp),
            fontSize = 40.sp,
            textAlign = TextAlign.End,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            color = if (isError) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.onBackground
            }
        )

        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { symbol ->
                    val isAction = symbol == "+" || symbol == "-" ||
                            symbol == "*" || symbol == "/" || symbol == "="

                    CalculatorButton(
                        text = symbol,
                        modifier = Modifier.weight(1f),
                        containerColor = if (isAction) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                        contentColor = if (isAction) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        onClick = {
                            when (symbol) {
                                "C" -> clear()

                                "%" -> percent()

                                "+", "-", "*", "/" ->
                                    selectOperation(symbol)

                                "=" -> calculate()

                                "." ->
                                    inputNumber(".")

                                else ->
                                    inputNumber(symbol)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun CalculatorButton(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    contentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(65.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        )
    ) {
        Text(
            text = text,
            fontSize = 24.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Preview(name = "Тёмная тема", showBackground = true)
@Composable
private fun CalculatorScreenDarkPreview() {
    Pz9Theme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            CalculatorScreen()
        }
    }
}

@Preview(name = "Светлая тема", showBackground = true)
@Composable
private fun CalculatorScreenLightPreview() {
    Pz9Theme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            CalculatorScreen()
        }
    }
}
