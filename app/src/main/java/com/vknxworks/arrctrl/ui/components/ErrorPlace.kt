package com.vknxworks.arrctrl.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import com.vknxworks.arrctrl.data.net.TestResult
import com.vknxworks.arrctrl.data.server.Server

/**
 * A page that has nothing to show but why: it can be pulled down like a full one. [again] loads it, for Retry, on a page
 * that isn't in a [PullToRefreshBox].
 */
@Composable
fun ServerErrorPage(server: Server, result: TestResult, again: (() -> Unit)? = null) {
    CompositionLocalProvider(LocalRefresh provides (again ?: LocalRefresh.current)) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) { ServerErrorCard(server, result) }
    }
}

/**
 * For an error card that comes in as the first row. A list keeps the row it shows in place, so the card would come in
 * above the part you see. Whoever has scrolled down stays there.
 */
@Composable
fun ErrorInView(shown: Boolean, list: LazyListState) {
    DisposableEffect(shown) {
        if (shown && list.firstVisibleItemIndex == 0 && list.firstVisibleItemScrollOffset == 0) list.requestScrollToItem(0)
        onDispose {}
    }
}

@Composable
fun ErrorInView(shown: Boolean, grid: LazyGridState) {
    DisposableEffect(shown) {
        if (shown && grid.firstVisibleItemIndex == 0 && grid.firstVisibleItemScrollOffset == 0) grid.requestScrollToItem(0)
        onDispose {}
    }
}
