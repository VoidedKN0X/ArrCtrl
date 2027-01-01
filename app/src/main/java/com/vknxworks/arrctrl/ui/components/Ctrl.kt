package com.vknxworks.arrctrl.ui.components
import androidx.compose.material3.rememberModalBottomSheetState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import androidx.compose.foundation.onFocusedBoundsChanged
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onPlaced
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.window.DialogWindowProvider
import androidx.compose.ui.platform.LocalView
import androidx.compose.runtime.SideEffect
import android.view.WindowManager
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.LocalContentColor
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.vknxworks.arrctrl.ui.theme.islandToggle
import com.vknxworks.arrctrl.ui.theme.islandTrack
import com.vknxworks.arrctrl.ui.theme.islandBar
import com.vknxworks.arrctrl.ui.theme.islandInset
import com.vknxworks.arrctrl.ui.theme.glass

import androidx.compose.ui.draw.shadow
import com.vknxworks.arrctrl.ui.theme.PulseColors
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vknxworks.arrctrl.R
import com.vknxworks.arrctrl.container
import com.vknxworks.arrctrl.data.net.TestResult
import com.vknxworks.arrctrl.data.server.ServerStatus
import com.vknxworks.arrctrl.ui.nav.LocalNavigator
import com.vknxworks.arrctrl.ui.nav.YouRoute
import com.vknxworks.arrctrl.ui.theme.CtrlColors
import com.vknxworks.arrctrl.ui.theme.LocalCtrlColors
import com.vknxworks.arrctrl.ui.theme.CtrlShapes
import com.vknxworks.arrctrl.ui.theme.CtrlType
import com.vknxworks.arrctrl.ui.theme.Gutter

// Ctrl / Signal building blocks, shared by every screen.

// ---------- Top bars ----------

/** "ARR/CTRL", with the slash in the accent colour. */
@Composable
fun CtrlWordmark(modifier: Modifier = Modifier) {
    androidx.compose.material3.Text(androidx.compose.ui.res.stringResource(R.string.app_name), modifier = modifier, style = androidx.compose.material3.MaterialTheme.typography.titleSmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
}

/** A 44dp square control in the top bar style: surface fill, hairline border, 14dp corners. */
@Composable
fun CtrlSquareButton(
    onClick: () -> Unit,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    container: Color = CtrlColors.Surface,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier
            .size(size)
            .clip(CtrlShapes.Control)
            .background(container)
            .border(1.dp, CtrlColors.ControlBorder, CtrlShapes.Control)
            .clickable(role = Role.Button, onClickLabel = contentDescription, onClick = onClick),
        contentAlignment = Alignment.Center,
        content = content,
    )
}

/** Back button for pushed screens. */
@Composable
fun CtrlBackButton(modifier: Modifier = Modifier, container: Color = CtrlColors.Surface) {
    val nav = LocalNavigator.current
    val label = stringResource(R.string.back)
    CtrlSquareButton(onClick = nav::back, contentDescription = label, modifier = modifier, container = container) {
        Icon(Icons.AutoMirrored.Outlined.ArrowBack, label, Modifier.size(20.dp), tint = CtrlColors.Text)
    }
}

/**
 * The profile picture, top right on every main screen. Tapping it opens the You page with servers,
 * settings and About (there is no settings tab). A small accent square shows once a server answered.
 */
@Composable
fun CtrlAvatar(modifier: Modifier = Modifier) {
    val nav = LocalNavigator.current
    val status by LocalContext.current.container.status.state.collectAsStateWithLifecycle()
    val connected = status.values.any { it is ServerStatus.Check.Done && it.result is TestResult.Ok }
    val label = stringResource(R.string.you_title)
    Box(modifier.size(44.dp)) {
        CtrlSquareButton(onClick = { nav.navigate(YouRoute) }, contentDescription = label) {
            Icon(Icons.Outlined.Person, label, Modifier.size(22.dp), tint = CtrlColors.Text)
        }
        if (connected) {
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .offset(3.dp, 3.dp)
                    .size(10.dp)
                    .clip(CtrlShapes.Dot)
                    .background(CtrlColors.Background)
                    .padding(2.dp)
                    .clip(CtrlShapes.Dot)
                    .background(CtrlColors.Accent),
            )
        }
    }
}

/** Main-screen top bar: wordmark on the left, [actions] and the profile picture on the right. */
@Composable
fun CtrlTopBar(modifier: Modifier = Modifier, actions: @Composable RowScope.() -> Unit = {}) {
    Row(
        modifier.fillMaxWidth().padding(start = Gutter, end = Gutter, top = 12.dp, bottom = 4.dp).heightIn(min = 44.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CtrlWordmark()
        Spacer(Modifier.weight(1f))
        Row(verticalAlignment = Alignment.CenterVertically, content = actions)
        Spacer(Modifier.width(6.dp))
        CtrlAvatar()
    }
}

/** Top bar for pushed screens: square back button and a title in the system font. */
@Composable
fun CtrlDetailTopBar(
    title: String,
    modifier: Modifier = Modifier,
    showBack: Boolean = true,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier.fillMaxWidth().statusBarsPadding().padding(start = Gutter, end = 12.dp, top = 10.dp, bottom = 10.dp).heightIn(min = 44.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showBack) {
            CtrlBackButton()
            Spacer(Modifier.width(14.dp))
        }
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            maxLines = textLines(1),
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Row(verticalAlignment = Alignment.CenterVertically, content = actions)
    }
}

// ---------- Labels, dots, cards ----------

/** Mono, upper-case section label in the muted colour. */
@Composable
fun CtrlLabel(text: String, modifier: Modifier = Modifier, color: Color = CtrlColors.Muted, style: TextStyle = CtrlType.Label) {
    Text(text, style = style, color = color, maxLines = textLines(1), overflow = TextOverflow.Ellipsis, modifier = modifier)
}

/** 8dp square status dot. */
@Composable
fun StatusDot(color: Color, modifier: Modifier = Modifier, size: Dp = 8.dp) {
    Box(modifier.size(size).clip(CtrlShapes.Dot).background(color))
}

/** Secondary card: surface, hairline border, 22dp corners. */
@Composable
fun CtrlCard(
    modifier: Modifier = Modifier,
    padding: PaddingValues = PaddingValues(vertical = 16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier
            .glass()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(padding).islandInset(padding),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        content = content,
    )
}

/** The one most important thing on a screen: accent fill with dark content, 26dp corners. */
@Composable
fun CtrlHeroCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier.padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content,
    )
}

/** A 1dp divider along the top of a list row. */
@Composable
fun Modifier.topDivider(color: Color = CtrlColors.Divider): Modifier = drawBehind {
    drawLine(color, Offset(0f, 0.5f), Offset(size.width, 0.5f), strokeWidth = 1.dp.toPx())
}

/** 6dp progress bar with square-ish ends: light fill by default, accent for the main metric. */
@Composable
fun CtrlProgressBar(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    color: Color = CtrlColors.Text,
    trackColor: Color = CtrlColors.Track,
    height: Dp = 6.dp,
) {
    val p = progress().coerceIn(0f, 1f)
    Box(modifier.fillMaxWidth().height(height).clip(CtrlShapes.Dot).background(trackColor)) {
        if (p > 0f) Box(Modifier.fillMaxWidth(p).fillMaxHeight().clip(CtrlShapes.Dot).background(color))
    }
}

// ---------- Controls ----------

/** Rounded-rect switch, 52x32dp. Accent track when on, grey when off. */
@Composable
fun CtrlSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    // In light mode the darker accent: a white knob on the pale one is hard to see.
    val on = if (LocalCtrlColors.current.isDark) CtrlColors.Accent else CtrlColors.AccentText
    val track by animateColorAsState(if (checked) on else CtrlColors.SwitchOff, label = "switch-track")
    val knob by animateColorAsState(if (checked) Color.White else CtrlColors.SwitchOffKnob, label = "switch-knob")
    val x by animateDpAsState(if (checked) 20.dp else 0.dp, animationSpec = androidx.compose.animation.core.spring(dampingRatio = 0.6f, stiffness = androidx.compose.animation.core.Spring.StiffnessMedium), label = "switch-x")
    val toggle = if (onCheckedChange != null) {
        Modifier.toggleable(
            value = checked,
            enabled = enabled,
            role = Role.Switch,
            interactionSource = remember { MutableInteractionSource() },
            indication = ripple(bounded = true),
            onValueChange = islandToggle(onCheckedChange),
        )
    } else {
        Modifier
    }
    Box(
        modifier
            .size(52.dp, 32.dp)
            .alpha(if (enabled) 1f else 0.4f)
            .clip(RoundedCorner10)
            .islandTrack(checked, track)
            .then(toggle)
            .padding(4.dp),
    ) {
        Box(Modifier.offset(x = x).size(24.dp).clip(RoundedCorner7).background(knob))
    }
}

private val RoundedCorner10 = androidx.compose.foundation.shape.RoundedCornerShape(10.dp)
private val RoundedCorner7 = androidx.compose.foundation.shape.RoundedCornerShape(7.dp)

/** Main call to action: accent fill, dark text, 56dp tall, 18dp corners. */
@Composable
fun CtrlPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = CtrlShapes.Cta,
        colors = ButtonDefaults.buttonColors(containerColor = PulseColors.Strong, contentColor = PulseColors.OnStrong),
        modifier = modifier.heightIn(min = 56.dp),
    ) {
        if (icon != null) {
            Icon(icon, null, Modifier.size(18.dp))
            Spacer(Modifier.width(10.dp))
        }
        Text(text, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold))
    }
}

/** Accent-filled colours for a Material [Button] (dark content on the accent, in both modes). */
@Composable
fun ctrlPrimaryButtonColors(): androidx.compose.material3.ButtonColors =
    ButtonDefaults.buttonColors(containerColor = CtrlColors.Accent, contentColor = CtrlColors.OnAccent)

/** Secondary button: surface fill with a hairline border. */
@Composable
fun CtrlSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = CtrlShapes.Button,
        colors = ButtonDefaults.outlinedButtonColors(containerColor = CtrlColors.Surface, contentColor = CtrlColors.Text),
        border = androidx.compose.foundation.BorderStroke(1.dp, CtrlColors.ControlBorder),
        modifier = modifier.heightIn(min = 48.dp),
    ) {
        if (icon != null) {
            Icon(icon, null, Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text)
    }
}

/** Text field: surface fill, hairline border, 16dp corners, accent border and cursor when focused. */
@Composable
fun CtrlTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = MaterialTheme.typography.bodyLarge,
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
    isError: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled,
        readOnly = readOnly,
        textStyle = textStyle,
        label = label,
        placeholder = placeholder,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        supportingText = supportingText,
        isError = isError,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = singleLine,
        maxLines = maxLines,
        minLines = minLines,
        shape = CtrlShapes.Field,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = CtrlColors.Surface,
            unfocusedContainerColor = CtrlColors.Surface,
            disabledContainerColor = CtrlColors.Surface,
            errorContainerColor = CtrlColors.Surface,
            focusedBorderColor = CtrlColors.AccentText,
            unfocusedBorderColor = CtrlColors.ControlBorder,
            disabledBorderColor = CtrlColors.CardBorder,
            cursorColor = CtrlColors.AccentText,
            focusedLabelColor = CtrlColors.AccentText,
            unfocusedLabelColor = CtrlColors.Muted,
            focusedLeadingIconColor = CtrlColors.Text,
            unfocusedLeadingIconColor = CtrlColors.Muted,
            focusedTrailingIconColor = CtrlColors.Text,
            unfocusedTrailingIconColor = CtrlColors.Muted,
            focusedPlaceholderColor = CtrlColors.Muted,
            unfocusedPlaceholderColor = CtrlColors.Muted,
        ),
    )
}

// ---------- Dialogs and sheets ----------

/**
 * Alert dialog: surface fill, 26dp corners, hairline border. [shielded] for destructive and security
 * confirmations: no other app's floating window over it while it shows (see [shield]).
 */
@Composable
fun CtrlAlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: @Composable (() -> Unit)? = null,
    icon: @Composable (() -> Unit)? = null,
    title: @Composable (() -> Unit)? = null,
    text: @Composable (() -> Unit)? = null,
    shielded: Boolean = false,
) {
    // In a low window (a phone on its side) or with large text, title and text scroll together: the title alone left no room for the text, or the text's end was out of reach.
    val low = text != null && with(LocalDensity.current) { fontScale >= 1.3f || LocalWindowInfo.current.containerSize.height.toDp() < 480.dp }
    // On its side with the keyboard open there is room for the field or for the buttons, not for both: the buttons then come after the field.
    var keysOpen by remember { mutableStateOf(false) }
    val tight = keysOpen && text != null && with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() < 480.dp }
    val buttons = @Composable {
        // Under each other when they don't fit beside each other. Material's own row lets a button of two lines touch the next.
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End), itemVerticalAlignment = Alignment.CenterVertically) {
            dismissButton?.invoke()
            confirmButton()
        }
    }
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            if (shielded) ShieldDialogWindow()
            KeyboardRoom { keysOpen = it }
            if (!tight) buttons()
        },
        modifier = (if (low) modifier.padding(horizontal = 16.dp) else modifier).border(1.dp, CtrlColors.CardBorder, CtrlShapes.Dialog),
        // Wider on a low screen: more of the text is in sight, and a button's words stay together.
        properties = DialogProperties(usePlatformDefaultWidth = !low),
        icon = icon,
        title = title.takeUnless { low },
        text = text?.let { { AllScrolls(title.takeIf { low }, it, scrolls = low, if (tight) buttons else null) } },
        shape = CtrlShapes.Dialog,
        containerColor = CtrlColors.Surface,
        iconContentColor = CtrlColors.AccentText,
        titleContentColor = CtrlColors.Text,
        textContentColor = CtrlColors.Muted,
        tonalElevation = 0.dp,
    )
}

/**
 * With the keyboard open, a question keeps to the room above it: Android only moved it up as far as the field, and the
 * buttons stayed behind the keyboard. Android works out the place of a small window again only when it's asked to.
 */
@Composable
private fun KeyboardRoom(onChange: (Boolean) -> Unit) {
    val view = LocalView.current
    val window = (view.parent as? DialogWindowProvider)?.window ?: return
    @Suppress("DEPRECATION")
    SideEffect { window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE) }
    DisposableEffect(window) {
        var open = false
        ViewCompat.setOnApplyWindowInsetsListener(window.decorView) { v, insets ->
            val now = insets.isVisible(WindowInsetsCompat.Type.ime())
            if (now != open) {
                open = now
                onChange(now)
                v.post { if (v.isAttachedToWindow) window.attributes = window.attributes }
            }
            ViewCompat.onApplyWindowInsets(v, insets)
        }
        onDispose { ViewCompat.setOnApplyWindowInsetsListener(window.decorView, null) }
    }
}

/** Title, text and, on its side with the keyboard open, the buttons in one scrolling part. The text keeps its place here in every case: moved elsewhere, its field would lose the focus. */
@Composable
private fun AllScrolls(title: (@Composable () -> Unit)?, text: (@Composable () -> Unit)?, scrolls: Boolean, buttons: (@Composable () -> Unit)?) {
    val scroll = rememberScrollState()
    val tight = buttons != null
    val density = LocalDensity.current
    val view = LocalView.current
    val frame = remember { android.graphics.Rect() }
    var inside by remember { mutableStateOf<LayoutCoordinates?>(null) }
    // Where the field with the focus stands in the scrolling part, from its top.
    var field by remember { mutableStateOf<IntRange?>(null) }
    LaunchedEffect(tight, field, scroll.viewportSize) {
        val f = field ?: return@LaunchedEffect
        if (!tight) return@LaunchedEffect
        val margin = with(density) { 8.dp.roundToPx() }
        val room = scroll.viewportSize
        // Android moves the field itself as the keyboard comes up, not always far enough, and that ends a movement of this one:
        // it looks each time things have come to rest, until the field was in sight twice.
        var seen = 0
        while (seen < 2) {
            delay(120)
            snapshotFlow { scroll.isScrollInProgress }.first { !it }
            val top = f.first - margin
            val end = f.last + margin
            val to = when {
                end - top > room -> scroll.value.coerceIn(top, end - room)
                top < scroll.value -> top
                end - room > scroll.value -> end - room
                else -> scroll.value
            }.coerceIn(0, scroll.maxValue)
            if (to == scroll.value) seen++ else {
                seen = 0
                try { scroll.animateScrollTo(to) } catch (e: CancellationException) { currentCoroutineContext().ensureActive() }
            }
        }
    }
    Column(
        // Android measures a small window twice, first as if there were no keyboard: then everything fits, and what was scrolled jumped back to the top.
        // So this never takes more than the part of the window above the keyboard leaves (24 dp above, and 24 dp each under the text and at the end).
        // Without buttons under the text, the 24 dp there are the field's.
        (if (tight) Modifier.layout { m, c ->
            val gap = 24.dp.roundToPx()
            view.getWindowVisibleDisplayFrame(frame)
            val most = minOf(c.maxHeight, frame.height() - 3 * gap).coerceAtLeast(gap)
            val p = m.measure(c.copy(minHeight = 0, maxHeight = most + gap))
            layout(p.width, minOf(p.height, most)) { p.place(0, 0) }
        } else Modifier)
            .onFocusedBoundsChanged { at ->
                val here = inside
                field = if (at == null || here == null || !at.isAttached || !here.isAttached) null else here.localPositionOf(at, Offset.Zero).y.toInt().let { it..(it + at.size.height) }
            }
            .then(if (scrolls) Modifier.verticalScroll(scroll) else Modifier)
            .onPlaced { inside = it },
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        title?.let { CompositionLocalProvider(LocalContentColor provides CtrlColors.Text) { ProvideTextStyle(MaterialTheme.typography.headlineSmall, it) } }
        // A part of the text that scrolls by itself needs a limit here. A list longer than this one scrolls by itself.
        Box(if (scrolls) Modifier.heightIn(max = 4000.dp) else Modifier) { text?.invoke() }
        buttons?.let { Box(Modifier.align(Alignment.End)) { it() } }
    }
}

/** Bottom sheet: surface fill and 26dp top corners, no outline (the scrim separates it; a border modifier would be drawn before the sheet's own offset, in the wrong place). */
@Composable
fun CtrlSheet(
    onDismissRequest: () -> Unit,
    // Opened to its full height at once: a panel with fields. Half open, its lower part stays behind the keyboard.
    whole: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    ModalBottomSheet(
        modifier = panelTop(),
        onDismissRequest = onDismissRequest,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = whole),
        containerColor = CtrlColors.Surface,
        shape = CtrlShapes.Sheet,
        tonalElevation = 0.dp,
    ) {
        SheetBars()
        content()
    }
}

/** A sheet is a window of its own, and Material sets the colour of its status bar letters only once: they follow a change between light and dark here. */
@Composable
internal fun SheetBars() {
    val view = androidx.compose.ui.platform.LocalView.current
    val dark = com.vknxworks.arrctrl.ui.theme.LocalCtrlColors.current.isDark
    androidx.compose.runtime.SideEffect {
        (view.parent as? androidx.compose.ui.window.DialogWindowProvider)?.window?.let { w ->
            androidx.core.view.WindowCompat.getInsetsController(w, view).run { isAppearanceLightStatusBars = !dark; isAppearanceLightNavigationBars = !dark }
        }
    }
}

// ---------- Bottom navigation ----------

data class TabItem(val label: String, val icon: ImageVector)

/**
 * Floating bottom bar: 64dp tall, 22dp corners, near-opaque surface with a hairline border. The selected
 * tab is an accent-filled rounded rect with its icon and label; the others are icons only.
 */
@Composable
fun CtrlBottomBar(
    items: List<TabItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    // Pulse: a floating pill only as wide as its tabs, centred, translucent, with a soft shadow.
    Box(modifier.fillMaxWidth().padding(horizontal = 20.dp), contentAlignment = Alignment.Center) {
        Row(
            Modifier
                .shadow(24.dp, RoundedCornerShape(percent = 50), ambientColor = Color.Black.copy(alpha = 0.4f), spotColor = Color.Black.copy(alpha = 0.4f))
                .height(60.dp)
                .clip(RoundedCornerShape(percent = 50))
                .islandBar()
                .padding(horizontal = 6.dp)
                .selectableGroup(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            items.forEachIndexed { i, item ->
                val selected = i == selectedIndex
                val bg by animateColorAsState(if (selected) PulseColors.TabFill else Color.Transparent, label = "tab-bg")
                val fg by animateColorAsState(if (selected) PulseColors.TabInk else CtrlColors.Muted, label = "tab-fg")
                Row(
                    // The selected tab's label gives way first (big fonts, display size, long translations): the
                    // other tabs keep their 48 dp and are never squeezed out of the bar.
                    (if (selected) Modifier.weight(1f, fill = false) else Modifier)
                        .height(48.dp)
                        .then(if (selected) Modifier else Modifier.width(48.dp))
                        .clip(CtrlShapes.NavItem)
                        .background(bg)
                        .selectable(
                            selected = selected,
                            onClick = {
                                if (!selected) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelect(i)
                            },
                            role = Role.Tab,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = true),
                        )
                        .padding(horizontal = if (selected) 16.dp else 0.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(item.icon, contentDescription = if (selected) null else item.label, tint = fg, modifier = Modifier.size(20.dp))
                    if (selected) TabLabel(item.label, MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp), fg)
                }
            }
        }
    }
}

// ---------- Filter chips ----------

/** Filter chip: 10dp corners, accent fill when selected, hairline border otherwise. */
@Composable
fun CtrlFilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
) {
    androidx.compose.material3.FilterChip(
        selected = selected,
        onClick = onClick,
        label = label,
        modifier = modifier,
        enabled = enabled,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        shape = RoundedCornerShape(percent = 50),
        colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
            containerColor = CtrlColors.Surface,
            labelColor = CtrlColors.Muted,
            iconColor = CtrlColors.Muted,
            selectedContainerColor = PulseColors.Strong,
            selectedLabelColor = PulseColors.OnStrong,
            selectedLeadingIconColor = PulseColors.OnStrong,
            selectedTrailingIconColor = PulseColors.OnStrong,
        ),
        border = androidx.compose.material3.FilterChipDefaults.filterChipBorder(
            enabled = enabled,
            selected = selected,
            borderColor = CtrlColors.ControlBorder,
            selectedBorderColor = PulseColors.Strong,
        ),
    )
}

/** Segmented buttons in Signal colours: accent fill on the selected segment. */
@Composable
fun ctrlSegmentedColors(): androidx.compose.material3.SegmentedButtonColors = androidx.compose.material3.SegmentedButtonDefaults.colors(
    activeContainerColor = CtrlColors.Accent,
    activeContentColor = CtrlColors.OnAccent,
    activeBorderColor = CtrlColors.Accent,
    inactiveContainerColor = CtrlColors.Surface,
    inactiveContentColor = CtrlColors.Muted,
    inactiveBorderColor = CtrlColors.ControlBorder,
)

// ---------- Popup menus ----------

private val MenuShape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)

/**
 * Popup menu in Signal style: flat surface, 16dp corners, 1dp card border and no shadow or tonal tint
 * (Material's shadow is drawn inside the popup window and shows as a grey box).
 */
@Composable
fun CtrlDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    offset: androidx.compose.ui.unit.DpOffset = androidx.compose.ui.unit.DpOffset(0.dp, 0.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    androidx.compose.material3.DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        offset = offset,
        shape = MenuShape,
        containerColor = CtrlColors.Surface,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, CtrlColors.CardBorder),
        content = content,
    )
}

/** The exposed (anchored to a field) variant of [CtrlDropdownMenu], with the same look. */
@Composable
fun androidx.compose.material3.ExposedDropdownMenuBoxScope.CtrlExposedDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    ExposedDropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        shape = MenuShape,
        containerColor = CtrlColors.Surface,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, CtrlColors.CardBorder),
        content = content,
    )
}

/** Menu item colours from the current palette; [destructive] items use the error colour. */
@Composable
fun ctrlMenuItemColors(destructive: Boolean = false): androidx.compose.material3.MenuItemColors =
    androidx.compose.material3.MenuDefaults.itemColors(
        textColor = if (destructive) CtrlColors.Error else CtrlColors.Text,
        leadingIconColor = if (destructive) CtrlColors.Error else CtrlColors.Muted,
        trailingIconColor = CtrlColors.Muted,
        disabledTextColor = CtrlColors.Stopped,
        disabledLeadingIconColor = CtrlColors.Stopped,
        disabledTrailingIconColor = CtrlColors.Stopped,
    )

/** A row in a [CtrlDropdownMenu]. */
@Composable
fun CtrlDropdownMenuItem(
    text: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    enabled: Boolean = true,
    destructive: Boolean = false,
) {
    androidx.compose.material3.DropdownMenuItem(
        text = text,
        onClick = onClick,
        modifier = modifier,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        enabled = enabled,
        colors = ctrlMenuItemColors(destructive),
    )
}

/**
 * The selected tab's name next to its icon, only when it fits whole in the room the bar has left (large text,
 * display size, long translations): a cut-off "Cal…" helps nobody, and the other tabs keep their 48 dp. Decided on
 * every layout, so it comes back as soon as there's room again. TalkBack hears the name either way.
 */
@Composable
private fun TabLabel(label: String, style: androidx.compose.ui.text.TextStyle, color: Color) {
    val measurer = androidx.compose.ui.text.rememberTextMeasurer()
    androidx.compose.foundation.layout.BoxWithConstraints {
        val gap = with(androidx.compose.ui.platform.LocalDensity.current) { 8.dp.roundToPx() }
        val width = measurer.measure(label, style, maxLines = 1, softWrap = false).size.width
        if (gap + width <= constraints.maxWidth) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Spacer(Modifier.width(8.dp))
                Text(label, style = style, color = color, maxLines = 1, softWrap = false)
            }
        } else {
            Box(Modifier.semantics { contentDescription = label })
        }
    }
}
