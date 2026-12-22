package com.tj.kareoke.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.foundation.focusGroup
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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

/** Settings as a side menu that slides in from the right, mirroring the main drawer. */
@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
@Composable
fun SettingsPanel(
    settings: AppSettings,
    selectedSource: String,
    onSourceChange: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val visible = remember { MutableTransitionState(false).apply { targetState = true } }
    val margin = settings.screenMargin
    val initialFocus = remember { FocusRequester() }
    // Same window as the app (a separate dialog window loses d-pad focus on some TVs)
    run {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                ),
            contentAlignment = Alignment.CenterEnd
        ) {
            AnimatedVisibility(
                visibleState = visible,
                enter = slideInHorizontally(initialOffsetX = { it })
            ) {
                // Start on the current margin so the d-pad works straight away
                LaunchedEffect(Unit) {
                    kotlinx.coroutines.delay(400)
                    runCatching { initialFocus.requestFocus() }
                }
                ModalDrawerSheet(
                    modifier = Modifier
                        .width(400.dp)
                        // Back must work while a control has focus (the focused control would
                        // otherwise swallow it), so catch it here, before the children see it.
                        .onPreviewKeyEvent { event ->
                            if (event.key == Key.Back) {
                                if (event.type == KeyEventType.KeyUp) onDismiss()
                                true
                            } else false
                        }
                        .focusProperties { exit = { FocusRequester.Cancel } }
                        .focusGroup()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        ),
                    drawerShape = RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(
                                start = 16.dp,
                                end = 16.dp + margin.horizontal,
                                top = 16.dp + margin.vertical,
                                bottom = 16.dp
                            )
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Settings",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                            IconButton(onClick = onDismiss, modifier = Modifier.focusHighlight(CircleShape)) {
                                Icon(Icons.Default.Close, contentDescription = "Close settings")
                            }
                        }

                        SettingSection("Screen margin") {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ScreenMargin.values().forEach { option ->
                                    val selected = settings.screenMargin == option
                                    FilterChip(
                                        selected = selected,
                                        onClick = { settings.updateScreenMargin(option) },
                                        label = { Text(option.label) },
                                        modifier = Modifier
                                            .focusHighlight(RoundedCornerShape(8.dp))
                                            .then(if (selected) Modifier.focusRequester(initialFocus) else Modifier)
                                    )
                                }
                            }
                            Text(
                                "Keeps everything away from the screen edges. Use it if your TV cuts them off.",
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
                                    modifier = Modifier.weight(1f).padding(end = 12.dp),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Switch(
                                    checked = settings.keepScreenAwake,
                                    onCheckedChange = { settings.updateKeepScreenAwake(it) },
                                    modifier = Modifier.focusHighlight(RoundedCornerShape(50))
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
                }
            }
        }
    }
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
