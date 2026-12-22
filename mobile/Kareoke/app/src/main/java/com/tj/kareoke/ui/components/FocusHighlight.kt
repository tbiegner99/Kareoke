package com.tj.kareoke.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/**
 * Draws a clear ring around the control while it has d-pad focus. TV remotes have no
 * pointer, so Material's faint focus tint is easy to miss.
 *
 * Put this BEFORE the control's own clickable/focusable (or pass it as the component's
 * `modifier`), because onFocusChanged only sees focus on what comes after it.
 */
fun Modifier.focusHighlight(
    shape: Shape = RoundedCornerShape(12.dp),
    color: Color? = null
): Modifier = composed {
    var focused by remember { mutableStateOf(false) }
    val ring = color ?: MaterialTheme.colorScheme.primary
    this
        .onFocusChanged { focused = it.hasFocus }
        .then(if (focused) Modifier.border(3.dp, ring, shape) else Modifier)
}
