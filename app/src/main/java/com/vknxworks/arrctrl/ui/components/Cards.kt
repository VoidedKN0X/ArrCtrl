package com.vknxworks.arrctrl.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vknxworks.arrctrl.R
import com.vknxworks.arrctrl.container
import com.vknxworks.arrctrl.data.net.TestResult
import com.vknxworks.arrctrl.data.server.Server
import com.vknxworks.arrctrl.ui.nav.LocalNavigator
import com.vknxworks.arrctrl.ui.nav.ServerEditRoute
import com.vknxworks.arrctrl.ui.servers.resultText
import com.vknxworks.arrctrl.ui.theme.CtrlShapes
import com.vknxworks.arrctrl.ui.theme.CtrlType
import com.vknxworks.arrctrl.ui.theme.Gutter

/** Inline card for one server that couldn't be reached; the rest of the screen keeps working. */
@Composable
fun ServerErrorCard(server: Server, result: TestResult, modifier: Modifier = Modifier) {
    CtrlCard(modifier.fillMaxWidth().padding(horizontal = Gutter, vertical = 4.dp), padding = androidx.compose.foundation.layout.PaddingValues(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.CloudOff, null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.error)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(server.name, style = MaterialTheme.typography.titleMedium)
                Text(resultText(result, server.type), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.width(8.dp))
            StatusDot(MaterialTheme.colorScheme.error)
        }
        if (result.refused) {
            val c = LocalContext.current.container
            val nav = LocalNavigator.current
            val refresh = LocalRefresh.current
            FlowRow {
                TextButton(onClick = { nav.navigate(ServerEditRoute(server.id)) }) { Text(stringResource(R.string.sign_in_again)) }
                if (refresh != null) TextButton(onClick = { c.http.signIns.tryAgain(server.id); refresh() }) { Text(stringResource(R.string.retry)) }
            }
        }
    }
}

/** Tiny rounded label (category, tag, quality). */
@Composable
fun Chip(text: String, color: Color = MaterialTheme.colorScheme.surfaceContainerHigh, content: Color = MaterialTheme.colorScheme.onSurfaceVariant) {
    Surface(shape = CtrlShapes.Badge, color = color) {
        // A long word on a narrow poster ("Heruntergeladen", "Téléchargé") gets smaller before it is cut short.
        FitLine(text, CtrlType.Status, content, Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
    }
}

/**
 * One line of text that gets smaller (down to [minScale] of its size) when it doesn't fit the room it has, and only
 * then ends in "…". Shrunk in pixels, because Android enlarges small text more than big text. Measured, so it holds at every text size and in every language.
 */
@Composable
fun FitLine(text: String, style: androidx.compose.ui.text.TextStyle, color: Color, modifier: Modifier = Modifier, minScale: Float = 0.55f) {
    val measurer = androidx.compose.ui.text.rememberTextMeasurer(cacheSize = 4)
    val natural = measurer.measure(text, style, maxLines = 1, softWrap = false).size
    androidx.compose.foundation.layout.BoxWithConstraints(modifier.then(AnswersIntrinsics({ natural.width }, { _ -> natural.height }))) {
        val room = constraints.maxWidth
        val wide = androidx.compose.runtime.remember(text, style, androidx.compose.ui.platform.LocalDensity.current) {
            measurer.measure(text, style, maxLines = 1, softWrap = false).size.width
        }
        val k = if (constraints.hasBoundedWidth && wide > room && wide > 0) (room * 0.98f / wide).coerceIn(minScale, 1f) else 1f
        Text(
            text,
            style = if (k < 1f) with(androidx.compose.ui.platform.LocalDensity.current) { style.copy(fontSize = (style.fontSize.toPx() * k).toSp(), lineHeight = style.lineHeight, letterSpacing = if (style.letterSpacing.isSp) (style.letterSpacing.toPx() * k).toSp() else style.letterSpacing) } else style,
            color = color, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * A short label of up to [maxLines] lines whose words stay whole: when the longest word is wider than the room, the
 * whole label gets smaller (down to [minScale]) instead of breaking "Aktualisier-en" in the middle.
 */
@Composable
fun FitWords(text: String, style: androidx.compose.ui.text.TextStyle, color: Color, modifier: Modifier = Modifier, textAlign: androidx.compose.ui.text.style.TextAlign? = null, maxLines: Int = 2, minScale: Float = 0.6f) {
    val measurer = androidx.compose.ui.text.rememberTextMeasurer(cacheSize = 8)
    val density = androidx.compose.ui.platform.LocalDensity.current
    // (the space between the letters too, or the last letter still falls to the next line)
    val at = { k: Float -> if (k >= 1f) style else with(density) { style.copy(fontSize = (style.fontSize.toPx() * k).toSp(), letterSpacing = if (style.letterSpacing.isSp) (style.letterSpacing.toPx() * k).toSp() else style.letterSpacing, lineHeight = if (style.lineHeight.isSp) (style.lineHeight.toPx() * k).toSp() else style.lineHeight) } }
    val laid = { width: Int, k: Float -> measurer.measure(text, at(k), maxLines = maxLines, overflow = TextOverflow.Ellipsis, constraints = androidx.compose.ui.unit.Constraints(maxWidth = width.coerceAtLeast(1))) }
    val scale = { width: Int ->
        val widest = text.split(' ', '\n').filter { it.isNotEmpty() }.maxOfOrNull { measurer.measure(it, style, maxLines = 1, softWrap = false).size.width } ?: 0
        var k = if (widest > width && widest > 0) (width * 0.97f / widest).coerceIn(minScale, 1f) else 1f
        // Whole words, but more lines than there are: smaller still, before the end is cut off.
        while (k > minScale && laid(width, k).hasVisualOverflow) k = (k - 0.05f).coerceAtLeast(minScale)
        k
    }
    androidx.compose.foundation.layout.BoxWithConstraints(modifier.then(AnswersIntrinsics({ measurer.measure(text, style, maxLines = 1, softWrap = false).size.width }, { w -> laid(w, scale(w)).size.height }))) {
        val room = constraints.maxWidth
        val k = androidx.compose.runtime.remember(text, style, density, room, maxLines) { if (constraints.hasBoundedWidth) scale(room) else 1f }
        Text(
            text,
            style = at(k),
            color = color, maxLines = maxLines, overflow = TextOverflow.Ellipsis, textAlign = textAlign,
        )
    }
}

/** The height of the wide picture at the top of a film, series or artist page: 16:9 of the window's width, but never more than 45% of its height (a phone on its side). */
@Composable
fun bannerHeight(): androidx.compose.ui.unit.Dp {
    val c = androidx.compose.ui.platform.LocalConfiguration.current
    return minOf(c.screenWidthDp * 9f / 16f, c.screenHeightDp * 0.45f).dp
}

/**
 * Answers "how wide/tall would you like to be?" itself. A layout that looks at its room first (BoxWithConstraints) can't
 * answer that and crashes the app when a parent asks: Material's segmented buttons do.
 */
private class AnswersIntrinsics(val width: () -> Int, val height: (Int) -> Int) : androidx.compose.ui.layout.LayoutModifier {
    override fun androidx.compose.ui.layout.MeasureScope.measure(measurable: androidx.compose.ui.layout.Measurable, constraints: androidx.compose.ui.unit.Constraints): androidx.compose.ui.layout.MeasureResult {
        val p = measurable.measure(constraints)
        return layout(p.width, p.height) { p.place(0, 0) }
    }

    override fun androidx.compose.ui.layout.IntrinsicMeasureScope.minIntrinsicWidth(measurable: androidx.compose.ui.layout.IntrinsicMeasurable, height: Int) = width()
    override fun androidx.compose.ui.layout.IntrinsicMeasureScope.maxIntrinsicWidth(measurable: androidx.compose.ui.layout.IntrinsicMeasurable, height: Int) = width()
    override fun androidx.compose.ui.layout.IntrinsicMeasureScope.minIntrinsicHeight(measurable: androidx.compose.ui.layout.IntrinsicMeasurable, width: Int) = height(width)
    override fun androidx.compose.ui.layout.IntrinsicMeasureScope.maxIntrinsicHeight(measurable: androidx.compose.ui.layout.IntrinsicMeasurable, width: Int) = height(width)
}
