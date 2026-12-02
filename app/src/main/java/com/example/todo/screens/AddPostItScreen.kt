package com.example.todo.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.todo.ui.components.readableOn
import com.example.todo.ui.theme.paletteColor
import com.example.todo.view_models.PostItViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

// Creazione (isEdit = false) o modifica (isEdit = true) di un post-it
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPostItScreen(
    initialDate: LocalDate,
    isEdit: Boolean,
    onDone: () -> Unit,
    viewModel: PostItViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    var formReady by remember { mutableStateOf(!isEdit) }
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(initialDate) }
    var alarmEnabled by remember { mutableStateOf(false) }
    var alarmDate by remember { mutableStateOf(initialDate) }
    var alarmTime by remember { mutableStateOf(LocalTime.of(9, 0)) }

    var showDatePicker by remember { mutableStateOf(false) }
    var showAlarmDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    // In modifica il form si riempie appena arrivano i dati del post-it
    LaunchedEffect(state) {
        val loaded = state.date
        if (!formReady && loaded != null) {
            title = state.title
            content = state.content
            date = loaded
            state.alarm?.let { alarm ->
                alarmEnabled = true
                alarmDate = alarm.toLocalDate()
                alarmTime = alarm.toLocalTime()
            }
            formReady = true
        }
    }

    val accent = paletteColor(if (isEdit) state.id.toInt() else initialDate.dayOfMonth)
    val onAccent = readableOn(accent)
    val alarmDateTime = if (alarmEnabled) LocalDateTime.of(alarmDate, alarmTime) else null
    val alarmInPast = alarmDateTime?.isBefore(LocalDateTime.now()) == true

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Titolo") },
            singleLine = true,
            shape = RoundedCornerShape(20.dp),
            colors = fieldColors(accent),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = content,
            onValueChange = { content = it },
            label = { Text("Descrizione") },
            minLines = 4,
            shape = RoundedCornerShape(20.dp),
            colors = fieldColors(accent),
            modifier = Modifier.fillMaxWidth()
        )

        // Data del post-it
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PillButton(
                text = "Giorno: ${date.format(FORMAT_DATE)}",
                color = paletteColor(3),
                modifier = Modifier.weight(1f),
                onClick = { showDatePicker = true }
            )
        }

        // Allarme con notifica
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = paletteColor(7).copy(alpha = 0.15f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Notifica all'ora dell'allarme",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = alarmEnabled,
                        onCheckedChange = { alarmEnabled = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = paletteColor(7)
                        )
                    )
                }

                if (alarmEnabled) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PillButton(
                            text = alarmDate.format(FORMAT_DATE),
                            color = paletteColor(9),
                            modifier = Modifier.weight(1f),
                            onClick = { showAlarmDatePicker = true }
                        )
                        PillButton(
                            text = alarmTime.format(DateTimeFormatter.ofPattern("HH:mm")),
                            color = paletteColor(5),
                            modifier = Modifier.weight(1f),
                            onClick = { showTimePicker = true }
                        )
                    }
                    if (alarmInPast) {
                        Text(
                            text = "L'orario è già passato: la notifica non verrà mostrata",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }
        }

        Button(
            onClick = {
                viewModel.save(
                    title = title.trim(),
                    content = content.trim(),
                    date = date,
                    alarm = alarmDateTime,
                    onSaved = onDone
                )
            },
            enabled = formReady && title.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = onAccent)
        ) {
            Text(
                text = if (isEdit) "Salva modifiche" else "Crea post-it",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }

    if (showDatePicker) {
        DatePickerSheet(
            initial = date,
            onConfirm = { date = it },
            onDismiss = { showDatePicker = false }
        )
    }

    if (showAlarmDatePicker) {
        DatePickerSheet(
            initial = alarmDate,
            onConfirm = { alarmDate = it },
            onDismiss = { showAlarmDatePicker = false }
        )
    }

    if (showTimePicker) {
        TimePickerSheet(
            initial = alarmTime,
            onConfirm = { alarmTime = it },
            onDismiss = { showTimePicker = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DatePickerSheet(
    initial: LocalDate,
    onConfirm: (LocalDate) -> Unit,
    onDismiss: () -> Unit
) {
    val pickerState = rememberDatePickerState(initialSelectedDateMillis = initial.toUtcMillis())
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                pickerState.selectedDateMillis?.let { onConfirm(it.toUtcLocalDate()) }
                onDismiss()
            }) { Text("OK") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annulla") }
        }
    ) {
        DatePicker(state = pickerState)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimePickerSheet(
    initial: LocalTime,
    onConfirm: (LocalTime) -> Unit,
    onDismiss: () -> Unit
) {
    val pickerState = rememberTimePickerState(
        initialHour = initial.hour,
        initialMinute = initial.minute,
        is24Hour = true
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ora dell'allarme") },
        text = { TimePicker(state = pickerState) },
        confirmButton = {
            TextButton(onClick = {
                onConfirm(LocalTime.of(pickerState.hour, pickerState.minute))
                onDismiss()
            }) { Text("OK") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annulla") }
        }
    )
}

@Composable
private fun PillButton(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(color)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = readableOn(color)
        )
    }
}

@Composable
private fun fieldColors(accent: Color) = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = accent,
    focusedLabelColor = accent,
    cursorColor = accent
)

private val FORMAT_DATE: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ITALIAN)

private fun LocalDate.toUtcMillis(): Long =
    atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

private fun Long.toUtcLocalDate(): LocalDate =
    Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()
