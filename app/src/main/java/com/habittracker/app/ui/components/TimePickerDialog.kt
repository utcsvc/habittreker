package com.habittracker.app.ui.components

import android.app.AlertDialog
import android.app.TimePickerDialog
import android.content.Context
import android.widget.TimePicker
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

@Composable
fun TimePickerDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    initialHour: Int,
    initialMinute: Int,
    onTimeSet: (Int, Int) -> Unit
) {
    val context = LocalContext.current
    var dialogRef by remember { mutableStateOf<AlertDialog?>(null) }

    LaunchedEffect(visible, initialHour, initialMinute) {
        if (!visible) {
            dialogRef?.dismiss()
            dialogRef = null
            return@LaunchedEffect
        }
        val picker = TimePicker(context).apply {
            is24HourView = true
            setHour(initialHour)
            setMinute(initialMinute)
        }
        dialogRef = AlertDialog.Builder(context)
            .setTitle("Выберите время")
            .setView(picker)
            .setPositiveButton("ОК") { _, _ ->
                onTimeSet(picker.hour, picker.minute)
            }
            .setNegativeButton("Отмена") { _, _ -> onDismissRequest() }
            .setOnCancelListener { onDismissRequest() }
            .create()
        dialogRef?.show()
    }

    DisposableEffect(Unit) {
        onDispose {
            dialogRef?.dismiss()
        }
    }
}
