package com.vknxworks.arrctrl.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.vknxworks.arrctrl.R
import com.vknxworks.arrctrl.data.settings.ThemeChoice

/** One Ctrl / Signal palette. [CtrlColors.Dark] and [CtrlColors.Light] are the two there are. */
@Immutable
data class CtrlPalette(
    val isDark: Boolean,
    /** Accent used as text or an icon on the background (darker in light mode so it stays readable). */
    val accentText: Color,
    val background: Color,
    /** Cards, sheets, dialogs, the bottom bar. */
    val surface: Color,
    /** Raised surfaces inside cards. */
    val raised: Color,
    /** Card borders. */
    val cardBorder: Color,
    /** Borders on controls (buttons, fields, the profile picture, the bottom bar). */
    val controlBorder: Color,
    /** Dividers between list rows. */
    val divider: Color,
    val text: Color,
    val muted: Color,
    /** Disabled, stopped and unmonitored things. */
    val stopped: Color,
    val error: Color,
    val onError: Color,
    val errorContainer: Color,
    val onErrorContainer: Color,
    /** Progress bar track. */
    val track: Color,
    /** Switch track and knob when off. */
    val switchOff: Color,
    val switchOffKnob: Color,
    /** Empty PIN cell border. */
    val pinEmpty: Color,
)

/** The palette in use: dark or light, following the phone's dark theme setting. */
val LocalCtrlColors = staticCompositionLocalOf { CtrlColors.Dark }

/**
 * Ctrl / Signal: the shared look of the Ctrl series. Follows the phone's dark/light setting, with one
 * accent colour. Change [Accent] (and [Light]'s accentText) to recolour the whole app.
 *
 * The colour properties below read the current palette, so they're only available in composables.
 */
object CtrlColors {
    /** The one accent colour, as a fill: hero cards, main buttons, the selected tab, switches, PIN dots. */
    val Accent get() = PulseAccent.fill(Color(0xFF818CF8))
    /** Text and icons drawn on the accent, in both modes. */
    val OnAccent = Color(0xFF000000)

    /** The app's own colour: the seed of every tone when wallpaper colours are off or unavailable. */
    private val TonalSeed = Color(0xFF818CF8)

    /** Ctrl Tonal: the palettes below with their tones from the wallpaper (or [TonalSeed]). */
    val Dark: CtrlPalette get() = BaseDark.withTonal(PulseAccent.tonal(TonalSeed, true))

    val Light: CtrlPalette get() = BaseLight.withTonal(PulseAccent.tonal(TonalSeed, false))

    private val BaseDark get() = CtrlPalette(
        isDark = true,
        accentText = Accent,
        background = Color(0xFF000000),
        surface = Color(0xFF111215),
        raised = Color(0xFF1A1B1F),
        cardBorder = Color(0xFF111215),
        controlBorder = Color(0xFF1F2025),
        divider = Color(0xFF1C1D22),
        text = Color(0xFFF4F5F7),
        muted = Color(0xFF8E929B),
        stopped = Color(0xFF7A7E87),
        error = Color(0xFFFB7185),
        onError = Color(0xFF000000),
        errorContainer = Color(0xFF2A1517),
        onErrorContainer = Color(0xFFFFB3B3),
        track = Color(0xFF1F2025),
        switchOff = Color(0xFF26272D),
        switchOffKnob = Color(0xFF7A7E87),
        pinEmpty = Color(0xFF2E2F35),
    )

    /** "Signal Light". */
    private val BaseLight get() = CtrlPalette(
        isDark = false,
        accentText = PulseAccent.ink(Color(0xFF4338CA)),
        background = Color(0xFFF3F4F7),
        surface = Color(0xFFFFFFFF),
        raised = Color(0xFFE9EBEF),
        cardBorder = Color(0xFFFFFFFF),
        controlBorder = Color(0xFFD9DCE2),
        divider = Color(0xFFECEEF1),
        text = Color(0xFF111216),
        muted = Color(0xFF5E626C),
        stopped = Color(0xFF747882),
        error = Color(0xFFD12B4A),
        onError = Color(0xFFFFFFFF),
        errorContainer = Color(0xFFFBE4E4),
        onErrorContainer = Color(0xFF7A1A1A),
        track = Color(0xFFE3E6EA),
        switchOff = Color(0xFFDADDE3),
        switchOffKnob = Color(0xFF747882),
        pinEmpty = Color(0xFFCDD1D8),
    )

    val current: CtrlPalette @Composable @ReadOnlyComposable get() = LocalCtrlColors.current

    val AccentText: Color @Composable @ReadOnlyComposable get() = LocalCtrlColors.current.accentText
    val Background: Color @Composable @ReadOnlyComposable get() = LocalCtrlColors.current.background
    val Surface: Color @Composable @ReadOnlyComposable get() = LocalCtrlColors.current.surface
    val Raised: Color @Composable @ReadOnlyComposable get() = LocalCtrlColors.current.raised
    val CardBorder: Color @Composable @ReadOnlyComposable get() = LocalCtrlColors.current.cardBorder
    val ControlBorder: Color @Composable @ReadOnlyComposable get() = LocalCtrlColors.current.controlBorder
    val Divider: Color @Composable @ReadOnlyComposable get() = LocalCtrlColors.current.divider
    val Text: Color @Composable @ReadOnlyComposable get() = LocalCtrlColors.current.text
    val Muted: Color @Composable @ReadOnlyComposable get() = LocalCtrlColors.current.muted
    val Stopped: Color @Composable @ReadOnlyComposable get() = LocalCtrlColors.current.stopped
    val Error: Color @Composable @ReadOnlyComposable get() = LocalCtrlColors.current.error
    val Track: Color @Composable @ReadOnlyComposable get() = LocalCtrlColors.current.track
    val SwitchOff: Color @Composable @ReadOnlyComposable get() = LocalCtrlColors.current.switchOff
    val SwitchOffKnob: Color @Composable @ReadOnlyComposable get() = LocalCtrlColors.current.switchOffKnob
    val PinEmpty: Color @Composable @ReadOnlyComposable get() = LocalCtrlColors.current.pinEmpty
}

/** Kept for code that refers to the accent by its old name. */
val ArrAccent = CtrlColors.Accent

/**
 * Material colour scheme for a palette. `primary` is the accent as text and icons (readable on the
 * background); `primaryContainer` is the accent as a fill with dark content. In dark mode both are the accent.
 */
internal fun schemeFor(p: CtrlPalette): ColorScheme {
    val base = if (p.isDark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = p.accentText,
        onPrimary = if (p.isDark) CtrlColors.OnAccent else Color.White,
        primaryContainer = CtrlColors.Accent,
        onPrimaryContainer = CtrlColors.OnAccent,
        inversePrimary = CtrlColors.Accent,
        secondary = p.text,
        onSecondary = p.background,
        secondaryContainer = p.track,
        onSecondaryContainer = p.text,
        // "Done" states (downloaded, complete, healthy) use the plain text colour; the accent stays for "active".
        tertiary = p.text,
        onTertiary = p.background,
        tertiaryContainer = p.raised,
        onTertiaryContainer = p.text,
        background = p.background,
        onBackground = p.text,
        surface = p.background,
        onSurface = p.text,
        surfaceVariant = p.raised,
        onSurfaceVariant = p.muted,
        surfaceTint = Color.Transparent,
        surfaceBright = p.raised,
        surfaceDim = p.background,
        surfaceContainerLowest = p.background,
        surfaceContainerLow = p.surface,
        surfaceContainer = p.surface,
        surfaceContainerHigh = p.raised,
        surfaceContainerHighest = p.track,
        inverseSurface = p.text,
        inverseOnSurface = p.background,
        outline = p.controlBorder,
        outlineVariant = p.cardBorder,
        error = p.error,
        onError = p.onError,
        errorContainer = p.errorContainer,
        onErrorContainer = p.onErrorContainer,
        scrim = Color.Black,
    )
}

internal val Dark = schemeFor(CtrlColors.Dark)
internal val Light = schemeFor(CtrlColors.Light)


/** The phone's own system font (Roboto, or the manufacturer's): all UI text and headings. */
val SystemSans: FontFamily = FontFamily.Default

/** The phone's own monospace font: only for code-like text (addresses, rules, IDs). No fonts are bundled. */
val JetBrainsMono: FontFamily = FontFamily.Monospace

private fun style(size: Int, line: Int, weight: FontWeight, tracking: Double = 0.0, family: FontFamily = SystemSans) = TextStyle(
    fontFamily = family,
    fontSize = size.sp,
    lineHeight = line.sp,
    fontWeight = weight,
    letterSpacing = tracking.em,
)

/** Styles outside the Material type scale. */
object CtrlType {
    /** Section labels: mono, upper case, wide tracking, muted. Upper-case the text yourself. */
    val Label = style(11, 14, FontWeight.Medium, 0.16, JetBrainsMono)
    /** Label on an accent card. */
    val LabelStrong = style(11, 14, FontWeight.SemiBold, 0.16, JetBrainsMono)
    /** "ARR/CTRL". */
    val Wordmark = style(13, 16, FontWeight.SemiBold, 0.14, JetBrainsMono)
    /** Small mono readouts (sizes, ETAs, addresses, statuses). */
    val Mono = style(12, 16, FontWeight.Normal, 0.0, JetBrainsMono)
    val MonoMedium = style(12, 16, FontWeight.Medium, 0.0, JetBrainsMono)
    /** Status next to a list row ("RUN", "SEED"). */
    val Status = style(11, 14, FontWeight.Medium, 0.1, JetBrainsMono)
    /** Big numbers on the hero card. */
    val HeroNumber = style(64, 60, FontWeight.Bold, -0.05)
    /** Mid-size numbers on secondary cards. */
    val CardNumber = style(30, 34, FontWeight.SemiBold, -0.03)
    /** PIN pad keys. */
    val Key = style(26, 30, FontWeight.Medium, 0.0, JetBrainsMono)
}

private val AppTypography = Typography(
    displayLarge = style(56, 56, FontWeight.Bold, -0.04),
    displayMedium = style(48, 50, FontWeight.Bold, -0.04),
    displaySmall = style(40, 44, FontWeight.Bold, -0.035),
    headlineLarge = style(40, 44, FontWeight.Bold, -0.035),
    headlineMedium = style(36, 40, FontWeight.Bold, -0.035),
    headlineSmall = style(26, 30, FontWeight.Bold, -0.025),
    titleLarge = style(18, 24, FontWeight.SemiBold, -0.005),
    titleMedium = style(16, 22, FontWeight.Medium),
    titleSmall = style(14, 20, FontWeight.SemiBold),
    bodyLarge = style(16, 22, FontWeight.Normal),
    bodyMedium = style(14, 20, FontWeight.Normal),
    bodySmall = style(12, 17, FontWeight.Normal),
    labelLarge = style(14, 20, FontWeight.SemiBold),
    labelMedium = style(12, 16, FontWeight.Medium),
    labelSmall = style(11, 14, FontWeight.Medium, 0.02),
)

/** Corner radii of the Signal look. */
object CtrlShapes {
    val Card = RoundedCornerShape(22.dp)
    val Hero = RoundedCornerShape(30.dp)
    val Dialog = RoundedCornerShape(30.dp)
    val Sheet = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
    val Control = RoundedCornerShape(14.dp)
    val Button = RoundedCornerShape(percent = 50)
    val Cta = RoundedCornerShape(18.dp)
    val Field = RoundedCornerShape(16.dp)
    val Poster = RoundedCornerShape(14.dp)
    val Badge = RoundedCornerShape(9.dp)
    val Chip = RoundedCornerShape(percent = 50)
    /** Status dots: small squares with slightly rounded corners. */
    val Dot = RoundedCornerShape(percent = 50)
    val Bar = RoundedCornerShape(22.dp)
    val NavItem = RoundedCornerShape(16.dp)
}

private val AppShapes = Shapes(
    extraSmall = CtrlShapes.Badge,
    small = CtrlShapes.Chip,
    medium = CtrlShapes.Control,
    large = CtrlShapes.Card,
    extraLarge = CtrlShapes.Dialog,
)

/** Horizontal page margin used everywhere. */
val Gutter = 20.dp

/**
 * ArrCtrl's theme: Signal dark or Signal Light, following the phone's dark theme setting. There's no
 * in-app choice; the old theme and wallpaper-colour settings are still read (so nothing breaks) but
 * no longer change anything.
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun ArrCtrlTheme(choice: ThemeChoice = ThemeChoice.SYSTEM, dynamic: Boolean = false, content: @Composable () -> Unit) {
    val pulseContext = androidx.compose.ui.platform.LocalContext.current
    androidx.compose.runtime.remember(pulseContext.resources.configuration) { PulseAccent.load(pulseContext); 0 }
    val dark = isSystemInDarkTheme()
    val palette = if (dark) CtrlColors.Dark else CtrlColors.Light
    CompositionLocalProvider(LocalCtrlColors provides palette) {
        MaterialTheme(colorScheme = if (dark) Dark else Light, typography = AppTypography, shapes = AppShapes, content = { NoKeyboardLearning(content) })
    }
}

/** Ctrl Tonal: a palette with its backgrounds, text, accent text and controls taken from [t]. */
private fun CtrlPalette.withTonal(t: Tonal) = copy(
    accentText = t.primary,
    background = t.background,
    surface = t.surface,
    raised = t.raised,
    divider = t.raised,
    text = t.text,
    muted = t.muted,
    track = t.raised,
    switchOffKnob = t.muted,
    pinEmpty = t.highest,
)

/**
 * Asks the keyboard not to learn from anything typed in the app (EditorInfo's "no personalised learning" flag on
 * every text field): what you type here don't come back later as suggestions in
 * other apps and aren't synced by the keyboard's maker. Words the keyboard already knows are still suggested.
 * It is a request: a keyboard can ignore it.
 */
@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
@Composable
private fun NoKeyboardLearning(content: @Composable () -> Unit) {
    androidx.compose.ui.platform.InterceptPlatformTextInput(
        interceptor = { request, next ->
            next.startInputMethod(
                androidx.compose.ui.platform.PlatformTextInputMethodRequest { info ->
                    request.createInputConnection(info).also {
                        info.imeOptions = info.imeOptions or android.view.inputmethod.EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING
                    }
                },
            )
        },
        content = content,
    )
}
