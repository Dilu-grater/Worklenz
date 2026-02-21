package com.worklenz.mvp.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawCircle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.worklenz.mvp.viewmodel.FocusViewModel
import com.worklenz.mvp.viewmodel.GoalsViewModel
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun OnboardingScreen(title: String, subtitle: String, onNext: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(title, style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(12.dp))
        Text(subtitle)
        Spacer(Modifier.height(24.dp))
        Button(onClick = onNext) { Text("Continue") }
    }
}

@Composable
fun DashboardScreen(
    viewModel: GoalsViewModel,
    onOpenGoals: () -> Unit,
    onStartFocus: () -> Unit,
    onSettings: () -> Unit
) {
    val dashboard by viewModel.dashboard.collectAsState()
    Scaffold {
        Column(Modifier.padding(it).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Today's Active Goals", style = MaterialTheme.typography.titleLarge)
            dashboard.activeGoals.take(3).forEach { goal -> Text("• ${goal.title}") }
            Button(onClick = onOpenGoals) { Text("View All Goals") }
            Button(onClick = onStartFocus) { Text("Quick Start Focus Mode") }
            LinearProgressIndicator(progress = { dashboard.completionRate / 100f }, modifier = Modifier.fillMaxWidth())
            Text("Completion Rate: ${dashboard.completionRate}%")
            Text("Motivational quote: ${dashboard.quote}")
            Button(onClick = onSettings) { Text("Settings") }
        }
    }
}

@Composable
fun GoalsScreen(viewModel: GoalsViewModel, onAddGoal: () -> Unit) {
    val goals by viewModel.goals.collectAsState()
    var filter by remember { mutableStateOf("All") }

    Scaffold(floatingActionButton = {
        FloatingActionButton(onClick = onAddGoal) { Icon(Icons.Default.Add, contentDescription = "Add") }
    }) {
        Column(Modifier.padding(it).padding(16.dp)) {
            Text("Goals", style = MaterialTheme.typography.titleLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("All", "Active", "Completed").forEach { option ->
                    Text(
                        text = option,
                        modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(
                            if (filter == option) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                            else Color.Transparent
                        ).padding(8.dp).clickable { filter = option }
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(goals.filter {
                    when (filter) {
                        "Active" -> !it.isCompleted
                        "Completed" -> it.isCompleted
                        else -> true
                    }
                }) { goal ->
                    Card(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                        Column(Modifier.padding(12.dp)) {
                            Text(goal.title, fontWeight = FontWeight.Bold)
                            Text("${goal.category} • Priority ${goal.priority}")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalEditorScreen(
    onSave: (String, String, String, Int) -> Unit,
    onCancel: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("General") }
    var priorityText by remember { mutableStateOf("1") }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Create Goal", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") })
        OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") })
        OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") })
        OutlinedTextField(value = priorityText, onValueChange = { priorityText = it }, label = { Text("Priority 1-5") })

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp)) {
                Text("Preview", fontWeight = FontWeight.Bold)
                Text("$title ($category)")
                Text(description)
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { onSave(title, description, category, priorityText.toIntOrNull() ?: 1) }) { Text("Save") }
            Button(onClick = onCancel) { Text("Cancel") }
        }
    }
}

@Composable
fun FocusScreen(onManageApps: () -> Unit, vm: FocusViewModel = viewModel()) {
    val state by vm.state.collectAsState()
    val progress by animateFloatAsState(targetValue = state.progress, label = "focusProgress")
    var showConfetti by remember { mutableStateOf(false) }

    LaunchedEffect(state.remainingSeconds) {
        if (state.remainingSeconds == 0) {
            showConfetti = true
            delay(2500)
            showConfetti = false
        }
    }

    Box(Modifier.fillMaxSize().padding(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Focus Mode", style = MaterialTheme.typography.headlineMedium)
            Text("Current Goal: Deep work session")
            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
            Text("Time left: ${state.remainingSeconds}s")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = vm::start) { Text("Start") }
                Button(onClick = vm::pause) { Text("Quick Break") }
                Button(onClick = { vm.reset(); }) { Text("End") }
            }
            Text("Prompt: Stay here. One task. One win.")
            Button(onClick = onManageApps) { Text("Configure App Blocking") }
        }
        AnimatedVisibility(visible = showConfetti, modifier = Modifier.align(Alignment.TopCenter)) {
            ConfettiEffect()
        }
    }
}

@Composable
private fun ConfettiEffect() {
    val particles = remember { mutableStateListOf<Pair<Float, Float>>() }
    LaunchedEffect(Unit) {
        particles.clear()
        repeat(80) { particles.add(Random.nextFloat() to Random.nextFloat()) }
    }
    Canvas(modifier = Modifier.fillMaxWidth().height(120.dp)) {
        particles.forEach { (x, y) ->
            drawCircle(
                color = Color(Random.nextFloat(), Random.nextFloat(), Random.nextFloat()),
                radius = 6f,
                center = androidx.compose.ui.geometry.Offset(x * size.width, y * size.height)
            )
        }
    }
}

@Composable
fun AppSelectionScreen(onDone: () -> Unit) {
    var search by remember { mutableStateOf("") }
    val apps = listOf("YouTube", "Instagram", "TikTok", "Reddit", "X", "Chrome")
    val selected = remember { mutableStateListOf<String>() }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Select Apps to Block", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(value = search, onValueChange = { search = it }, label = { Text("Search") })
        Row {
            Button(onClick = { selected.clear(); selected.addAll(apps) }) { Text("Select all") }
            Spacer(Modifier.size(8.dp))
            Button(onClick = { selected.clear() }) { Text("Deselect all") }
        }
        apps.filter { it.contains(search, true) }.forEach { app ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(checked = app in selected, onCheckedChange = {
                    if (it) selected.add(app) else selected.remove(app)
                })
                Text(app)
            }
        }
        Button(onClick = onDone) { Text("Save Configuration") }
    }
}

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    var notifications by remember { mutableStateOf(true) }
    var motivational by remember { mutableStateOf(true) }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Settings", style = MaterialTheme.typography.titleLarge)
        Row(verticalAlignment = Alignment.CenterVertically) { Switch(notifications, { notifications = it }); Text("Notifications") }
        Row(verticalAlignment = Alignment.CenterVertically) { Switch(motivational, { motivational = it }); Text("Motivational content") }
        Text("Focus default: 25 minutes")
        Text("Data backup/export: Local JSON (MVP placeholder)")
        Button(onClick = onBack) { Text("Back") }
    }
}
