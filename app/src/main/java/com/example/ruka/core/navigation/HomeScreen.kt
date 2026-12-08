package com.example.ruka.core.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ruka.R
import com.example.ruka.core.session.Role
import com.example.ruka.feature.booking.BookingFormRoute
import com.example.ruka.feature.booking.BookingReviewRoute
import com.example.ruka.feature.booking.MyBookingsRoute
import com.example.ruka.feature.booking.bookingGraph
import com.example.ruka.feature.report.IncomingReportsRoute
import com.example.ruka.feature.report.MyReportsRoute
import com.example.ruka.feature.profile.ProfileRoute
import com.example.ruka.feature.profile.profileGraph
import com.example.ruka.feature.report.reportGraph
import com.example.ruka.feature.room.RoomCatalogRoute
import com.example.ruka.feature.room.roomGraph
import kotlin.reflect.KClass

private class Tab(val label: String, val icon: Int, val route: Any, val routeClass: KClass<*>)

private fun tabsFor(role: Role): List<Tab> = when (role) {
    Role.MAHASISWA -> listOf(
        Tab("Ruang", R.drawable.ic_map, RoomCatalogRoute(), RoomCatalogRoute::class),
        Tab("Peminjaman", R.drawable.ic_calendar_month, MyBookingsRoute, MyBookingsRoute::class),
        Tab("Laporan", R.drawable.ic_warning, MyReportsRoute, MyReportsRoute::class),
        Tab("Profil", R.drawable.ic_person, ProfileRoute, ProfileRoute::class),
    )
    Role.PENGELOLA -> listOf(
        Tab("Kelola", R.drawable.ic_map, RoomCatalogRoute(canManage = true), RoomCatalogRoute::class),
        Tab("Pengajuan", R.drawable.ic_check, BookingReviewRoute, BookingReviewRoute::class),
        Tab("Laporan", R.drawable.ic_warning, IncomingReportsRoute, IncomingReportsRoute::class),
        Tab("Profil", R.drawable.ic_person, ProfileRoute, ProfileRoute::class),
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
            // Detail and form screens get the full height; the bar is only for top-level tabs.
            if (tabs.any { destination?.hasRoute(it.routeClass) == true }) RukaNavBar(
                tabs.map { tab ->
                    NavItem(tab.label, tab.icon, selected = destination?.hasRoute(tab.routeClass) == true) {
                        navController.navigate(tab.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
            )
        },
    ) { padding ->
        NavHost(navController, startDestination = tabs.first().route, modifier = Modifier.padding(padding)) {
            roomGraph(navController, onBookRoom = { navController.navigate(BookingFormRoute(it)) })
            bookingGraph(navController)
            reportGraph(navController)
            profileGraph(onSignOut)
        }
    }
}
