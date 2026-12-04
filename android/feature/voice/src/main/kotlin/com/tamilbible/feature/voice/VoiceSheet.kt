package com.tamilbible.feature.voice

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tamilbible.domain.voice.VoiceCommand

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceSheet(
    onDismiss: () -> Unit,
    onCommandConfirmed: (VoiceCommand) -> Unit,
    viewModel: VoiceViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var manualQuery by remember { mutableStateOf("") }
    var permissionDenied by remember { mutableStateOf(false) }

    val micLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            permissionDenied = false
            viewModel.startListening()
        } else {
            permissionDenied = true
        }
    }

    LaunchedEffect(Unit) {
        viewModel.navigatedCommands.collect { command ->
            onCommandConfirmed(command)
            onDismiss()
        }
    }

    ModalBottomSheet(onDismissRequest = {
        viewModel.cancelListening()
        onDismiss()
    }) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "குரல் தேடல் / Voice Navigation",
                style = MaterialTheme.typography.titleMedium,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = state.selectedLanguageTag == "ta-IN",
                    onClick = { viewModel.setLanguageTag("ta-IN") },
                    label = { Text("தமிழ் (ta-IN)") },
                )
                FilterChip(
                    selected = state.selectedLanguageTag == "en-IN",
                    onClick = { viewModel.setLanguageTag("en-IN") },
                    label = { Text("English") },
                )
            }

            if (state.isListening) {
                Text(
                    text = state.partialTranscript.ifBlank { "Listening… e.g. \"யோவான் 3:16\" or \"John 3:16\"" },
                    style = MaterialTheme.typography.bodyLarge,
                )
                OutlinedButton(
                    onClick = viewModel::cancelListening,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                ) {
                    Icon(Icons.Default.Stop, contentDescription = "Cancel")
                    Spacer(Modifier.padding(4.dp))
                    Text("Cancel")
                }
            } else {
                Button(
                    onClick = {
                        val granted = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO,
                        ) == PackageManager.PERMISSION_GRANTED
                        if (granted) {
                            viewModel.startListening()
                        } else {
                            micLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Default.Mic, contentDescription = "Speak Reference")
                    Spacer(Modifier.padding(4.dp))
                    Text("Speak Reference")
                }
            }

            if (permissionDenied) {
                Text(
                    text = "Microphone permission is needed for voice commands. You can type a reference below instead.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            state.errorMessage?.let { err ->
                Text(
                    text = err,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            state.confirmationCommand?.let { pending ->
                Text(
                    text = "Did you mean: ${pending.bookNameTa ?: ""} (${pending.bookNameEn ?: ""}) ${pending.chapter ?: ""}${pending.startVerse?.let { ":$it" } ?: ""}?",
                    style = MaterialTheme.typography.bodyLarge,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = viewModel::confirmPendingCommand) { Text("Open") }
                    OutlinedButton(onClick = viewModel::dismissConfirmation) { Text("Retry") }
                }
            }

            // Manual fallback (always available offline)
            OutlinedTextField(
                value = manualQuery,
                onValueChange = { manualQuery = it },
                label = { Text("Or type reference (e.g. யோவான் 3:16, John 3:16)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedButton(
                onClick = { viewModel.submitTextReference(manualQuery) },
                enabled = manualQuery.isNotBlank(),
                modifier = Modifier.align(Alignment.End),
            ) {
                Text("Go")
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
