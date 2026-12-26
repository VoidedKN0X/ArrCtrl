package com.vknxworks.arrctrl.ui.components

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.vknxworks.arrctrl.container

/** Loads the page around it again, for the Retry on a [ServerErrorCard]; null where there is nothing to pull down. */
val LocalRefresh = staticCompositionLocalOf<(() -> Unit)?> { null }

/**
 * Material's box, with a pull counting as Retry: a key or password that was refused may then be sent once more. No timer comes through here.
 */
@Composable
fun PullToRefreshBox(isRefreshing: Boolean, onRefresh: () -> Unit, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val signIns = LocalContext.current.container.http.signIns
    val again = {
        signIns.newStart()
        onRefresh()
    }
    androidx.compose.material3.pulltorefresh.PullToRefreshBox(isRefreshing, again, modifier) {
        CompositionLocalProvider(LocalRefresh provides again) { content() }
    }
}
