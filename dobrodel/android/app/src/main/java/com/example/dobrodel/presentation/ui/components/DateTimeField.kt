package com.example.dobrodel.presentation.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.dobrodel.presentation.ui.theme.Brilliant
import com.example.dobrodel.presentation.ui.theme.Montserrat
import com.example.dobrodel.presentation.ui.theme.VioletBlue
import java.time.Instant
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateTimeField(
    label: String,
    value: LocalDateTime?,
    onValueChange: (LocalDateTime?) -> Unit,
    modifier: Modifier = Modifier,
    error: String? = null
) {
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val dateState = remember { mutableStateOf(value?.toLocalDate()) }
    val timePickerState = rememberTimePickerState(
        initialHour = value?.hour ?: 0,
        initialMinute = value?.minute ?: 0
    )

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = value?.atZone(ZoneOffset.UTC)?.toInstant()?.toEpochMilli()
    )

    val formatter = remember { DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm") }

    LaunchedEffect(datePickerState.selectedDateMillis, timePickerState) {
        datePickerState.selectedDateMillis?.let { millis ->
            val date = Instant.ofEpochMilli(millis)
                .atZone(ZoneOffset.UTC)
                .toLocalDate()
            val time = LocalTime.of(timePickerState.hour, timePickerState.minute)
            onValueChange(LocalDateTime.of(date, time))
        }
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDatePicker = false
                        showTimePicker = true
                        dateState.value = Instant.ofEpochMilli(datePickerState.selectedDateMillis!!)
                            .atZone(ZoneOffset.UTC)
                            .toLocalDate()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = Brilliant)
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDatePicker = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = VioletBlue)
                ) { Text("Отмена") }
            },
            colors = DatePickerDefaults.colors(
                containerColor = Color.White,
                titleContentColor = Brilliant,
                headlineContentColor = Brilliant,
                subheadContentColor = VioletBlue,
                weekdayContentColor = VioletBlue,
                dayContentColor = VioletBlue,
                disabledDayContentColor = VioletBlue.copy(alpha = 0.3f),
                selectedDayContainerColor = Brilliant,
                selectedDayContentColor = Color.White,
                todayContentColor = Brilliant,
                todayDateBorderColor = Brilliant,
                navigationContentColor = Brilliant,
                selectedYearContainerColor = Brilliant,
                dateTextFieldColors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedIndicatorColor = Brilliant,
                    unfocusedIndicatorColor = VioletBlue.copy(alpha = 0.3f),
                    focusedLabelColor = Brilliant,
                    focusedTextColor = Color.Gray
                )
            )
        ) {
            DatePicker(state = datePickerState, colors = DatePickerDefaults.colors(
                containerColor = Color.White,
                titleContentColor = Brilliant,
                headlineContentColor = Brilliant,
                subheadContentColor = VioletBlue,
                weekdayContentColor = VioletBlue,
                dayContentColor = VioletBlue,
                disabledDayContentColor = VioletBlue.copy(alpha = 0.3f),
                selectedDayContainerColor = Brilliant,
                selectedDayContentColor = Color.White,
                todayContentColor = Brilliant,
                todayDateBorderColor = Brilliant,
                navigationContentColor = Brilliant,
                selectedYearContainerColor = Brilliant,
                dateTextFieldColors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedIndicatorColor = Brilliant,
                    unfocusedIndicatorColor = VioletBlue.copy(alpha = 0.3f),
                    focusedLabelColor = Brilliant,
                    focusedTextColor = Color.Gray
                )
            ))
        }
    }

    if (showTimePicker) {
        Dialog(onDismissRequest = { showTimePicker = false }) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    TimePicker(
                        state = timePickerState,
                        colors = TimePickerDefaults.colors(
                            clockDialColor = Color.Transparent,
                            selectorColor = Brilliant,
                            containerColor = Color.White,
                            periodSelectorBorderColor = Color.White,
                            timeSelectorSelectedContainerColor = Brilliant,
                            timeSelectorUnselectedContainerColor = Color.White,
                            clockDialSelectedContentColor = Color.White,
                            periodSelectorSelectedContentColor = VioletBlue,
                            clockDialUnselectedContentColor = VioletBlue,
                            timeSelectorUnselectedContentColor = VioletBlue,
                            periodSelectorUnselectedContentColor = VioletBlue,
                            periodSelectorUnselectedContainerColor = VioletBlue
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = { showTimePicker = false },
                            colors = ButtonDefaults.textButtonColors(contentColor = VioletBlue)
                        ) { Text("Отмена") }

                        Spacer(Modifier.width(8.dp))

                        TextButton(
                            onClick = {
                                showTimePicker = false
                                val date = dateState.value
                                if (date != null) {
                                    val time = LocalTime.of(timePickerState.hour, timePickerState.minute)
                                    onValueChange(LocalDateTime.of(date, time))
                                }
                            },
                            colors = ButtonDefaults.textButtonColors(contentColor = Brilliant)
                        ) { Text("OK") }
                    }
                }
            }
        }
    }

    OutlinedTextField(
        value = value?.format(formatter) ?: "",
        onValueChange = {},
        modifier = modifier.fillMaxWidth(),
        label = { Text(
            text = label
        )},
        placeholder = { Text(
            text = "дд.мм.гггг чч:мм",
            style = TextStyle(
                fontFamily = Montserrat,
                fontSize = 16.sp,
                color = Color.Gray
            )
        )},
        trailingIcon = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { showDatePicker = true }) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = "Выбрать дату и время",
                        tint = Brilliant
                    )
                }
                error?.let {
                    ErrorIconWithTooltip(errorMessage = it)
                    Spacer(modifier = Modifier.width(12.dp))
                }
            }
        },
        readOnly = true,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedIndicatorColor = if (error != null) Color.Red else Brilliant,
            unfocusedIndicatorColor = if (error != null) Color.Red else VioletBlue.copy(alpha = 0.3f),
            focusedLabelColor = Brilliant
        ),
        shape = RoundedCornerShape(16.dp),
        textStyle = TextStyle(
            fontFamily = Montserrat,
            fontSize = 16.sp,
            color = Color.Gray
        )
    )
}