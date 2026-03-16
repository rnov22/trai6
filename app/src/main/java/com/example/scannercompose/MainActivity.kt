package com.example.scannercompose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.videostreamer.scanner.ScannerSdk
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val receivedDataMap by ScannerSdk.receivedDataMap.collectAsState()
            val context = LocalContext.current
            val scope = rememberCoroutineScope()
            var isScanning by remember { mutableStateOf(false) }
            var hasScanFinished by remember { mutableStateOf(false) }

            MaterialTheme {
                Surface {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Button(
                            onClick = {
                                if (isScanning) return@Button
                                isScanning = true
                                scope.launch {
                                    try {
                                        ScannerSdk.startScan(context)
                                        hasScanFinished = true
                                    } finally {
                                        isScanning = false
                                    }
                                }
                            },
                            enabled = !isScanning,
                        ) {
                            Text(text = if (isScanning) "Scanning..." else "Scan")
                        }

                        if (hasScanFinished) {
                            DataTable(
                                modifier = Modifier.fillMaxWidth(),
                                data = receivedDataMap,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DataTable(
    data: Map<String, String>,
    modifier: Modifier = Modifier,
) {
    val rows = remember(data) { data.entries.map { it.key to it.value }.sortedBy { it.first } }

    LazyColumn(modifier = modifier) {
        item {
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(text = "Key", modifier = Modifier.weight(1f))
                Text(text = "Value", modifier = Modifier.weight(2f))
            }
        }
        items(rows, key = { (k, v) -> "${k}_${v}" }) { (key, value) ->
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(text = key, modifier = Modifier.weight(1f))
                Text(text = value, modifier = Modifier.weight(2f))
            }
        }
    }
}
