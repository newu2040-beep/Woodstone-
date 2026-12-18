package com.woodstone.todo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private data class Todo(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val category: String = "Personal",
    val done: Boolean = false
)

private enum class TaskFilter { All, Active, Completed }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { WoodstoneApp() }
    }
}

@Composable
private fun WoodstoneApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("woodstone", 0) }
    var dark by remember { mutableStateOf(prefs.getBoolean("dark", false)) }
    var tasks by remember { mutableStateOf(loadTasks(prefs.getString("tasks", "[]") ?: "[]")) }
    var filter by remember { mutableStateOf(TaskFilter.All) }
    var showAdd by remember { mutableStateOf(false) }

    fun persist(next: List<Todo>) {
        tasks = next
        prefs.edit().putString("tasks", JSONArray().apply {
            next.forEach { t ->
                put(JSONObject().apply {
                    put("id", t.id); put("title", t.title)
                    put("category", t.category); put("done", t.done)
                })
            }
        }.toString()).apply()
    }

    val palette = if (dark) {
        WoodstonePalette(
            bg = Color(0xFF151713), surface = Color(0xFF20241E),
            card = Color(0xFF292E27), ink = Color(0xFFE7E9DF),
            muted = Color(0xFFAEB5A7), accent = Color(0xFFB9D0A8),
            accentInk = Color(0xFF263522), outline = Color(0xFF41483E)
        )
    } else {
        WoodstonePalette(
            bg = Color(0xFFF6F5EF), surface = Color(0xFFFFFEF9),
            card = Color(0xFFECEFE4), ink = Color(0xFF20251D),
            muted = Color(0xFF70776B), accent = Color(0xFF526B46),
            accentInk = Color.White, outline = Color(0xFFD9DED1)
        )
    }

    MaterialTheme(
        colorScheme = if (dark) darkColorScheme(
            primary = palette.accent, onPrimary = palette.accentInk,
            background = palette.bg, surface = palette.surface,
            onSurface = palette.ink, outline = palette.outline
        ) else lightColorScheme(
            primary = palette.accent, onPrimary = palette.accentInk,
            background = palette.bg, surface = palette.surface,
            onSurface = palette.ink, outline = palette.outline
        )
    ) {
        Surface(Modifier.fillMaxSize(), color = palette.bg) {
            Column(
                Modifier.fillMaxSize().padding(horizontal = 22.dp)
                    .statusBarsPadding().navigationBarsPadding()
            ) {
                Spacer(Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date()).uppercase(),
                            color = palette.muted, fontSize = 11.sp, fontWeight = FontWeight.Bold,
                            letterSpacing = 1.4.sp
                        )
                        Text("Woodstone", color = palette.ink, fontSize = 32.sp,
                            fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif)
                    }
                    FilledTonalIconButton(
                        onClick = {
                            dark = !dark
                            prefs.edit().putBoolean("dark", dark).apply()
                        },
                        shape = CircleShape,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = palette.card, contentColor = palette.ink
                        )
                    ) {
                        Icon(if (dark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = "Toggle light and dark mode")
                    }
                }

                Spacer(Modifier.height(24.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Column(Modifier.weight(1f)) {
                        Text("A little progress,", color = palette.muted, fontSize = 15.sp)
                        Text("every day.", color = palette.ink, fontSize = 25.sp,
                            fontWeight = FontWeight.SemiBold)
                    }
                    val completed = tasks.count { it.done }
                    Text("$completed / ${tasks.size} done", color = palette.accent,
                        fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = { if (tasks.isEmpty()) 0f else tasks.count { it.done }.toFloat() / tasks.size },
                    modifier = Modifier.fillMaxWidth().height(7.dp),
                    color = palette.accent, trackColor = palette.card,
                    strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                )

                Spacer(Modifier.height(25.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TaskFilter.entries.forEach { item ->
                        FilterChip(
                            selected = filter == item,
                            onClick = { filter = item },
                            label = { Text(item.name) },
                            shape = RoundedCornerShape(50),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.accent,
                                selectedLabelColor = palette.accentInk,
                                containerColor = palette.card,
                                labelColor = palette.muted
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true, selected = filter == item,
                                borderColor = Color.Transparent, selectedBorderColor = Color.Transparent
                            )
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))
                val visible = tasks.filter {
                    when (filter) {
                        TaskFilter.All -> true
                        TaskFilter.Active -> !it.done
                        TaskFilter.Completed -> it.done
                    }
                }
                AnimatedContent(targetState = visible.isEmpty(), label = "empty-state") { empty ->
                    if (empty) {
                        Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(Modifier.size(74.dp).background(palette.card, CircleShape),
                                    contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.TaskAlt, null, tint = palette.accent,
                                        modifier = Modifier.size(34.dp))
                                }
                                Spacer(Modifier.height(16.dp))
                                Text(if (tasks.isEmpty()) "A fresh start" else "Nothing here",
                                    color = palette.ink, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                                Text(if (tasks.isEmpty()) "Add your first task and make today count."
                                    else "Try another filter or add a new task.",
                                    color = palette.muted, fontSize = 14.sp)
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 18.dp)
                        ) {
                            items(visible, key = { it.id }) { task ->
                                TaskCard(task, palette,
                                    onToggle = { persist(tasks.map { if (it.id == task.id) it.copy(done = !it.done) else it }) },
                                    onDelete = { persist(tasks.filterNot { it.id == task.id }) })
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { showAdd = true },
                    modifier = Modifier.fillMaxWidth().height(58.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = palette.accentInk),
                    contentPadding = PaddingValues(horizontal = 22.dp)
                ) {
                    Icon(Icons.Rounded.Add, null)
                    Spacer(Modifier.width(9.dp))
                    Text("Add a task", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }

    if (showAdd) {
        AddTaskDialog(
            dark = dark,
            onDismiss = { showAdd = false },
            onAdd = { title, category ->
                persist(tasks + Todo(title = title, category = category))
                showAdd = false
            }
        )
    }
}

private data class WoodstonePalette(
    val bg: Color, val surface: Color, val card: Color, val ink: Color,
    val muted: Color, val accent: Color, val accentInk: Color, val outline: Color
)

@Composable
private fun TaskCard(task: Todo, p: WoodstonePalette, onToggle: () -> Unit, onDelete: () -> Unit) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.975f else 1f,
        animationSpec = spring(dampingRatio = 0.48f, stiffness = Spring.StiffnessMediumLow),
        label = "task-bounce"
    )
    Row(
        Modifier.fillMaxWidth().scale(scale).animateContentSize()
            .background(p.surface, RoundedCornerShape(23.dp))
            .padding(horizontal = 15.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(27.dp).background(if (task.done) p.accent else p.card, CircleShape)
                .clickable { onToggle() },
            contentAlignment = Alignment.Center
        ) {
            AnimatedVisibility(task.done, enter = scaleIn(spring()) + fadeIn(), exit = scaleOut() + fadeOut()) {
                Icon(Icons.Rounded.Check, null, tint = p.accentInk, modifier = Modifier.size(17.dp))
            }
        }
        Spacer(Modifier.width(13.dp))
        Column(Modifier.weight(1f)) {
            Text(task.title, color = if (task.done) p.muted else p.ink,
                fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                textDecoration = if (task.done) androidx.compose.ui.text.style.TextDecoration.LineThrough else null)
            Spacer(Modifier.height(3.dp))
            Text(task.category, color = p.muted, fontSize = 12.sp)
        }
        IconButton(onClick = onDelete) {
            Icon(Icons.Rounded.DeleteOutline, "Delete task", tint = p.muted)
        }
    }
}

@Composable
private fun AddTaskDialog(dark: Boolean, onDismiss: () -> Unit, onAdd: (String, String) -> Unit) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Personal") }
    val p = if (dark) Color(0xFF20241E) else Color(0xFFFFFEF9)
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = p,
        title = { Text("New task", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it },
                    label = { Text("What needs doing?") }, singleLine = true)
                Text("CATEGORY", fontSize = 11.sp, fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    listOf("Personal", "Work", "Study").forEach {
                        FilterChip(selected = category == it, onClick = { category = it },
                            label = { Text(it) })
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { if (title.isNotBlank()) onAdd(title.trim(), category) },
                enabled = title.isNotBlank()) { Text("Add task") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

private fun loadTasks(raw: String): List<Todo> = runCatching {
    val array = JSONArray(raw)
    (0 until array.length()).map { i ->
        val o = array.getJSONObject(i)
        Todo(o.optString("id", UUID.randomUUID().toString()),
            o.optString("title"), o.optString("category", "Personal"), o.optBoolean("done"))
    }
}.getOrDefault(emptyList())
