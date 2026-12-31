package com.maxrave.simpmusic.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

@Composable
actual fun rememberSongRecognitionController(
    onSongRecognized: (query: String) -> Unit,
): SongRecognitionController =
    remember {
        object : SongRecognitionController {
            override var state: SongRecognitionState by mutableStateOf(SongRecognitionState.Idle)
                private set
            override var amplitude: Float by mutableFloatStateOf(0f)
                private set

            override fun startListening() {
                state = SongRecognitionState.Error("Song recognition is not supported on Desktop yet")
            }

            override fun cancel() {
                state = SongRecognitionState.Idle
                amplitude = 0f
            }

            override fun reset() {
                state = SongRecognitionState.Idle
                amplitude = 0f
            }
        }
    }
