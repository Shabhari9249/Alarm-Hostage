package com.example.alarmhostage

import android.Manifest
import android.app.TimePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.alarmhostage.data.Alarm
import com.example.alarmhostage.data.AlarmDatabase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

private val DeepBlue = Color(0xFF173F70)
private val BrightBlue = Color(0xFF347FD1)
private val LightBlue = Color(0xFFEAF3FF)
private val Background = Color(0xFFF5F8FC)

class AlarmViewModel(private val db: AlarmDatabase) : ViewModel() {
    val alarms = db.alarmDao().observeAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun add(alarm: Alarm, context: android.content.Context) {
        viewModelScope.launch {
            val id = db.alarmDao().insert(alarm).toInt()
            AlarmScheduling.schedule(context, alarm.copy(id = id))
        }
    }
    fun remove(alarm: Alarm, context: android.content.Context) {
        viewModelScope.launch {
            db.alarmDao().delete(alarm)
            AlarmScheduling.cancel(context, alarm.id)
        }
    }
}

class MainActivity : ComponentActivity() {
    private lateinit var vm: AlarmViewModel
    private val notificationPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) {}
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val db = Room.databaseBuilder(applicationContext, AlarmDatabase::class.java, "alarm_hostage_db").build()
        vm = ViewModelProvider(this, object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T = AlarmViewModel(db) as T
        })[AlarmViewModel::class.java]

        if (Build.VERSION.SDK_INT >= 33) notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        setContent { AlarmHostageApp(vm) }
    }
}

@Composable
fun AlarmHostageApp(vm: AlarmViewModel) {
    val alarms by vm.alarms.collectAsStateWithLifecycle()
    var showDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    MaterialTheme(colorScheme = lightColorScheme(primary = BrightBlue, secondary = DeepBlue, background = Background)) {
        Scaffold(
            containerColor = Background,
            floatingActionButton = {
                FloatingActionButton(onClick = { showDialog = true }, containerColor = BrightBlue, contentColor = Color.White) {
                    Icon(Icons.Default.Add, contentDescription = "Add alarm")
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                Column(Modifier.fillMaxWidth().background(DeepBlue).padding(24.dp)) {
                    Text("ALARM HOSTAGE", color = Color(0xFFB9D9FF), fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    Text("Snooze at your own risk.", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                    Text("Wake up on time. Keep your friends laughing.", color = Color(0xFFD9E9FA))
                }
                Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    InfoCard("Active alarms", alarms.size.toString(), Modifier.weight(1f))
                    InfoCard("Snooze penalty", "Selfie share", Modifier.weight(1f))
                }
                Text("Your alarms", Modifier.padding(horizontal = 18.dp), color = DeepBlue, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                if (alarms.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Alarm, null, tint = BrightBlue, modifier = Modifier.size(54.dp))
                            Text("No alarms yet", color = DeepBlue, fontWeight = FontWeight.Bold)
                            Text("Tap + to set your first Alarm Hostage.", color = Color.Gray)
                        }
                    }
                } else {
                    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(alarms, key = { it.id }) { alarm ->
                            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
                                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Alarm, null, tint = BrightBlue, modifier = Modifier.size(32.dp))
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text("%02d:%02d".format(alarm.hour, alarm.minute), color = DeepBlue, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                                        Text(alarm.label, color = Color.Gray)
                                        Text(if (alarm.selfieUri.isNotBlank()) "Pre-approved selfie selected" else "No selfie selected", color = if (alarm.selfieUri.isNotBlank()) Color(0xFF218653) else Color(0xFFB26A00), fontSize = 12.sp)
                                    }
                                    IconButton(onClick = { vm.remove(alarm, context) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete alarm", tint = Color(0xFFB3261E))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        if (showDialog) AddAlarmDialog(
            onDismiss = { showDialog = false },
            onSave = { alarm -> vm.add(alarm, context); showDialog = false }
        )
    }
}

@Composable
fun InfoCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(16.dp)) {
            Text(value, color = BrightBlue, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Text(title, color = Color.Gray, fontSize = 12.sp)
        }
    }
}

@Composable
fun AddAlarmDialog(onDismiss: () -> Unit, onSave: (Alarm) -> Unit) {
    val context = LocalContext.current
    var hour by remember { mutableIntStateOf(7) }
    var minute by remember { mutableIntStateOf(0) }
    var label by remember { mutableStateOf("Wake up!") }
    var selfie by remember { mutableStateOf<Uri?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        selfie = uri
        if (uri != null) {
            try { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) { }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create an Alarm Hostage") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Alarm time", color = DeepBlue, fontWeight = FontWeight.Bold)
                OutlinedButton(onClick = {
                    TimePickerDialog(context, { _, h, m -> hour = h; minute = m }, hour, minute, false).show()
                }) { Text("%02d:%02d".format(hour, minute)) }
                OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("Alarm label") }, singleLine = true)
                OutlinedButton(onClick = { picker.launch(arrayOf("image/*")) }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Image, null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (selfie == null) "Choose pre-approved selfie" else "Selfie selected ✓")
                }
                Text("Choose a photo you are comfortable sharing. Snoozing never posts automatically; Android will ask you to choose a group and confirm.", color = Color.Gray, fontSize = 12.sp)
            }
        },
        confirmButton = {
            Button(
                enabled = label.isNotBlank() && selfie != null,
                onClick = {
                    onSave(Alarm(hour = hour, minute = minute, label = label.trim(), selfieUri = selfie.toString()))
                }
            ) { Text("Save alarm") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
