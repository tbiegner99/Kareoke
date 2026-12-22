package com.tj.kareoke.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tj.kareoke.settings.AppSettings
import com.tj.kareoke.settings.ScreenMargin
import com.tj.kareoke.utls.Constants

/** Backend source choices. "local" maps to tj-kareoke.com in Constants. */
private val sources = listOf(Constants.SOURCE_DEFAULT, Constants.SOURCE_LOCAL)

@Composable
fun SettingsDialog(
    settings: AppSettings,
    selectedSource: String,
    onSourceChange: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Settings") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                SettingSection("Screen margin") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ScreenMargin.values().forEach { option ->
                            FilterChip(
                                selected = settings.screenMargin == option,
                                onClick = { settings.updateScreenMargin(option) },
                                label = { Text(option.label) }
                            )
                        }
                    }
                    Text(
                        "Moves the menu away from the screen edges. Use it if your TV cuts them off.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                SettingSection("Keep screen awake") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Stop the TV sleeping while Kareoke is open",
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Switch(
                            checked = settings.keepScreenAwake,
                            onCheckedChange = { settings.updateKeepScreenAwake(it) }
                        )
                    }
                }

                // Builds locked to one source (-PallowedSource) have nothing to choose
                if (Constants.LOCKED_SOURCE == null) {
                    SettingSection("Source") {
                        SourceDropdown(selectedSource = selectedSource, onSourceChange = onSourceChange)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}

@Composable
private fun SettingSection(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
        )
        content()
    }
}

@Composable
fun SourceDropdown(selectedSource: String, onSourceChange: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        DrawerButton(label = selectedSource, onClick = { expanded = true })
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            sources.forEach { source ->
                DropdownMenuItem(
                    text = { Text(source) },
                    onClick = {
                        expanded = false
                        if (source != selectedSource) onSourceChange(source)
                    }
                )
            }
        }
    }
}
