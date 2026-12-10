package com.studyflow.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.FilterChip
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val Ink = Color(0xFF17221F)
private val Muted = Color(0xFF77817B)
private val Green = Color(0xFF3D7559)
private val Cream = Color(0xFFF7F6F1)
private val Line = Color(0xFFE8E8E0)

data class StudyTask(
    val id: Long,
    val title: String,
    val category: String,
    val minutes: Int,
    val done: Boolean = false
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("studyflow", MODE_PRIVATE)
        setContent {
            MaterialTheme {
                val tasks = remember {
                    mutableStateListOf<StudyTask>().apply {
                        addAll(readTasks(prefs.getString("tasks", null)))
                    }
                }
                if (tasks.isEmpty() && !prefs.contains("tasks")) {
                    tasks.addAll(
                        listOf(
                            StudyTask(1, "复习上周错题", "数学", 25),
                            StudyTask(2, "完成英语听力练习", "英语", 20),
                            StudyTask(3, "整理今天的课堂笔记", "复习", 15)
                        )
                    )
                    writeTasks(prefs, tasks)
                }
                StudyFlowScreen(tasks = tasks, onSave = { writeTasks(prefs, tasks) })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StudyFlowScreen(tasks: MutableList<StudyTask>, onSave: () -> Unit) {
    var filter by remember { mutableStateOf("全部") }
    var showAdd by remember { mutableStateOf(false) }
    val categories = listOf("全部", "数学", "英语", "复习")
    val visible = tasks.filter { filter == "全部" || it.category == filter }
    val completed = tasks.count { it.done }
    val totalMinutes = tasks.filter { it.done }.sumOf { it.minutes }
    val today = LocalDate.now()
    val dateLabel = today.format(DateTimeFormatter.ofPattern("M月d日 · EEEE", java.util.Locale.CHINA))

    Surface(color = Cream) {
        Column(Modifier.fillMaxSize().padding(horizontal = 22.dp)) {
            Spacer(Modifier.height(28.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("STUDYFLOW", color = Green, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("把今天学好", color = Ink, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                }
                Box(Modifier.size(46.dp).background(Color(0xFFE5EEE5), CircleShape), contentAlignment = Alignment.Center) {
                    Text("✦", color = Green, fontSize = 22.sp)
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(dateLabel, color = Muted, fontSize = 14.sp)
            Spacer(Modifier.height(22.dp))

            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF234A39)), shape = RoundedCornerShape(24.dp)) {
                Column(Modifier.fillMaxWidth().padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("今日进度", color = Color(0xFFD0DFD1), fontSize = 13.sp)
                            Spacer(Modifier.height(5.dp))
                            Text("${completed} / ${tasks.size} 项完成", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("$totalMinutes", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                            Text("分钟专注", color = Color(0xFFD0DFD1), fontSize = 12.sp)
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                    val progress = if (tasks.isEmpty()) 0f else completed.toFloat() / tasks.size
                    androidx.compose.material3.LinearProgressIndicator(
                        progress = { progress }, modifier = Modifier.fillMaxWidth().height(7.dp),
                        color = Color(0xFFB9D9A9), trackColor = Color(0xFF527260)
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(if (completed == tasks.size && tasks.isNotEmpty()) "太棒了，今天的计划已完成" else "稳稳推进，专注当下的一小步", color = Color(0xFFD0DFD1), fontSize = 12.sp)
                }
            }

            Spacer(Modifier.height(25.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("今日计划", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("${tasks.size} 个任务", color = Muted, fontSize = 13.sp)
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                categories.forEach { category ->
                    FilterChip(selected = filter == category, onClick = { filter = category }, label = { Text(category) })
                }
            }
            Spacer(Modifier.height(5.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                items(visible, key = { it.id }) { task ->
                    TaskCard(task = task, onToggle = {
                        val index = tasks.indexOfFirst { it.id == task.id }
                        if (index >= 0) tasks[index] = tasks[index].copy(done = !tasks[index].done)
                        onSave()
                    })
                }
                item { Spacer(Modifier.height(10.dp)) }
            }
            Button(onClick = { showAdd = true }, modifier = Modifier.fillMaxWidth().padding(bottom = 22.dp).height(54.dp), shape = RoundedCornerShape(17.dp)) {
                Text("＋   添加学习任务", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            }
        }
    }

    if (showAdd) {
        AddTaskDialog(onDismiss = { showAdd = false }, onAdd = { title, category, minutes ->
            tasks.add(StudyTask(System.currentTimeMillis(), title, category, minutes.coerceAtLeast(1)))
            onSave()
            showAdd = false
        })
    }
}

@Composable
private fun TaskCard(task: StudyTask, onToggle: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp), elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = task.done, onCheckedChange = { onToggle() })
            Column(Modifier.weight(1f).padding(start = 4.dp)) {
                Text(task.title, color = if (task.done) Muted else Ink, fontSize = 15.sp, fontWeight = FontWeight.Medium,
                    textDecoration = if (task.done) TextDecoration.LineThrough else TextDecoration.None)
                Spacer(Modifier.height(5.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(task.category, color = Green, fontSize = 12.sp)
                    Text("  ·  ${task.minutes} 分钟", color = Muted, fontSize = 12.sp)
                }
            }
            Text(if (task.done) "✓" else "○", color = if (task.done) Green else Line, fontSize = 19.sp, modifier = Modifier.padding(horizontal = 5.dp))
        }
    }
}

@Composable
private fun AddTaskDialog(onDismiss: () -> Unit, onAdd: (String, String, Int) -> Unit) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("数学") }
    var minutes by remember { mutableStateOf("25") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("安排一项学习") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("任务名称") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf("数学", "英语", "复习").forEach { item ->
                        FilterChip(selected = category == item, onClick = { category = item }, label = { Text(item) })
                    }
                }
                OutlinedTextField(value = minutes, onValueChange = { minutes = it.filter(Char::isDigit).take(3) }, label = { Text("预计分钟") }, singleLine = true)
            }
        },
        confirmButton = { TextButton(onClick = { if (title.isNotBlank()) onAdd(title.trim(), category, minutes.toIntOrNull() ?: 25) }) { Text("添加") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}

private fun readTasks(raw: String?): List<StudyTask> = try {
    if (raw == null) emptyList() else {
        val array = JSONArray(raw)
        (0 until array.length()).map { i ->
            val item = array.getJSONObject(i)
            StudyTask(item.getLong("id"), item.getString("title"), item.getString("category"), item.getInt("minutes"), item.getBoolean("done"))
        }
    }
} catch (_: Exception) { emptyList() }

private fun writeTasks(prefs: android.content.SharedPreferences, tasks: List<StudyTask>) {
    val array = JSONArray()
    tasks.forEach { task ->
        array.put(JSONObject().apply {
            put("id", task.id); put("title", task.title); put("category", task.category)
            put("minutes", task.minutes); put("done", task.done)
        })
    }
    prefs.edit().putString("tasks", array.toString()).apply()
}
