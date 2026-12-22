package com.tj.kareoke.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.Modifier
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.graphics.Color
import android.app.Activity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import com.tj.kareoke.settings.AppSettings
import com.tj.kareoke.ui.components.SettingsPanel
import com.tj.kareoke.ui.components.JoinRoomDialog
import com.tj.kareoke.ui.components.MenuBar
import com.tj.kareoke.ui.components.MenuDrawerContent
import com.tj.kareoke.ui.screens.main.VideoPlayer
import com.tj.kareoke.ui.theme.KareokeTheme
import com.tj.kareoke.ui.viewmodels.RoomViewModel
import kotlinx.coroutines.launch

@Composable
fun Room(    viewModel: RoomViewModel,
             roomId:String,
             source: String,
             onSourceChange: (String) -> Unit,
             onChangeRoom: () -> Unit,
             onJoinRoom: (String) -> Unit,
             settings: AppSettings) {
    val state = viewModel.playlistState.collectAsState().value

    LaunchedEffect(roomId) {
        viewModel.loadPlaylist(roomId)

    }
    LaunchedEffect(state.currentItem) {
        viewModel.notifyCurrentItemUpdated(state.currentItem.value)

    }
    // What the user asked for, waiting on confirmation. null = no dialog.
    var pending by remember { mutableStateOf<PendingChange?>(null) }
    var showJoinDialog by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }

    // Keep the TV awake while the app is on screen (released automatically otherwise)
    val view = LocalView.current
    DisposableEffect(settings.keepScreenAwake) {
        view.keepScreenOn = settings.keepScreenAwake
        onDispose { view.keepScreenOn = false }
    }

    KareokeTheme {
        val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
        val scope = rememberCoroutineScope()
        if (showJoinDialog) {
            JoinRoomDialog(
                currentRoomId = roomId,
                onJoin = { newRoom ->
                    showJoinDialog = false
                    onJoinRoom(newRoom)
                    scope.launch { drawerState.close() }
                },
                onDismiss = { showJoinDialog = false }
            )
        }
        pending?.let { change ->
            AlertDialog(
                onDismissRequest = { pending = null },
                title = { Text(change.title) },
                text = { Text(change.message) },
                confirmButton = {
                    TextButton(onClick = {
                        pending = null
                        change.run()
                    }) { Text(change.confirmLabel) }
                },
                dismissButton = {
                    TextButton(onClick = { pending = null }) { Text("Cancel") }
                }
            )
        }
        // Handle back/exit/return button to close drawer if open
        BackHandler(enabled = drawerState.isOpen) {
            scope.launch { drawerState.close() }
        }
        // Back with the menu closed would quit the app, so ask first
        val activity = LocalContext.current as? Activity
        BackHandler(enabled = !drawerState.isOpen) {
            pending = PendingChange(
                title = "Exit Kareoke?",
                message = "Playback will stop.",
                confirmLabel = "Exit"
            ) { activity?.finish() }
        }
        Box(modifier = Modifier.fillMaxSize()) {
        ModalNavigationDrawer(

            drawerState = drawerState,
            drawerContent = {
                MenuDrawerContent(currentSong = state.currentItem.value,
                    roomId = roomId,
                    onChangeRoom = {
                        pending = PendingChange(
                            title = "New room?",
                            message = "You will leave room $roomId and join a new one. " +
                                "Anyone connected to this room will need to rejoin."
                        ) {
                            onChangeRoom()
                            scope.launch { drawerState.close() }
                        }
                    },
                    onJoinRoom = { showJoinDialog = true },
                    margin = settings.screenMargin,
                    onSkip = {
                        viewModel.itemFinished(roomId)
                        scope.launch {
                            drawerState.close()
                        }
                    },
                    onClose = {
                        scope.launch { drawerState.close() }
                    },
                )
            },
            content = {
                // The margin sits outside the content: bar and video both move in from the
                // edges, leaving a dark border that a cropping TV can hide.
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF303030))
                        .padding(
                            horizontal = settings.screenMargin.horizontal,
                            vertical = settings.screenMargin.vertical
                        )
                ) {
                    MenuBar(drawerState = drawerState, scope = scope, roomId = roomId,
                        onOpenSettings = { showSettings = true })
                    if (state.songs.hasValue()) {
                        VideoPlayer(currentItem = state.currentItem, songs = state.songs,
                            onMediaFinished = {
                                viewModel.itemFinished(roomId)
                            }
                        )
                    }
                }
            }
        )
            if (showSettings) {
                SettingsPanel(
                    settings = settings,
                    selectedSource = source,
                    onSourceChange = { newSource ->
                        pending = PendingChange(
                            title = "Switch source?",
                            message = "Switch from $source to $newSource? " +
                                "This also moves you to a new room."
                        ) {
                            showSettings = false
                            onSourceChange(newSource)
                            scope.launch { drawerState.close() }
                        }
                    },
                    onDismiss = { showSettings = false }
                )
            }
        // Back closes the settings panel first (declared last, so it wins)
        BackHandler(enabled = showSettings) { showSettings = false }
        }
    }
}

private class PendingChange(
    val title: String,
    val message: String,
    val confirmLabel: String = "Confirm",
    val run: () -> Unit
)
