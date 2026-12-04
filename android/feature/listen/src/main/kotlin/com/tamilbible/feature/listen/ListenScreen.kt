package com.tamilbible.feature.listen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tamilbible.data.preferences.VoiceGender

@Composable
fun ListenScreen(
    modifier: Modifier = Modifier,
    viewModel: ListenViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = state.title, style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = state.subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(24.dp))

        val maxDuration = state.durationMs.coerceAtLeast(1L).toFloat()
        Slider(
            value = state.currentPositionMs.toFloat().coerceIn(0f, maxDuration),
            onValueChange = { viewModel.seekTo(it.toLong()) },
            valueRange = 0f..maxDuration,
            modifier = Modifier.fillMaxWidth(),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(text = formatMs(state.currentPositionMs), style = MaterialTheme.typography.labelMedium)
            Text(text = formatMs(state.durationMs), style = MaterialTheme.typography.labelMedium)
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (state.isBuffering) {
                CircularProgressIndicator(modifier = Modifier.size(48.dp))
            } else {
                FilledIconButton(
                    onClick = viewModel::togglePlayPause,
                    modifier = Modifier.size(64.dp),
                ) {
                    Icon(
                        imageVector = if (state.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (state.isPlaying) "Pause" else "Play",
                    )
                }
            }

            IconButton(onClick = viewModel::stop) {
                Icon(imageVector = Icons.Default.Stop, contentDescription = "Stop")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(text = "Playback Speed", style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(0.75f, 1.0f, 1.25f, 1.5f).forEach { speed ->
                FilterChip(
                    selected = state.playbackSpeed == speed,
                    onClick = { viewModel.setPlaybackSpeed(speed) },
                    label = { Text("${speed}x") },
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(text = "Voice (குரல்)", style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            VoiceGender.entries.forEach { gender ->
                FilterChip(
                    selected = state.voiceGender == gender,
                    onClick = { viewModel.setVoiceGender(gender) },
                    label = { Text(gender.displayName) },
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(text = "Sleep Timer", style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(null, 15, 30, 60).forEach { mins ->
                FilterChip(
                    selected = state.sleepTimerMinutes == mins,
                    onClick = { viewModel.setSleepTimer(mins) },
                    label = { Text(if (mins == null) "Off" else "${mins}m") },
                )
            }
        }

        state.errorMessage?.let { err ->
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = err,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

private fun formatMs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val min = totalSec / 60L
    val sec = totalSec % 60L
    return "%d:%02d".format(min, sec)
}
