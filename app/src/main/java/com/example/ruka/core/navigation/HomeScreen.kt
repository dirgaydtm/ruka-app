package com.example.ruka.core.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.ruka.R
import com.example.ruka.core.session.Role
import com.example.ruka.core.ui.component.EmptyState
import com.example.ruka.core.ui.component.RukaButton
import com.example.ruka.core.ui.component.RukaButtonVariant
import com.example.ruka.feature.booking.BookingFormRoute
import com.example.ruka.feature.booking.BookingReviewRoute
import com.example.ruka.feature.booking.MyBookingsRoute
import com.example.ruka.feature.booking.bookingGraph
import com.example.ruka.feature.report.IncomingReportsRoute
import com.example.ruka.feature.report.MyReportsRoute
import com.example.ruka.feature.report.reportGraph
import com.example.ruka.feature.room.RoomCatalogRoute
import com.example.ruka.feature.room.roomGraph
import kotlinx.serialization.Serializable
import kotlin.reflect.KClass

// shortcut: tabs not built yet point here; replaced as each feature lands.
@Serializable data class PlaceholderRoute(val title: String)

private class Tab(val label: String, val icon: Int, val route: Any, val routeClass: KClass<*>)

private fun tabsFor(role: Role): List<Tab> = when (role) {
    Role.MAHASISWA -> listOf(
        Tab("Katalog", R.drawable.ic_map, RoomCatalogRoute(), RoomCatalogRoute::class),
        Tab("Peminjaman", R.drawable.ic_calendar_month, MyBookingsRoute, MyBookingsRoute::class),
        Tab("Laporan", R.drawable.ic_warning, MyReportsRoute, MyReportsRoute::class),
        Tab("Profil", R.drawable.ic_person, PlaceholderRoute("Profil"), PlaceholderRoute::class),
    )
    Role.PENGELOLA -> listOf(
        Tab("Ruang", R.drawable.ic_map, RoomCatalogRoute(canManage = true), RoomCatalogRoute::class),
        Tab("Pengajuan", R.drawable.ic_check, BookingReviewRoute, BookingReviewRoute::class),
        Tab("Laporan", R.drawable.ic_warning, IncomingReportsRoute, IncomingReportsRoute::class),
        Tab("Profil", R.drawable.ic_person, PlaceholderRoute("Profil"), PlaceholderRoute::class),
    )
}

@Composable
fun HomeScreen(role: Role, onSignOut: () -> Unit) {
    val navController = rememberNavController()
    val tabs = tabsFor(role)
    val backStack by navController.currentBackStackEntryAsState()
    val destination = backStack?.destination

    Scaffold(
        bottomBar = {
            NavigationBar {
                tabs.forEach { tab ->
                    val selected = destination?.hasRoute(tab.routeClass) == true &&
                        (tab.route !is PlaceholderRoute || backStack?.toRoute<PlaceholderRoute>() == tab.route)
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(tab.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                        label = { Text(tab.label) },
                    )
                }
            }
        },
    ) { padding ->
        NavHost(navController, startDestination = tabs.first().route, modifier = Modifier.padding(padding)) {
            roomGraph(navController, onBookRoom = { navController.navigate(BookingFormRoute(it)) })
            bookingGraph(navController)
            reportGraph(navController)
            composable<PlaceholderRoute> { entry ->
                Column {
                    EmptyState("${entry.toRoute<PlaceholderRoute>().title} segera hadir", Modifier.weight(1f))
                    RukaButton("Keluar", onClick = onSignOut, variant = RukaButtonVariant.Neutral)
                }
            }
        }
    }
}
