package com.example.mycalculatorapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mycalculatorapp.ui.theme.MyCalculatorAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyCalculatorAppTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    CalculatorScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun CalculatorScreen(modifier: Modifier = Modifier) {
    var displayText by remember { mutableStateOf("0") }
    var operand1 by remember { mutableStateOf<Double?>(null) }
    var operator by remember { mutableStateOf<String?>(null) }
    var isNextDigitNew by remember { mutableStateOf(false) }

    fun formatResult(result: Double): String {
        return if (result.isNaN()) "Error"
        else if (result % 1.0 == 0.0) result.toLong().toString()
        else result.toString()
    }

    fun calculate() {
        val operand2 = displayText.toDoubleOrNull()
        if (operand1 != null && operand2 != null && operator != null) {
            val result = when (operator) {
                "+" -> operand1!! + operand2
                "-" -> operand1!! - operand2
                "*" -> operand1!! * operand2
                "/" -> if (operand2 != 0.0) operand1!! / operand2 else Double.NaN
                else -> 0.0
            }
            displayText = formatResult(result)
            operand1 = null
            operator = null
        }
    }

    fun onDigitClick(digit: String) {
        if (displayText == "0" || isNextDigitNew) {
            displayText = digit
            isNextDigitNew = false
        } else {
            displayText += digit
        }
    }

    fun onOperatorClick(op: String) {
        if (operand1 != null && operator != null && !isNextDigitNew) {
            calculate()
        }
        operand1 = displayText.toDoubleOrNull()
        operator = op
        isNextDigitNew = true
    }

    fun onEqualClick() {
        calculate()
        isNextDigitNew = true
    }

    fun onClearClick() {
        displayText = "0"
        operand1 = null
        operator = null
        isNextDigitNew = false
    }

    fun onDecimalClick() {
        if (isNextDigitNew) {
            displayText = "0."
            isNextDigitNew = false
        } else if (!displayText.contains(".")) {
            displayText += "."
        }
    }

    fun onDeleteClick() {
        if (displayText.length > 1) {
            displayText = displayText.dropLast(1)
        } else {
            displayText = "0"
        }
    }

    fun onPercentageClick() {
        val value = displayText.toDoubleOrNull()
        if (value != null) {
            val result = value / 100.0
            displayText = formatResult(result)
            isNextDigitNew = true
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Bottom
    ) {
        // Display
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(bottom = 32.dp),
            contentAlignment = Alignment.BottomEnd
        ) {
            Text(
                text = displayText,
                fontSize = 64.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }

        // Buttons
        val buttonModifier = Modifier
            .weight(1f)
            .aspectRatio(1f)
            .padding(4.dp)

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CalculatorButton("C", Color.LightGray, Color.Black, buttonModifier) { onClearClick() }
                CalculatorButton("DEL", Color.LightGray, Color.Black, buttonModifier) { onDeleteClick() }
                CalculatorButton("%", Color.LightGray, Color.Black, buttonModifier) { onPercentageClick() }
                CalculatorButton("/", Color(0xFFFF9800), Color.White, buttonModifier) { onOperatorClick("/") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CalculatorButton("7", Color.DarkGray, Color.White, buttonModifier) { onDigitClick("7") }
                CalculatorButton("8", Color.DarkGray, Color.White, buttonModifier) { onDigitClick("8") }
                CalculatorButton("9", Color.DarkGray, Color.White, buttonModifier) { onDigitClick("9") }
                CalculatorButton("*", Color(0xFFFF9800), Color.White, buttonModifier) { onOperatorClick("*") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CalculatorButton("4", Color.DarkGray, Color.White, buttonModifier) { onDigitClick("4") }
                CalculatorButton("5", Color.DarkGray, Color.White, buttonModifier) { onDigitClick("5") }
                CalculatorButton("6", Color.DarkGray, Color.White, buttonModifier) { onDigitClick("6") }
                CalculatorButton("-", Color(0xFFFF9800), Color.White, buttonModifier) { onOperatorClick("-") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CalculatorButton("1", Color.DarkGray, Color.White, buttonModifier) { onDigitClick("1") }
                CalculatorButton("2", Color.DarkGray, Color.White, buttonModifier) { onDigitClick("2") }
                CalculatorButton("3", Color.DarkGray, Color.White, buttonModifier) { onDigitClick("3") }
                CalculatorButton("+", Color(0xFFFF9800), Color.White, buttonModifier) { onOperatorClick("+") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CalculatorButton("0", Color.DarkGray, Color.White, Modifier.weight(2.1f).aspectRatio(2.1f).padding(4.dp)) { onDigitClick("0") }
                CalculatorButton(".", Color.DarkGray, Color.White, buttonModifier) { onDecimalClick() }
                CalculatorButton("=", Color(0xFFFF9800), Color.White, buttonModifier) { onEqualClick() }
            }
        }
    }
}

@Composable
fun CalculatorButton(
    text: String,
    backgroundColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(containerColor = backgroundColor, contentColor = contentColor),
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(
            text = text,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Preview(showBackground = true)
@Composable
fun CalculatorPreview() {
    MyCalculatorAppTheme {
        CalculatorScreen()
    }
}
