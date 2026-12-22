package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.LocalContext
import com.example.data.database.CocoDatabase
import com.example.data.database.LimboRepository
import kotlinx.coroutines.launch
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.analytics.LimboAnalytics
import com.example.data.analytics.LimboProvablyFair
import java.math.BigDecimal
import com.example.ui.theme.CocoGreen
import com.example.ui.theme.DeepSwampBg
import com.example.ui.theme.SwampCard
import com.example.ui.theme.TextLight
import com.example.ui.theme.TextMuted
import java.util.Locale

@Composable
fun LimboScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val repository = remember(context) { LimboRepository(CocoDatabase.getDatabase(context)) }
    val savedResults by repository.observeResults().collectAsState(initial = emptyList())
    val savedCount by repository.observeCount().collectAsState(initial = 0)
    val scope = rememberCoroutineScope()
    var importMessage by remember { mutableStateOf<String?>(null) }
    var input by remember { mutableStateOf("") }
    var target by remember { mutableStateOf("2") }
    var serverSeed by remember { mutableStateOf("") }
    var clientSeed by remember { mutableStateOf("") }
    var nonce by remember { mutableStateOf("0") }
    var displayedMultiplier by remember { mutableStateOf("") }
    var fairnessMessage by remember { mutableStateOf<String?>(null) }
    val values = remember(input) { LimboAnalytics.parseMultipliers(input) }
    val savedValues = remember(savedResults) { savedResults.asReversed().mapNotNull { it.multiplier.toDoubleOrNull() } }
    val analysisValues = remember(savedValues, values) { savedValues + values }
    val summary = remember(analysisValues) { LimboAnalytics.analyze(analysisValues) }
    val targetValue = target.toDoubleOrNull()
    val theoretical = targetValue?.let { LimboAnalytics.theoreticalHitProbability(it) }
    val empirical = targetValue?.let { LimboAnalytics.empiricalHitRate(analysisValues, it) }

    Column(
        modifier = modifier.fillMaxSize().background(DeepSwampBg)
            .verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Limbo Analytics", style = MaterialTheme.typography.headlineMedium, color = CocoGreen)
        Text("Separate Limbo analysis. Enter historical multipliers separated by commas or new lines.",
            color = TextMuted)
        Card(colors = CardDefaults.cardColors(containerColor = SwampCard)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = input, onValueChange = { input = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Historical multipliers") },
                    minLines = 4
                )
                OutlinedTextField(
                    value = target, onValueChange = { target = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Target multiplier (e.g. 2)") },
                    singleLine = true
                )
                Text("Valid results: ${values.size}", color = TextMuted)
                Button(onClick = {
                    scope.launch {
                        val imported = repository.importMultipliers(values)
                        importMessage = "Saved $imported results to local history."
                        input = ""
                    }
                }, enabled = values.isNotEmpty()) { Text("Save to Limbo history") }
                importMessage?.let { Text(it, color = CocoGreen) }
                Text("Saved Limbo results: $savedCount", color = TextMuted)
            }
        }
        if (savedResults.isNotEmpty()) {
            Card(colors = CardDefaults.cardColors(containerColor = SwampCard)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Saved history (latest 10)", color = CocoGreen, style = MaterialTheme.typography.titleMedium)
                    savedResults.take(10).forEach { result ->
                        Metric("Imported result", result.multiplier + "x")
                    }
                }
            }
        }
        if (summary != null) {
            Card(colors = CardDefaults.cardColors(containerColor = SwampCard)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Historical summary", color = CocoGreen, style = MaterialTheme.typography.titleLarge)
                    Metric("Sample size", summary.count.toString())
                    Metric("Median", format(summary.median) + "x")
                    Metric("90th percentile", format(summary.percentile90) + "x")
                    Metric("At least 2x", format(summary.rateAtLeast2x) + "%")
                    Metric("At least 5x", format(summary.rateAtLeast5x) + "%")
                    Metric("At least 10x", format(summary.rateAtLeast10x) + "%")
                    Metric("At least 100x", format(summary.rateAtLeast100x) + "%")
                    Metric("Trailing average (10)", format(summary.trailingAverage10) + "x")
                    Metric("Current below-2x streak", summary.trailingBelow2xStreak.toString())
                }
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = SwampCard)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Provably Fair verification", color = CocoGreen, style = MaterialTheme.typography.titleLarge)
                Text("Verify a completed Limbo result using its revealed seeds and nonce.", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(serverSeed, { serverSeed = it }, Modifier.fillMaxWidth(), label = { Text("Revealed server seed") }, singleLine = true)
                OutlinedTextField(clientSeed, { clientSeed = it }, Modifier.fillMaxWidth(), label = { Text("Client seed") }, singleLine = true)
                OutlinedTextField(nonce, { nonce = it }, Modifier.fillMaxWidth(), label = { Text("Nonce") }, singleLine = true)
                OutlinedTextField(displayedMultiplier, { displayedMultiplier = it }, Modifier.fillMaxWidth(), label = { Text("Displayed result (e.g. 2.35)") }, singleLine = true)
                Button(onClick = {
                    fairnessMessage = try {
                        val n = nonce.toLongOrNull() ?: error("Nonce must be a whole number.")
                        val shown = displayedMultiplier.toBigDecimalOrNull() ?: error("Enter the displayed multiplier.")
                        val verified = LimboProvablyFair.matches(serverSeed, clientSeed, n, shown)
                        if (verified) "Verified: calculated result matches the displayed multiplier."
                        else "Not verified: calculated result does not match the displayed multiplier."
                    } catch (e: Exception) { "Unable to verify: ${e.message ?: "check the supplied values"}" }
                }, enabled = serverSeed.isNotBlank() && clientSeed.isNotBlank() && displayedMultiplier.isNotBlank()) { Text("Verify completed result") }
                fairnessMessage?.let { Text(it, color = if (it.startsWith("Verified:")) CocoGreen else TextMuted) }
            }
        }
        if (theoretical != null) {
            Card(colors = CardDefaults.cardColors(containerColor = SwampCard)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Target probability", color = CocoGreen, style = MaterialTheme.typography.titleLarge)
                    Metric("Theoretical chance", format(theoretical * 100.0) + "%")
                    if (empirical != null) Metric("Observed historical rate", format(empirical * 100.0) + "%")
                    Text("Theoretical estimate uses the published 98% RTP model. Historical frequency does not predict the next independent result.",
                        color = TextMuted, style = MaterialTheme.typography.bodySmall)
                }
            }
        } else {
            Text("Enter a target of at least 1x to calculate probability.", color = TextMuted)
        }
        Card(colors = CardDefaults.cardColors(containerColor = SwampCard)) {
            Column(Modifier.padding(14.dp)) {
                Text("Automatic collection: Not connected", color = TextLight, style = MaterialTheme.typography.titleMedium)
                Text("No verified permitted live Limbo results source is configured. This screen will not invent live results.",
                    color = TextMuted, style = MaterialTheme.typography.bodySmall)
            }
        }
        Text("Historical analysis only. Limbo outcomes are random; this tool cannot predict or guarantee future results.",
            color = TextMuted, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun Metric(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = TextMuted)
        Text(value, color = TextLight)
    }
}

private fun format(value: Double): String = String.format(Locale.US, "%.2f", value)
