package com.example.dobrodel.presentation.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.dobrodel.R

// Set of Material typography styles to start with
val Typography = Typography(
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    )
)

val Montserrat = FontFamily(
    fonts = listOf(
        Font(
            resId = R.font.montserrat_black,
            weight = FontWeight.Black,
            style = FontStyle.Normal
        ),
        Font(
            resId = R.font.montserrat_black_italic,
            weight = FontWeight.Black,
            style = FontStyle.Italic
        ),
        Font(
            resId = R.font.montserrat_bold,
            weight = FontWeight.Bold,
            style = FontStyle.Normal
        ),
        Font(
            resId = R.font.montserrat_bold_italic,
            weight = FontWeight.Bold,
            style = FontStyle.Italic,
        ),
        Font(
            resId = R.font.montserrat_extra_bold,
            weight = FontWeight.ExtraBold,
            style = FontStyle.Normal
        ),
        Font(
            resId = R.font.montserrat_extra_bold_italic,
            weight = FontWeight.ExtraBold,
            style = FontStyle.Italic,
        ),
        Font(
            resId = R.font.montserrat_extra_light,
            weight = FontWeight.ExtraLight,
            style = FontStyle.Normal
        ),
        Font(
            resId = R.font.montserrat_extra_light_italic,
            weight = FontWeight.ExtraLight,
            style = FontStyle.Italic,
        ),
        Font(
            resId = R.font.montserrat_thin,
            weight = FontWeight.Thin,
            style = FontStyle.Normal
        ),
        Font(
            resId = R.font.montserrat_thin_italic,
            weight = FontWeight.Thin,
            style = FontStyle.Italic,
        ),
        Font(
            resId = R.font.montserrat_semi_bold,
            weight = FontWeight.SemiBold,
            style = FontStyle.Normal
        ),
        Font(
            resId = R.font.montserrat_semi_bold_italic,
            weight = FontWeight.SemiBold,
            style = FontStyle.Italic,
        ),
        Font(
            resId = R.font.montserrat_regular,
            weight = FontWeight.Normal,
            style = FontStyle.Normal
        ),
        Font(
            resId = R.font.montserrat_italic,
            weight = FontWeight.Normal,
            style = FontStyle.Italic,
        ),
        Font(
            resId = R.font.montserrat_medium,
            weight = FontWeight.Medium,
            style = FontStyle.Normal
        ),
        Font(
            resId = R.font.montserrat_medium_italic,
            weight = FontWeight.Medium,
            style = FontStyle.Italic,
        ),
        Font(
            resId = R.font.montserrat_light,
            weight = FontWeight.Light,
            style = FontStyle.Normal
        ),
        Font(
            resId = R.font.montserrat_light_italic,
            weight = FontWeight.Light,
            style = FontStyle.Italic,
        ),
    )
)

val Stolzl = FontFamily(
    fonts = listOf(
        Font(
            resId = R.font.stolzl_book,
            weight = FontWeight.ExtraBold
        ),
        Font(
            resId = R.font.stolzl_bold,
            weight = FontWeight.Bold
        ),
        Font(
            resId = R.font.stolzl_light,
            weight = FontWeight.Light
        ),
        Font(
            resId = R.font.stolzl_medium,
            weight = FontWeight.Medium
        ),
        Font(
            resId = R.font.stolzl_regular,
            weight = FontWeight.Normal
        ),
        Font(
            resId = R.font.stolzl_thin,
            weight = FontWeight.Thin
        ),
    )
)