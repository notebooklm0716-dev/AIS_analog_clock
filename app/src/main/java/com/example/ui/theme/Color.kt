package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Primary Horological Palette (Brushed Champagne Gold & Deep Obsidian)
val ChampagneGold = Color(0xFFD8B87E)
val ChampagneGoldLight = Color(0xFFEDD6AA)
val ChampagneGoldDim = Color(0xFF9E8354)
val VermilionAccent = Color(0xFFD93B2B)
val VermilionBright = Color(0xFFF04A38)

// Dark Atelier Surfaces
val ObsidianBg = Color(0xFF0E1114)
val ObsidianSurface = Color(0xFF151A1F)
val ObsidianSurfaceHigh = Color(0xFF1D232A)
val ObsidianSurfaceHighest = Color(0xFF262E37)
val ObsidianOutline = Color(0xFF313B46)
val ObsidianOutlineSubtle = Color(0xFF222931)
val TextOnDark = Color(0xFFF2EFE9)
val TextOnDarkMuted = Color(0xFF9AA4AF)

// Light Atelier Surfaces (for Ivory/Railway daylight aesthetics)
val IvoryBg = Color(0xFFF4F1EA)
val IvorySurface = Color(0xFFFAF8F3)
val IvorySurfaceHigh = Color(0xFFECE7DC)
val IvoryOutline = Color(0xFFD4CCBE)
val TextOnLight = Color(0xFF1A1D21)
val TextOnLightMuted = Color(0xFF636A73)

// Super-LumiNova Glow
val LumeCyan = Color(0xFF5CF2C4)
val LumeGlowSoft = Color(0x665CF2C4)
val LumeBackground = Color(0xFF040608)

// Dial-specific palette tokens
data class WatchDialPalette(
    val outerBezelTop: Color,
    val outerBezelBottom: Color,
    val innerBezelRing: Color,
    val dialCenter: Color,
    val dialEdge: Color,
    val majorTick: Color,
    val minorTick: Color,
    val numeral: Color,
    val brandText: Color,
    val subText: Color,
    val hourHand: Color,
    val minuteHand: Color,
    val secondHand: Color,
    val handShadow: Color,
    val lumeFill: Color,
    val dateWindowBg: Color,
    val dateWindowBorder: Color,
    val dateWindowText: Color,
    val centerCapOuter: Color,
    val centerCapInner: Color,
    val screenBackdropTop: Color,
    val screenBackdropBottom: Color,
    val isDark: Boolean,
    val useRomanNumerals: Boolean = false,
    val useRailwayBatons: Boolean = false,
    val useLollipopSecond: Boolean = false,
)

val ObsidianDialPalette = WatchDialPalette(
    outerBezelTop = Color(0xFF474E57),
    outerBezelBottom = Color(0xFF1B1F24),
    innerBezelRing = Color(0xFFCEB07A),
    dialCenter = Color(0xFF1E242B),
    dialEdge = Color(0xFF0E1216),
    majorTick = Color(0xFFE5C890),
    minorTick = Color(0xFF6C7682),
    numeral = Color(0xFFEFECE6),
    brandText = Color(0xFFD8B87E),
    subText = Color(0xFF8C96A2),
    hourHand = Color(0xFFEAD3A5),
    minuteHand = Color(0xFFF3E4C6),
    secondHand = Color(0xFFE04130),
    handShadow = Color(0x88000000),
    lumeFill = Color(0xFFEDF7F1),
    dateWindowBg = Color(0xFF0C0F12),
    dateWindowBorder = Color(0xFFC8AB73),
    dateWindowText = Color(0xFFF4F1EA),
    centerCapOuter = Color(0xFFD8B87E),
    centerCapInner = Color(0xFF20252C),
    screenBackdropTop = Color(0xFF161B21),
    screenBackdropBottom = Color(0xFF090B0E),
    isDark = true,
)

val IvoryDialPalette = WatchDialPalette(
    outerBezelTop = Color(0xFFE0D1B4),
    outerBezelBottom = Color(0xFF9E8458),
    innerBezelRing = Color(0xFF8A7249),
    dialCenter = Color(0xFFFBF8F1),
    dialEdge = Color(0xFFEBE4D4),
    majorTick = Color(0xFF23272D),
    minorTick = Color(0xFF6B6559),
    numeral = Color(0xFF1D2024),
    brandText = Color(0xFF2A261F),
    subText = Color(0xFF6E6557),
    hourHand = Color(0xFF1B3A6B),
    minuteHand = Color(0xFF16325C),
    secondHand = Color(0xFFC83424),
    handShadow = Color(0x33000000),
    lumeFill = Color(0xFFF5F3EC),
    dateWindowBg = Color(0xFFFAF6EE),
    dateWindowBorder = Color(0xFF8A7249),
    dateWindowText = Color(0xFF1D2024),
    centerCapOuter = Color(0xFF1B3A6B),
    centerCapInner = Color(0xFFE0D1B4),
    screenBackdropTop = Color(0xFF1A1815),
    screenBackdropBottom = Color(0xFF0D0C0A),
    isDark = false,
    useRomanNumerals = true,
)

val RailwayDialPalette = WatchDialPalette(
    outerBezelTop = Color(0xFFDADEE3),
    outerBezelBottom = Color(0xFF7B838D),
    innerBezelRing = Color(0xFF9BA2AB),
    dialCenter = Color(0xFFFFFFFF),
    dialEdge = Color(0xFFF1F3F5),
    majorTick = Color(0xFF141618),
    minorTick = Color(0xFF24282C),
    numeral = Color(0xFF141618),
    brandText = Color(0xFF141618),
    subText = Color(0xFF5A616A),
    hourHand = Color(0xFF141618),
    minuteHand = Color(0xFF141618),
    secondHand = Color(0xFFD92B1E),
    handShadow = Color(0x38000000),
    lumeFill = Color(0xFF141618),
    dateWindowBg = Color(0xFFF4F6F8),
    dateWindowBorder = Color(0xFF2A2E33),
    dateWindowText = Color(0xFF141618),
    centerCapOuter = Color(0xFFD92B1E),
    centerCapInner = Color(0xFFFFFFFF),
    screenBackdropTop = Color(0xFF171A1E),
    screenBackdropBottom = Color(0xFF0B0D10),
    isDark = false,
    useRailwayBatons = true,
    useLollipopSecond = true,
)

val MarineNavyDialPalette = WatchDialPalette(
    outerBezelTop = Color(0xFFCFD6DF),
    outerBezelBottom = Color(0xFF546070),
    innerBezelRing = Color(0xFF7F94AD),
    dialCenter = Color(0xFF162D4A),
    dialEdge = Color(0xFF091526),
    majorTick = Color(0xFFF1F5F9),
    minorTick = Color(0xFF7B93B2),
    numeral = Color(0xFFEAF0F6),
    brandText = Color(0xFFE2C389),
    subText = Color(0xFF90A7C4),
    hourHand = Color(0xFFEBF0F5),
    minuteHand = Color(0xFFFFFFFF),
    secondHand = Color(0xFFE2B45C),
    handShadow = Color(0x77000000),
    lumeFill = Color(0xFFEAF7F2),
    dateWindowBg = Color(0xFF0B1A2D),
    dateWindowBorder = Color(0xFF94A8C2),
    dateWindowText = Color(0xFFF1F5F9),
    centerCapOuter = Color(0xFFE2B45C),
    centerCapInner = Color(0xFF0B1A2D),
    screenBackdropTop = Color(0xFF0F1B2B),
    screenBackdropBottom = Color(0xFF060B12),
    isDark = true,
)
