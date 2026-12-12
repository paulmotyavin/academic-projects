import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dobrodel.presentation.ui.theme.Brilliant
import com.example.dobrodel.presentation.ui.theme.VioletBlue
import com.example.dobrodel.presentation.ui.theme.YellowBright
import kotlin.math.min

@Composable
fun PhoneNumberField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    isOrganization: Boolean = false,
    trailingIcon: @Composable() (() -> Unit)?,
    error: String?
) {

    val focusedIndicatorColor = if (error != null) Color.Red else if (isOrganization) YellowBright else Brilliant
    val unfocusedIndicatorColor = if (error != null) Color.Red else VioletBlue.copy(alpha = 0.3f)

    OutlinedTextField(
        value = value,
        onValueChange = { newText ->
            val filtered = newText.filter { it.isDigit() }.take(10)
            onValueChange(filtered)
        },
        label = { Text("Номер телефона") },
        visualTransformation = PhoneNumberTransformation(),
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedIndicatorColor = focusedIndicatorColor,
            unfocusedIndicatorColor = unfocusedIndicatorColor,
            focusedLabelColor = if (isOrganization) YellowBright else Brilliant
        ),
        trailingIcon = trailingIcon,
        shape = RoundedCornerShape(16.dp),
        textStyle = TextStyle(
            fontSize = 16.sp,
            color = Color.Gray
        )
    )
}

private class PhoneNumberTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val input = text.text
        if (input.isEmpty()) return TransformedText(AnnotatedString(""), OffsetMapping.Identity)

        val formatted = StringBuilder()
        val offsetMap = mutableListOf<Int>()

        formatted.append("+7")
        if (input.isNotEmpty()) {
            formatted.append(" (")
            for (i in 0 until min(3, input.length)) {
                formatted.append(input[i])
                offsetMap.add(formatted.length - 1)
            }
            if (input.length > 3) {
                formatted.append(") ")
                for (i in 3 until min(6, input.length)) {
                    formatted.append(input[i])
                    offsetMap.add(formatted.length - 1)
                }
                if (input.length > 6) {
                    formatted.append("-")
                    for (i in 6 until min(8, input.length)) {
                        formatted.append(input[i])
                        offsetMap.add(formatted.length - 1)
                    }
                    if (input.length > 8) {
                        formatted.append("-")
                        for (i in 8 until min(10, input.length)) {
                            formatted.append(input[i])
                            offsetMap.add(formatted.length - 1)
                        }
                    }
                }
            } else {
                formatted.append(")")
            }
        }

        return TransformedText(
            AnnotatedString(formatted.toString()),
            object : OffsetMapping {
                override fun originalToTransformed(offset: Int): Int {
                    if (offset < 0) return 0
                    return offsetMap.getOrElse(offset) { formatted.length }
                }

                override fun transformedToOriginal(offset: Int): Int {
                    if (offset < 0) return 0
                    return offsetMap.indexOfLast { it <= offset } + 1
                }
            }
        )
    }
}

fun String.formatPhone(): String {
    return if (length == 11) {
        "+7 (${substring(1,4)}) ${substring(4,7)}-${substring(7,9)}-${substring(9)}"
    } else {
        this
    }
}