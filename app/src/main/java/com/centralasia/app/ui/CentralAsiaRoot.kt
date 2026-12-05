package com.centralasia.app.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.centralasia.app.R
import com.centralasia.app.data.model.ServiceCategory
import com.centralasia.app.ui.navigation.InfoDoc
import com.centralasia.app.ui.navigation.Routes
import com.centralasia.app.ui.screens.booking.BookingScreen
import com.centralasia.app.ui.screens.countries.CountriesScreen
import com.centralasia.app.ui.screens.detail.DetailScreen
import com.centralasia.app.ui.screens.favorites.FavoritesScreen
import com.centralasia.app.ui.screens.home.HomeScreen
import com.centralasia.app.ui.screens.info.InfoScreen
import com.centralasia.app.ui.screens.listing.ListingScreen
import com.centralasia.app.ui.screens.login.LoginScreen
import com.centralasia.app.ui.screens.background.BackgroundTasksScreen
import com.centralasia.app.ui.screens.profile.ProfileScreen
import com.centralasia.app.ui.screens.records.RecordsScreen
import com.centralasia.app.ui.screens.search.SearchScreen
import com.centralasia.app.ui.screens.services.ServicesScreen
import com.centralasia.app.ui.theme.BrandColors

private data class Tab(val route: String, val labelRes: Int, val icon: ImageVector, val selectedIcon: ImageVector)

private val tabs = listOf(
    Tab(Routes.HOME, R.string.tab_home, Icons.Outlined.Home, Icons.Filled.Home),
    Tab(Routes.SERVICES, R.string.tab_services, Icons.Outlined.GridView, Icons.Filled.GridView),
    Tab(Routes.FAVORITES, R.string.tab_favorites, Icons.Outlined.FavoriteBorder, Icons.Filled.Favorite),
    Tab(Routes.PROFILE, R.string.tab_profile, Icons.Outlined.Person, Icons.Filled.Person),
)

/** App shell: bottom navigation (4 tabs) + NavHost with every screen. */
@Composable
fun CentralAsiaRoot() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val showBottomBar = tabs.any { it.route == currentDestination?.route }

    Scaffold(
        containerColor = Color.White,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = Color.White, tonalElevation = 0.dp) {
                    tabs.forEach { tab ->
                        val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navController.navigateToTab(tab.route) },
                            icon = { Icon(if (selected) tab.selectedIcon else tab.icon, contentDescription = null) },
                            label = { Text(stringResource(tab.labelRes)) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = BrandColors.Red,
                                selectedTextColor = BrandColors.Red,
                                indicatorColor = Color.Transparent,
                                unselectedIconColor = BrandColors.TextTertiary,
                                unselectedTextColor = BrandColors.TextTertiary,
                            ),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        AppNavHost(
            navController = navController,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
        )
    }
}

@Composable
private fun AppNavHost(navController: NavHostController, modifier: Modifier) {
    val openItem: (String) -> Unit = { navController.navigate(Routes.detail(it)) }
    val openCategory: (ServiceCategory) -> Unit = { navController.navigate(Routes.listing(it)) }
    val openConsult: () -> Unit = { navController.navigate(Routes.booking(category = ServiceCategory.LOCAL)) }
    val back: () -> Unit = { navController.popBackStack() }

    NavHost(navController = navController, startDestination = Routes.HOME, modifier = modifier) {
        // ---------- Tabs ----------
        composable(Routes.HOME) {
            HomeScreen(
                onOpenCategory = openCategory,
                onOpenItem = openItem,
                onOpenSearch = { navController.navigate(Routes.SEARCH) },
                onOpenCountries = { navController.navigate(Routes.COUNTRIES) },
                onConsult = openConsult,
            )
        }
        composable(Routes.SERVICES) {
            ServicesScreen(
                onOpenCategory = openCategory,
                onOpenCountries = { navController.navigate(Routes.COUNTRIES) },
            )
        }
        composable(Routes.FAVORITES) {
            FavoritesScreen(
                onOpenItem = openItem,
                onBrowse = { navController.navigateToTab(Routes.SERVICES) },
            )
        }
        composable(Routes.PROFILE) {
            ProfileScreen(
                onLogin = { navController.navigate(Routes.LOGIN) },
                onOpenRecords = { navController.navigate(Routes.records(it)) },
                onOpenFavorites = { navController.navigateToTab(Routes.FAVORITES) },
                onOpenInfo = { navController.navigate(Routes.info(it)) },
                onOpenBackgroundTasks = { navController.navigate(Routes.BACKGROUND_TASKS) },
                onConsult = openConsult,
            )
        }

        // ---------- Secondary screens ----------
        composable(
            route = Routes.LISTING,
            arguments = listOf(
                navArgument(Routes.Args.CATEGORY) { type = NavType.StringType },
                navArgument(Routes.Args.QUERY) { type = NavType.StringType; defaultValue = "" },
            ),
        ) {
            ListingScreen(onBack = back, onOpenItem = openItem)
        }
        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument(Routes.Args.ITEM_ID) { type = NavType.StringType }),
        ) {
            DetailScreen(
                onBack = back,
                onBook = { item -> navController.navigate(Routes.booking(itemId = item.id)) },
                onConsult = openConsult,
            )
        }
        composable(
            route = Routes.BOOKING,
            arguments = listOf(
                navArgument(Routes.Args.ITEM_ID) { type = NavType.StringType; nullable = true; defaultValue = null },
                navArgument(Routes.Args.CATEGORY) { type = NavType.StringType; nullable = true; defaultValue = null },
                navArgument(Routes.Args.BOOKING_ID) { type = NavType.LongType; defaultValue = 0L },
            ),
        ) {
            BookingScreen(
                onBack = back,
                onViewRecords = { kind ->
                    navController.navigate(Routes.records(kind)) {
                        popUpTo(Routes.BOOKING) { inclusive = true }
                    }
                },
            )
        }
        composable(
            route = Routes.RECORDS,
            arguments = listOf(navArgument(Routes.Args.KIND) { type = NavType.StringType }),
        ) {
            RecordsScreen(
                onBack = back,
                onEdit = { id -> navController.navigate(Routes.booking(bookingId = id)) },
                onBrowse = { navController.navigateToTab(Routes.SERVICES) },
            )
        }
        composable(Routes.LOGIN) {
            LoginScreen(onClose = back, onOpenInfo = { navController.navigate(Routes.info(it)) })
        }
        composable(Routes.SEARCH) {
            SearchScreen(onBack = back, onOpenItem = openItem)
        }
        composable(Routes.COUNTRIES) {
            CountriesScreen(onBack = back)
        }
        composable(Routes.BACKGROUND_TASKS) {
            BackgroundTasksScreen(onBack = back)
        }
        composable(
            route = Routes.INFO,
            arguments = listOf(navArgument(Routes.Args.DOC) { type = NavType.StringType }),
        ) { entry ->
            val doc = InfoDoc.entries.firstOrNull { it.name == entry.arguments?.getString(Routes.Args.DOC) } ?: InfoDoc.ABOUT
            InfoScreen(doc = doc, onBack = back)
        }
    }
}

/** Standard bottom-tab navigation: single top, keep each tab's state, no deep back stack. */
private fun NavHostController.navigateToTab(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
