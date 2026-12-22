package com.vknxworks.arrctrl.ui.tabs

import com.vknxworks.arrctrl.ui.nav.ScrollToTopOnReselect
import com.vknxworks.arrctrl.ui.nav.MoreRoute
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import com.vknxworks.arrctrl.ui.components.StatusDot
import com.vknxworks.arrctrl.ui.theme.CtrlColors
import com.vknxworks.arrctrl.ui.theme.CtrlType
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.ManageSearch
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vknxworks.arrctrl.R
import com.vknxworks.arrctrl.container
import com.vknxworks.arrctrl.data.server.Server
import com.vknxworks.arrctrl.data.server.ServiceType
import com.vknxworks.arrctrl.ui.components.Group
import com.vknxworks.arrctrl.ui.components.GroupRow
import com.vknxworks.arrctrl.ui.components.LocalBottomClearance
import com.vknxworks.arrctrl.ui.components.TabTitle
import com.vknxworks.arrctrl.ui.nav.AutobrrRoute
import com.vknxworks.arrctrl.ui.nav.BazarrRoute
import com.vknxworks.arrctrl.ui.nav.CleanuparrRoute
import com.vknxworks.arrctrl.ui.nav.HealthRoute
import com.vknxworks.arrctrl.ui.nav.LocalNavigator
import com.vknxworks.arrctrl.ui.nav.ProwlarrRoute
import com.vknxworks.arrctrl.ui.nav.ServerEditRoute
import com.vknxworks.arrctrl.ui.nav.WantedRoute
import com.vknxworks.arrctrl.ui.nav.MusicRoute
import com.vknxworks.arrctrl.ui.servers.icon

@Composable
private fun savedServers(): List<Server> {
    val list by LocalContext.current.container.servers.servers.collectAsStateWithLifecycle()
    return list
}

/** Prowlarr, Bazarr, autobrr, Cleanuparr and system health. */
@Composable
fun MoreScreen() {
    val nav = LocalNavigator.current
    val servers = savedServers()
    val tools = listOf(
        ServiceType.PROWLARR to ProwlarrRoute,
        ServiceType.BAZARR to BazarrRoute,
        ServiceType.AUTOBRR to AutobrrRoute,
        ServiceType.CLEANUPARR to CleanuparrRoute,
    )
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        TabTitle(stringResource(R.string.tab_more))
        val page = rememberScrollState()
        ScrollToTopOnReselect(MoreRoute, page)
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(page)
                .padding(bottom = 24.dp + LocalBottomClearance.current),
        ) {
            val wantedServers = servers.count { it.type in com.vknxworks.arrctrl.ui.wanted.WANTED_TYPES }
            val lidarrs = servers.count { it.type == ServiceType.LIDARR }
            if (wantedServers > 0) {
                Group(stringResource(R.string.more_library)) {
                    // Music only once a Lidarr server is set up, so the More tab stays as it was without one.
                    if (lidarrs > 0) {
                        GroupRow(
                            stringResource(R.string.music),
                            stringResource(R.string.music_role),
                            Icons.Outlined.LibraryMusic,
                            showChevron = true,
                            onClick = { nav.navigate(MusicRoute) },
                        )
                    }
                    GroupRow(
                        stringResource(R.string.wanted),
                        stringResource(R.string.wanted_role),
                        Icons.Outlined.ManageSearch,
                        showChevron = true,
                        onClick = { nav.navigate(WantedRoute()) },
                    )
                }
            }
            Group(stringResource(R.string.more_tools), footer = stringResource(R.string.more_footer)) {
                tools.forEach { (t, route) ->
                    val count = servers.count { it.type == t }
                    val state = if (count == 0) stringResource(R.string.not_set_up) else stringResource(t.role)
                    GroupRow(
                        stringResource(t.label),
                        state,
                        t.icon,
                        onClick = { if (count == 0) nav.navigate(ServerEditRoute(type = t.id)) else nav.navigate(route) },
                        trailing = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    if (count == 0) stringResource(R.string.more_status_off) else stringResource(R.string.more_status_count, count),
                                    style = CtrlType.Status,
                                    color = if (count == 0) CtrlColors.Stopped else CtrlColors.AccentText,
                                )
                                Spacer(Modifier.width(8.dp))
                                StatusDot(if (count == 0) CtrlColors.Stopped else CtrlColors.AccentText)
                            }
                        },
                    )
                }
            }
            Group {
                GroupRow(
                    stringResource(R.string.system_health),
                    stringResource(R.string.system_health_role),
                    Icons.Outlined.HealthAndSafety,
                    showChevron = true,
                    enabled = servers.isNotEmpty(),
                    onClick = { nav.navigate(HealthRoute) },
                )
                GroupRow(
                    stringResource(R.string.prof_title),
                    stringResource(R.string.prof_role),
                    Icons.Outlined.Tune,
                    showChevron = true,
                    enabled = servers.any { it.type in com.vknxworks.arrctrl.data.api.ArrProfilesApi.TYPES },
                    onClick = { nav.navigate(com.vknxworks.arrctrl.ui.nav.ProfilesRoute) },
                )
                GroupRow(
                    stringResource(R.string.stats_title),
                    stringResource(R.string.stats_role),
                    Icons.Outlined.BarChart,
                    showChevron = true,
                    enabled = servers.isNotEmpty(),
                    onClick = { nav.navigate(com.vknxworks.arrctrl.ui.nav.StatsRoute) },
                )
                GroupRow(
                    stringResource(R.string.maint_title),
                    stringResource(R.string.maint_role),
                    Icons.Outlined.Build,
                    showChevron = true,
                    enabled = servers.any { it.type in com.vknxworks.arrctrl.data.api.ArrSystemApi.TYPES },
                    onClick = { nav.navigate(com.vknxworks.arrctrl.ui.nav.MaintenanceRoute) },
                )
            }
        }
    }
}
