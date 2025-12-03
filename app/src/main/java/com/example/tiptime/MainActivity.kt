package com.example.tiptime

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.tiptime.ui.theme.TipTimeTheme
import java.text.NumberFormat
import kotlin.math.ceil

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            TipTimeTheme {
                Surface(Modifier.fillMaxSize()) {
                    TipTimeLayout()
                }
            }
        }
    }
}

@Composable
fun TipTimeLayout(modifier: Modifier = Modifier) {
    val focus = LocalFocusManager.current

    // --- UI state ---
    var amountInput by remember { mutableStateOf("") }
    var tipInput by remember { mutableStateOf("15") }
    var roundUp by remember { mutableStateOf(false) }

    // --- Parsed numbers (safe) ---
    val amount = amountInput.toDoubleOrNull() ?: 0.0
    val tipPercent = tipInput.toDoubleOrNull() ?: 0.0

    val tipString = calculateTip(amount = amount, tipPercent = tipPercent, roundUp = roundUp)

    Column(
        modifier = modifier
            .statusBarsPadding()
            .padding(horizontal = 40.dp)
            .safeDrawingPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.calculate_tip),
            modifier = Modifier
                .padding(bottom = 16.dp, top = 40.dp)
                .align(Alignment.Start),
            style = MaterialTheme.typography.headlineSmall
        )

        // Bill amount
        EditNumberField(
            label = stringResource(R.string.bill_amount),
            value = amountInput,
            onValueChanged = { amountInput = it },
            imeAction = ImeAction.Next
        )

        Spacer(Modifier.height(12.dp))

        // Tip percentage
        EditNumberField(
            label = stringResource(R.string.tip_percentage),
            value = tipInput,
            onValueChanged = { tipInput = it },
            imeAction = ImeAction.Done,
            onDone = { focus.clearFocus() }
        )

        Spacer(Modifier.height(12.dp))

        // Round up switch
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.align(Alignment.Start)
        ) {
            Text(text = stringResource(R.string.round_up))
            Switch(checked = roundUp, onCheckedChange = { roundUp = it })
        }

        Spacer(Modifier.height(24.dp))
        Divider()
        Spacer(Modifier.height(24.dp))

        Text(
            text = stringResource(R.string.tip_amount, tipString),
            style = MaterialTheme.typography.displaySmall
        )

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun EditNumberField(
    label: String,
    value: String,
    onValueChanged: (String) -> Unit,
    imeAction: ImeAction,
    onDone: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val focus = LocalFocusManager.current
    TextField(
        value = value,
        onValueChange = onValueChanged,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = imeAction
        ),
        keyboardActions = KeyboardActions(
            onNext = { /* default moves focus */ },
            onDone = { onDone?.invoke() ?: focus.clearFocus() }
        ),
        modifier = modifier
            .fillMaxWidth()
    )
}

/**
 * Calculates and formats the tip.
 */
private fun calculateTip(amount: Double, tipPercent: Double = 15.0, roundUp: Boolean = false): String {
    var tip = amount * (tipPercent / 100.0)
    if (roundUp) tip = ceil(tip)
    return NumberFormat.getCurrencyInstance().format(tip)
}

@Preview(showBackground = true, widthDp = 360)
@Composable
fun TipTimeLayoutPreview() {
    TipTimeTheme { TipTimeLayout() }
}

