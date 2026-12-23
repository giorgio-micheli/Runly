package io.github.giorgiomicheli.runly.navigation

import android.content.Intent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import io.github.giorgiomicheli.auth.presentation.intro.IntroScreenRoot
import io.github.giorgiomicheli.auth.presentation.login.LoginScreenRoot
import io.github.giorgiomicheli.auth.presentation.register.RegisterScreenRoot
import io.github.giorgiomicheli.run.presentation.active_run.ActiveRunScreenRoot
import io.github.giorgiomicheli.run.presentation.active_run.service.ActiveRunService
import io.github.giorgiomicheli.run.presentation.run_detail.RunDetailScreenRoot
import io.github.giorgiomicheli.runly.MainActivity
import io.github.giorgiomicheli.runly.home.HomeScreen

val durata = 400

/**
 * @param launchIntent the link that the app was launched with. If it contains a valid link then
 * we start from there, otherwise we start from the homeScreen as usual, based on if the user is already logged in or not.
 * @param newIntent a link that arrived when the app was already opened.
 * @param onNewIntentConsumed what to do after the newIntent has been consumed. We reset the variable in the mainActivity to null.
 */
@Composable
fun NavigationRoot(
    modifier: Modifier = Modifier,
    isLoggedIn: Boolean,
    launchIntent: Intent? = null,
    newIntent: Intent? = null,
    onNewIntentConsumed: () -> Unit = {}
    ) {

    val initialStack: List<NavKey> = if (isLoggedIn) {
        deepLinkBackStackOrNull(launchIntent) ?: listOf(AppRoute.Home)
    } else listOf(AppRoute.Intro)

    val backStack = rememberNavBackStack(*initialStack.toTypedArray())

    // Everytime that 'newIntent' changes this LaunchedEffect runs
    LaunchedEffect(newIntent) {
        if (newIntent == null) return@LaunchedEffect
        if (isLoggedIn) {
            deepLinkBackStackOrNull(newIntent)?.let { stack ->
                backStack.mergeWith(stack)
            }
        }
        onNewIntentConsumed()
    }

    NavDisplay(
        backStack = backStack,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        onBack = { backStack.removeLastOrNull() },
        transitionSpec = {
            fadeIn(tween(durata)) togetherWith
                    fadeOut(tween(durata))
        },
        popTransitionSpec = {
            fadeIn(tween(durata)) togetherWith
                    fadeOut(tween(durata))
        },
        predictivePopTransitionSpec = {
            fadeIn(tween(durata)) togetherWith
                    fadeOut(tween(durata))
        },
        entryProvider = entryProvider {
            entry<AppRoute.Intro> {
                IntroScreenRoot(
                    onCreateAccount = {
                        backStack.add(AppRoute.Register)
                        //backStack.printCurrentBackstack()
                    },
                    onSignInClick = {
                        backStack.add(AppRoute.Login)
                        //backStack.printCurrentBackstack()
                    }
                )
            }
            entry<AppRoute.Register> {
                RegisterScreenRoot(
                    onSignInClick = {
                        backStack.removeLastOrNull()
                        backStack.add(AppRoute.Login)
                        //backStack.printCurrentBackstack()
                    },
                    onSuccessfulRegistration = {
                        backStack.clear()
                        backStack.add(AppRoute.Login)
                    },
                    onBackClick = {
                        backStack.removeLastOrNull()
                    }
                )
            }
            entry<AppRoute.Login> {
                LoginScreenRoot(
                    onSignUpClick = {
                        backStack.removeLastOrNull()
                        backStack.add(AppRoute.Register)
                        //backStack.printCurrentBackstack()
                    },
                    onLoginSuccessful = {
                        backStack.clear()
                        backStack.add(AppRoute.Home)
                    },
                    onBackClick = {
                        backStack.removeLastOrNull()
                    }
                )
            }
            entry<AppRoute.Home> {
                HomeScreen(
                    onStartRunClick = {
                        backStack.add(AppRoute.ActiveRun)
                    },
                    onRunClick = { runId ->
                        // A quick double tap must not open the detail twice
                        if (backStack.lastOrNull() !is AppRoute.RunDetail) {
                            backStack.add(AppRoute.RunDetail(runId))
                        }
                    },
                    onLogoutClick = {
                        backStack.clear()
                        backStack.add(AppRoute.Intro)
                    }
                )
            }

            entry<AppRoute.ActiveRun> {
                val context = LocalContext.current
                ActiveRunScreenRoot(
                    onServiceToggle = {shouldServiceRun ->
                        if (shouldServiceRun) {
                            context.startService(
                                ActiveRunService.createStartIntent(
                                    context = context,
                                    activityClass = MainActivity::class.java
                                )
                            )
                        } else {
                            /*
                            Here it's a little bit confusing, we still use the startService but
                            we're actually passing an intent that will be interpreted like a stop
                            command.
                             */
                            context.startService(
                                ActiveRunService.createStopIntent(context)
                            )
                        }

                    },
                    onBackClick = {
                        // Removes only this screen, even with a quick double tap
                        backStack.remove(AppRoute.ActiveRun)
                    },
                    onFinish = { runId ->
                        // The detail takes the place of the active run, so back goes to the home
                        backStack.removeLastOrNull()
                        backStack.add(AppRoute.RunDetail(runId))
                    }
                )
            }
            entry<AppRoute.RunDetail> { route ->
                RunDetailScreenRoot(
                    runId = route.runId,
                    onBackClick = {
                        // Removes only this screen, even with a quick double tap
                        backStack.remove(route)
                    }
                )
            }
        }
    )
}