import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dobrodel.R
import com.example.dobrodel.presentation.ui.components.ErrorIconWithTooltip
import com.example.dobrodel.presentation.ui.theme.Brilliant
import com.example.dobrodel.presentation.ui.theme.Montserrat
import com.example.dobrodel.presentation.ui.theme.VioletBlue
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateOfBirthField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier,
    error: String?) {
    var showDatePicker by remember { mutableStateOf(false) }

    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = null, selectableDates = PastSelectableDates())

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let {
                            val sdf = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
                            val date = Date(it)
                            onValueChange(sdf.format(date))
                        }
                        showDatePicker = false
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
                containerColor = Color.White
            )
        ) {
            DatePicker(state = datePickerState, colors = DatePickerDefaults.colors(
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

    OutlinedTextField(
        value = value,
        onValueChange = { newValue ->
            onValueChange(newValue)
        },
        modifier = Modifier.fillMaxWidth(),
        label = { Text("Дата рождения") },
        placeholder = { Text("дд.мм.гггг") },
        trailingIcon = {
            Row(verticalAlignment = Alignment.CenterVertically){
                IconButton(onClick = { showDatePicker = true }) {
                    Icon(
                        painter = painterResource(R.drawable.ic_calendar),
                        contentDescription = "Выбрать дату",
                        tint = Brilliant
                    )
                }
                if (error != null) {
                    ErrorIconWithTooltip(errorMessage = error)
                    Spacer(modifier = Modifier.width(12.dp))
                }            }
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Done
        ),
        readOnly = true,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedIndicatorColor = if (error != null) Color.Red else Brilliant,
            unfocusedIndicatorColor = if (error != null) Color.Red else VioletBlue.copy(alpha = 0.3f),
            focusedLabelColor = Brilliant,
            focusedTextColor = Color.Gray
        ),
        shape = RoundedCornerShape(16.dp),
        textStyle = TextStyle(
            fontFamily = Montserrat,
            fontSize = 16.sp,
            color = Color.Gray
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
class PastSelectableDates : SelectableDates {
    private val now = LocalDate.now()

    @ExperimentalMaterial3Api
    override fun isSelectableDate(utcTimeMillis: Long): Boolean {
        val selectedDate = Instant.ofEpochMilli(utcTimeMillis).atZone(ZoneId.systemDefault()).toLocalDate()
        return selectedDate.isBefore(now)
    }
}