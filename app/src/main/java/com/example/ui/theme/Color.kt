package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Pure Black Colorless Studio Palette
val ObsidianDeep = Color(0xFF000000)
val ObsidianBase = Color(0xFF000000)
val ObsidianSurface = Color(0xFF0E0E10)
val ObsidianSurfaceElevated = Color(0xFF17171A)
val ObsidianOutline = Color(0xFF2C2C32)
val TextPrimary = Color(0xFFF4F4F5)
val TextSecondary = Color(0xFFA1A1AA)
val TextTertiary = Color(0xFF71717A)

// Neutral Monochrome Accents (no color tint on chrome/background)
val PsElectricBlue = Color(0xFFE4E4E7)
val PsDeepBlue = Color(0xFF27272A)
val StatusConnectedGreen = Color(0xFFE4E4E7)
val StatusAmber = Color(0xFFA1A1AA)
val StatusErrorRed = Color(0xFF71717A)
val MuteAmberLed = Color(0xFFD4D4D8)

// Action Button Symbol Colors (the ONLY colorful elements)
val SymbolTriangleGreen = Color(0xFF2BE3A8)
val SymbolCircleRed = Color(0xFFFF5C77)
val SymbolCrossBlue = Color(0xFF5FA8FF)
val SymbolSquarePink = Color(0xFFEA80FC)

// Shell Edition Palette Definition
data class ShellPalette(
    val bodyTop: Color,
    val bodyBottom: Color,
    val bodyBorder: Color,
    val innerGrip: Color,
    val centerTrimTop: Color,
    val centerTrimBottom: Color,
    val touchpadTop: Color,
    val touchpadBottom: Color,
    val touchpadDot: Color,
    val buttonCapTop: Color,
    val buttonCapBottom: Color,
    val buttonCapBorder: Color,
    val monoSymbolColor: Color,
    val shoulderTop: Color,
    val shoulderBottom: Color,
    val stickWell: Color,
    val stickCapTop: Color,
    val stickCapBottom: Color,
    val stickRim: Color,
    val subtleLabelColor: Color,
    val isLightShell: Boolean
)

/**
 * Default colorless stealth shell on pure #000000 black background.
 * Only the four action symbols (Triangle, Circle, Cross, Square) carry color.
 */
val StealthColorlessShell = ShellPalette(
    bodyTop = Color(0xFF0A0A0C),
    bodyBottom = Color(0xFF050506),
    bodyBorder = Color(0xFF2A2A30),
    innerGrip = Color(0xFF000000),
    centerTrimTop = Color(0xFF070708),
    centerTrimBottom = Color(0xFF000000),
    touchpadTop = Color(0xFF101013),
    touchpadBottom = Color(0xFF08080A),
    touchpadDot = Color(0xFF2E2E35),
    buttonCapTop = Color(0xFF1A1A1F),
    buttonCapBottom = Color(0xFF0D0D10),
    buttonCapBorder = Color(0xFF3A3A42),
    monoSymbolColor = Color(0xFFE4E4E7),
    shoulderTop = Color(0xFF16161A),
    shoulderBottom = Color(0xFF0A0A0C),
    stickWell = Color(0xFF000000),
    stickCapTop = Color(0xFF202026),
    stickCapBottom = Color(0xFF0D0D10),
    stickRim = Color(0xFF3E3E47),
    subtleLabelColor = Color(0xFFA1A1AA),
    isLightShell = false
)

val ClassicWhiteShell = ShellPalette(
    bodyTop = Color(0xFFE4E4E7),
    bodyBottom = Color(0xFFC4C4CC),
    bodyBorder = Color(0xFFFFFFFF),
    innerGrip = Color(0xFF121215),
    centerTrimTop = Color(0xFF141418),
    centerTrimBottom = Color(0xFF08080A),
    touchpadTop = Color(0xFFF4F4F6),
    touchpadBottom = Color(0xFFD4D4DC),
    touchpadDot = Color(0xFF9E9EA8),
    buttonCapTop = Color(0xFFFFFFFF),
    buttonCapBottom = Color(0xFFD4D4DC),
    buttonCapBorder = Color(0xFFA1A1AA),
    monoSymbolColor = Color(0xFF27272A),
    shoulderTop = Color(0xFF222226),
    shoulderBottom = Color(0xFF0E0E11),
    stickWell = Color(0xFF09090B),
    stickCapTop = Color(0xFF2C2C32),
    stickCapBottom = Color(0xFF121215),
    stickRim = Color(0xFF52525B),
    subtleLabelColor = Color(0xFF3F3F46),
    isLightShell = true
)

val MidnightBlackShell = ShellPalette(
    bodyTop = Color(0xFF1A1A1E),
    bodyBottom = Color(0xFF0B0B0D),
    bodyBorder = Color(0xFF36363D),
    innerGrip = Color(0xFF050506),
    centerTrimTop = Color(0xFF0D0D10),
    centerTrimBottom = Color(0xFF030304),
    touchpadTop = Color(0xFF222228),
    touchpadBottom = Color(0xFF121216),
    touchpadDot = Color(0xFF3A3A44),
    buttonCapTop = Color(0xFF26262C),
    buttonCapBottom = Color(0xFF131317),
    buttonCapBorder = Color(0xFF42424C),
    monoSymbolColor = Color(0xFFD4D4DC),
    shoulderTop = Color(0xFF25252B),
    shoulderBottom = Color(0xFF101014),
    stickWell = Color(0xFF030304),
    stickCapTop = Color(0xFF2A2A32),
    stickCapBottom = Color(0xFF101014),
    stickRim = Color(0xFF4A4A54),
    subtleLabelColor = Color(0xFFA1A1AA),
    isLightShell = false
)

val GraphiteGrayShell = ShellPalette(
    bodyTop = Color(0xFF323238),
    bodyBottom = Color(0xFF18181C),
    bodyBorder = Color(0xFF52525B),
    innerGrip = Color(0xFF09090B),
    centerTrimTop = Color(0xFF141418),
    centerTrimBottom = Color(0xFF08080A),
    touchpadTop = Color(0xFF3C3C44),
    touchpadBottom = Color(0xFF222228),
    touchpadDot = Color(0xFF5A5A64),
    buttonCapTop = Color(0xFF3A3A42),
    buttonCapBottom = Color(0xFF1E1E24),
    buttonCapBorder = Color(0xFF63636E),
    monoSymbolColor = Color(0xFFF4F4F5),
    shoulderTop = Color(0xFF2A2A30),
    shoulderBottom = Color(0xFF121216),
    stickWell = Color(0xFF070709),
    stickCapTop = Color(0xFF33333A),
    stickCapBottom = Color(0xFF141418),
    stickRim = Color(0xFF5C5C66),
    subtleLabelColor = Color(0xFFD4D4DC),
    isLightShell = false
)
