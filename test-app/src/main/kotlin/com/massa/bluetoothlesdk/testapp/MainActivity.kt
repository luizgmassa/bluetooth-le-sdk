package com.massa.bluetoothlesdk.testapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.massa.bluetoothlesdk.data.datasource.devicemock.SimulatorBehavior
import com.massa.bluetoothlesdk.testapp.ui.theme.BluetoothLETestAppTheme
import com.massa.bluetoothlesdk.testapp.viewmodel.SyncUiState
import com.massa.bluetoothlesdk.testapp.viewmodel.SyncViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BluetoothLETestAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SyncTestScreen()
                }
            }
        }
    }
}

@Composable
fun SyncTestScreen(viewModel: SyncViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Bluetooth LE SDK Tester",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SimulatorBehaviorSection(
                currentBehavior = uiState.simulatorBehavior,
                onBehaviorChange = { viewModel.updateSimulatorBehavior(it) }
            )

            ConfigurationSection(
                uiState = uiState,
                onMaxRetriesChange = { viewModel.updateMaxRetries(it) },
                onChunkSizeChange = { viewModel.updateChunkSize(it) },
                onBondingTimeoutChange = { viewModel.updateBondingTimeout(it) },
                onConnectionTimeoutChange = { viewModel.updateConnectionTimeout(it) },
                onSyncTimeoutChange = { viewModel.updateSyncTimeout(it) }
            )

            Divider()

            SyncControlSection(
                isSyncing = uiState.isSyncing,
                onSyncClick = { viewModel.startSync() },
                onCancelClick = { viewModel.cancelSync() }
            )

            Divider()

            StatusSection(uiState = uiState)

            Divider()
        }

        EventsSection(uiState = uiState, modifier = Modifier.weight(1.2f))
    }
}

@Composable
fun SimulatorBehaviorSection(
    currentBehavior: SimulatorBehavior,
    onBehaviorChange: (SimulatorBehavior) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Simulator Behavior",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
            
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { expanded = true },
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = currentBehavior.name)
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                    }
                }
                
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.fillMaxWidth(0.9f)
                ) {
                    SimulatorBehavior.entries.forEach { behavior ->
                        DropdownMenuItem(
                            text = { Text(behavior.name) },
                            onClick = {
                                onBehaviorChange(behavior)
                                expanded = false
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ConfigurationSection(
    uiState: SyncUiState,
    onMaxRetriesChange: (Int) -> Unit,
    onChunkSizeChange: (Int) -> Unit,
    onBondingTimeoutChange: (Long) -> Unit,
    onConnectionTimeoutChange: (Long) -> Unit,
    onSyncTimeoutChange: (Long) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "SDK Configuration",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ConfigField(
                    label = "Max Retries",
                    value = uiState.maxRetries.toString(),
                    onValueChange = { onMaxRetriesChange(it.toIntOrNull() ?: 3) },
                    modifier = Modifier.weight(1f)
                )
                ConfigField(
                    label = "Chunk Size",
                    value = uiState.chunkSize.toString(),
                    onValueChange = { onChunkSizeChange(it.toIntOrNull() ?: 20) },
                    modifier = Modifier.weight(1f)
                )
            }

            ConfigField(
                label = "Bonding Timeout (ms)",
                value = uiState.bondingTimeoutMs.toString(),
                onValueChange = { onBondingTimeoutChange(it.toLongOrNull() ?: 30000) }
            )

            ConfigField(
                label = "Connection Timeout (ms)",
                value = uiState.connectionTimeoutMs.toString(),
                onValueChange = { onConnectionTimeoutChange(it.toLongOrNull() ?: 15000) }
            )

            ConfigField(
                label = "Sync Timeout (ms)",
                value = uiState.syncTimeoutMs.toString(),
                onValueChange = { onSyncTimeoutChange(it.toLongOrNull() ?: 60000) }
            )
        }
    }
}

@Composable
fun ConfigField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(text = label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            textStyle = LocalTextStyle.current.copy(fontSize = 14.sp)
        )
    }
}

@Composable
fun SyncControlSection(
    isSyncing: Boolean,
    onSyncClick: () -> Unit,
    onCancelClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Sync Control",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onSyncClick,
                    enabled = !isSyncing,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Start Sync")
                }

                Button(
                    onClick = onCancelClick,
                    enabled = isSyncing,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(Icons.Default.Stop, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Cancel")
                }
            }
        }
    }
}

@Composable
fun StatusSection(uiState: SyncUiState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Current Status",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )

            StatusItem(label = "Sync Status", value = uiState.syncStatus)
            StatusItem(label = "Bond State", value = uiState.bondState)
            StatusItem(label = "Connection State", value = uiState.connectionState)

            if (uiState.errorMessage.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Text(
                        text = uiState.errorMessage,
                        modifier = Modifier.padding(12.dp),
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }
    }
}

@Composable
fun StatusItem(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun EventsSection(uiState: SyncUiState, modifier: Modifier = Modifier) {
    val listState = rememberLazyListState()

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Debug Events (${uiState.events.size})",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )

            if (uiState.events.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "No events yet. Start a sync to see data.",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxSize(),
                    reverseLayout = true
                ) {
                    items(uiState.events.reversed()) { event ->
                        EventCard(event = event)
                    }
                }
            }
        }
    }
}

@Composable
fun EventCard(event: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Text(
            text = event,
            modifier = Modifier.padding(8.dp),
            fontSize = 11.sp,
            lineHeight = 14.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
