package kenzo.app.navira.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kenzo.app.navira.R
import java.util.Locale

/** Shared preset + HEX color picker used by route styling and saved-place markers. */
@Composable
fun ColorPickerDialog(title: String, initialColor: String, onSave: (String) -> Unit, onDismiss: () -> Unit, onReset: (() -> Unit)? = null) {
    val presets = remember { listOf("#1F6FEB", "#4285F4", "#D93838", "#E8923D", "#16A34A", "#8B5CF6", "#EC4899", "#F59E0B", "#14B8A6", "#FFFFFF", "#202124", "#9CA3AF") }
    var hex by remember(initialColor) { mutableStateOf(initialColor.removePrefix("#").uppercase(Locale.US).take(6)) }
    val valid = hex.matches(Regex("[0-9A-F]{6}"))
    val preview = if (valid) Color(android.graphics.Color.parseColor("#$hex")) else MaterialTheme.colorScheme.primary
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Spacer(Modifier.size(30.dp).clip(CircleShape).background(preview).border(1.dp, MaterialTheme.colorScheme.outline, CircleShape))
                    Text("#$hex", modifier = Modifier.padding(start = 10.dp), style = MaterialTheme.typography.titleMedium)
                }
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    presets.forEach { preset ->
                        val selected = hex.equals(preset.removePrefix("#"), ignoreCase = true)
                        Spacer(Modifier.size(32.dp).clip(CircleShape).background(Color(android.graphics.Color.parseColor(preset)))
                            .then(if (selected) Modifier.border(3.dp, MaterialTheme.colorScheme.primary, CircleShape) else Modifier.border(1.dp, MaterialTheme.colorScheme.outline, CircleShape))
                            .clickable { hex = preset.removePrefix("#") })
                    }
                }
                OutlinedTextField(value = hex, onValueChange = { value ->
                    hex = value.filter { it.isDigit() || it.lowercaseChar() in 'a'..'f' }.take(6).uppercase(Locale.US)
                }, label = { Text(stringResource(R.string.color_picker_hex)) }, singleLine = true, isError = hex.isNotEmpty() && !valid, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = { TextButton(onClick = { onSave("#$hex") }, enabled = valid) { Text(stringResource(R.string.list_save)) } },
        dismissButton = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (onReset != null) TextButton(onClick = onReset) { Text(stringResource(R.string.color_picker_reset)) }
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.list_cancel)) }
            }
        },
    )
}
