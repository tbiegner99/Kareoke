package com.tj.kareoke.ui.components

import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType

private const val MAX_ROOM_DIGITS = 10

/** Asks for a room number and calls [onJoin] with it. */
@Composable
fun JoinRoomDialog(
    currentRoomId: String,
    onJoin: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var input by remember { mutableStateOf("") }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }

    val canJoin = input.isNotEmpty() && input != currentRoomId
    val submit = { if (canJoin) onJoin(input) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Join room") },
        text = {
            OutlinedTextField(
                value = input,
                onValueChange = { new ->
                    input = new.filter { it.isDigit() }.take(MAX_ROOM_DIGITS)
                },
                label = { Text("Room number") },
                singleLine = true,
                isError = input == currentRoomId,
                supportingText = {
                    if (input == currentRoomId) Text("You are already in this room")
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Go
                ),
                keyboardActions = KeyboardActions(onGo = { submit() }),
                modifier = Modifier.focusRequester(focus)
            )
        },
        confirmButton = {
            TextButton(onClick = submit, enabled = canJoin) { Text("Join") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
