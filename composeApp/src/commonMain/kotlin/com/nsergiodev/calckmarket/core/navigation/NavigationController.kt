package com.nsergiodev.calckmarket.core.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.nsergiodev.calckmarket.features.addproduct.presentation.screen.AddProductScreen
import com.nsergiodev.calckmarket.features.detail.presentation.screen.PurchaseDetailScreen
import com.nsergiodev.calckmarket.features.home.presentation.screen.HomeScreen
import com.nsergiodev.calckmarket.features.templates.presentation.screen.TemplateEditorScreen
import com.nsergiodev.calckmarket.features.templates.presentation.screen.TemplatesScreen

@Composable
fun NavigationController() {
    val navController = rememberNavController()
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = currentBackStackEntry?.destination

    val isHome = currentDestination?.hasRoute<Screens.Home>() == true
    val isTemplates = currentDestination?.hasRoute<Screens.Templates>() == true
    val showBottomBar = isHome || isTemplates
    val selectedTab = if (isTemplates) BottomNavTab.TEMPLATES else BottomNavTab.HOME

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = Screens.Home,
            enterTransition = { targetState.destination.screenTransition().enterTransition() },
            exitTransition = { targetState.destination.screenTransition().exitTransition() },
            popEnterTransition = { initialState.destination.screenTransition().popEnterTransition() },
            popExitTransition = { initialState.destination.screenTransition().popExitTransition() }
        ) {
            composable<Screens.Home> {
                HomeScreen(
                    onNavigateToAddProduct = {
                        navController.navigate(Screens.AddProductScreen)
                    },
                    onNavigateToDetail = { buyId ->
                        navController.navigate(Screens.PurchaseDetail(buyId = buyId))
                    }
                )
            }

            composable<Screens.Templates> {
                TemplatesScreen(
                    onNavigateToCreateTemplate = {
                        navController.navigate(Screens.TemplateEditor())
                    },
                    onNavigateToEditTemplate = { templateId ->
                        navController.navigate(Screens.TemplateEditor(templateId = templateId))
                    },
                    onNavigateToAddProduct = {
                        navController.navigate(Screens.AddProductScreen)
                    }
                )
            }

            composable<Screens.TemplateEditor> { backStackEntry ->
                val route = backStackEntry.toRoute<Screens.TemplateEditor>()
                TemplateEditorScreen(
                    templateId = route.templateId,
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }

            composable<Screens.AddProductScreen> {
                AddProductScreen(
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onPurchaseFinished = { buyId ->
                        navController.navigate(Screens.PurchaseDetail(buyId = buyId)) {
                            popUpTo<Screens.Home>()
                        }
                    }
                )
            }

            composable<Screens.PurchaseDetail> { backStackEntry ->
                val route = backStackEntry.toRoute<Screens.PurchaseDetail>()
                PurchaseDetailScreen(
                    buyId = route.buyId,
                    onClose = {
                        navController.popBackStack()
                    },
                    onFinish = {
                        navController.popBackStack(Screens.Home, inclusive = false)
                    }
                )
            }
        }

        FloatingBottomNavBar(
            visible = showBottomBar,
            selectedTab = selectedTab,
            onTabSelected = { tab ->
                val target: Screens = when (tab) {
                    BottomNavTab.HOME -> Screens.Home
                    BottomNavTab.TEMPLATES -> Screens.Templates
                }
                navController.navigate(target) {
                    popUpTo<Screens.Home> {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}