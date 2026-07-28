package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.unit.sp
import com.example.R

// Google Fonts Provider for dynamic secure loading
val provider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

// Font 1: The beautiful sketched outline font with stripe-shading
val CabinSketchFamily = FontFamily(
    Font(googleFont = GoogleFont("Cabin Sketch"), fontProvider = provider, weight = FontWeight.Normal),
    Font(googleFont = GoogleFont("Cabin Sketch"), fontProvider = provider, weight = FontWeight.Bold)
)

// Font 2: The chunky, organic, rounded display font ("GROVEZILLA" style)
val FredokaFamily = FontFamily(
    Font(googleFont = GoogleFont("Fredoka"), fontProvider = provider, weight = FontWeight.Light),
    Font(googleFont = GoogleFont("Fredoka"), fontProvider = provider, weight = FontWeight.Normal),
    Font(googleFont = GoogleFont("Fredoka"), fontProvider = provider, weight = FontWeight.Medium),
    Font(googleFont = GoogleFont("Fredoka"), fontProvider = provider, weight = FontWeight.SemiBold),
    Font(googleFont = GoogleFont("Fredoka"), fontProvider = provider, weight = FontWeight.Bold)
)

// Font 3: The heavy, blocky geometric display font ("THIKET" style)
val BungeeFamily = FontFamily(
    Font(googleFont = GoogleFont("Bungee"), fontProvider = provider, weight = FontWeight.Normal)
)

val Typography = Typography(
    displayMedium = TextStyle(
        fontFamily = FredokaFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 38.sp,
        lineHeight = 44.sp,
        letterSpacing = (-0.5).sp
    ),
    titleLarge = TextStyle(
        fontFamily = CabinSketchFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 30.sp,
        letterSpacing = 0.sp
    ),
    titleMedium = TextStyle(
        fontFamily = BungeeFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 18.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FredokaFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.25.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FredokaFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.25.sp
    ),
    labelLarge = TextStyle(
        fontFamily = CabinSketchFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 19.sp,
        letterSpacing = 0.5.sp
    ),
    labelSmall = TextStyle(
        fontFamily = BungeeFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 10.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.5.sp
    )
)
