package com.tj.kareoke.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.tj.kareoke.settings.AppSettings
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.tj.kareoke.ui.viewmodels.RoomViewModel
import com.tj.kareoke.utls.Constants

private fun generateRoomId(): String {
    var id = ""
    repeat(5) { id += (0..9).random().toString() }
    return id
}

@Composable
fun MainScreen (
    viewModel: RoomViewModel
) {
    val context = LocalContext.current
    val settings = remember { AppSettings(context) }
    var source by rememberSaveable { mutableStateOf(Constants.INITIAL_SOURCE) }
    var roomId by rememberSaveable { mutableStateOf(generateRoomId()) }

    val online by rememberIsOnline()
    if (!online) {
        NetworkErrorScreen()
        return
    }

    // Re-enter whenever the room changes (new room, new source, or network returning).
    DisposableEffect(roomId) {
        viewModel.enterRoom(roomId)
        onDispose {
            viewModel.leaveRoom(roomId)
        }
    }
    Room(
        viewModel,
        roomId = roomId,
        source = source,
        onSourceChange = { selected ->
            // Ignored when the build is locked to one source
            if (Constants.LOCKED_SOURCE == null) {
                source = selected
                Constants.selectSource(selected)
                roomId = generateRoomId()
            }
        },
        onChangeRoom = { roomId = generateRoomId() },
        onJoinRoom = { roomId = it },
        settings = settings
    )
}
