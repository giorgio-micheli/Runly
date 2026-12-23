@file:OptIn(ExperimentalMaterial3Api::class)

package io.github.giorgiomicheli.runly.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.giorgiomicheli.analytics.presentation.AnalyticsDashboardScreenRoot
import io.github.giorgiomicheli.core.presentation.designsystem.LogoIcon
import io.github.giorgiomicheli.core.presentation.designsystem.LogoutIcon
import io.github.giorgiomicheli.core.presentation.designsystem.Spacing
import io.github.giorgiomicheli.core.presentation.designsystem.components.RunlyFloatingBottomBar
import io.github.giorgiomicheli.core.presentation.designsystem.components.RunlyScaffold
import io.github.giorgiomicheli.core.presentation.designsystem.components.RunlyToolbar
import io.github.giorgiomicheli.core.presentation.designsystem.components.Tab
import io.github.giorgiomicheli.core.presentation.designsystem.components.util.DropDownItem
import io.github.giorgiomicheli.core.presentation.ui.R
import io.github.giorgiomicheli.run.presentation.run_overview.RunOverviewScreenRoot
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

// TODO: replace with the user's real initials when the profile screen is added
private const val PLACEHOLDER_INITIALS = "GM"

private const val TAB_SLIDE_MILLIS = 350

/*
    Contains the screens that share the top bar and the bottom bar
 */
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = koinViewModel(),
    onStartRunClick: () -> Unit,
    onRunClick: (runId: String) -> Unit,
    onLogoutClick: () -> Unit
) {
    var currentTab by rememberSaveable { mutableStateOf(Tab.Runs) }
    val tabStateHolder = rememberSaveableStateHolder()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    // From Analytics, the system back goes to the runs instead of closing the app
    BackHandler(enabled = currentTab == Tab.Analytics) {
        currentTab = Tab.Runs
    }

    // The top bar may be hidden by the scroll of the previous tab, so we show it again
    LaunchedEffect(currentTab) {
        scrollBehavior.state.heightOffset = 0f
        scrollBehavior.state.contentOffset = 0f
    }

    // Without runs the screen doesn't scroll, so the user couldn't bring back a hidden top bar
    val scope = rememberCoroutineScope()
    val showTopBar: () -> Unit = {
        scope.launch {
            scrollBehavior.state.contentOffset = 0f
            animate(
                initialValue = scrollBehavior.state.heightOffset,
                targetValue = 0f
            ) { value, _ ->
                scrollBehavior.state.heightOffset = value
            }
        }
    }

    RunlyScaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topAppBar = {
            RunlyToolbar(
                showBackButton = false,
                title = stringResource(id = R.string.runly),
                scrollBehavior = scrollBehavior,
                modifier = Modifier.padding(end = Spacing.space2),
                avatarInitials = PLACEHOLDER_INITIALS,
                menuItems = listOf(
                    DropDownItem(
                        icon = LogoutIcon,
                        title = stringResource(id = R.string.logout)
                    )
                ),
                onMenuItemClick = {
                    viewModel.logout()
                    onLogoutClick()
                },
                startContent = {
                    Icon(
                        modifier = Modifier.size(36.dp),
                        imageVector = LogoIcon,
                        contentDescription = null,
                        tint = Color.Unspecified // keeps the original colors of the logo
                    )
                }
            )
        },
        bottomBar = {
            RunlyFloatingBottomBar(
                selected = currentTab,
                onSelect = { currentTab = it },
                onStartRun = onStartRunClick
            )
        }
    ) { padding ->
        // The content scrolls behind the bars, so every screen adds this padding inside its scroll
        AnimatedContent(
            targetState = currentTab,
            transitionSpec = { tabTransition(isForward = targetState.ordinal > initialState.ordinal) },
            label = "tabTransition"
        ) { tab ->
            // Keeps the scroll position of a tab while the other one is visible
            tabStateHolder.SaveableStateProvider(tab) {
                when (tab) {
                    Tab.Runs -> RunOverviewScreenRoot(
                        contentPadding = padding,
                        onRunClick = onRunClick,
                        onRunsEmpty = showTopBar
                    )
                    Tab.Analytics -> AnalyticsDashboardScreenRoot(contentPadding = padding)
                }
            }
        }
    }
}

/*
    The tabs move side by side like two pages, in the same direction as the bottom bar. Without a fade
    they never overlap and the black background is never visible.
 */
private fun tabTransition(isForward: Boolean): ContentTransform {
    val direction = if (isForward) 1 else -1

    return slideInHorizontally(tween(TAB_SLIDE_MILLIS)) { width -> direction * width } togetherWith
            slideOutHorizontally(tween(TAB_SLIDE_MILLIS)) { width -> -direction * width }
}
