package com.example.ruka.feature.booking

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.example.ruka.core.di.appContainer
import com.example.ruka.feature.booking.data.repository.SupabaseBookingRepository
import com.example.ruka.feature.booking.ui.screen.BookingFormScreen
import com.example.ruka.feature.booking.ui.screen.BookingReviewScreen
import com.example.ruka.feature.booking.ui.screen.MyBookingsScreen
import com.example.ruka.feature.booking.viewmodel.BookingFormViewModel
import com.example.ruka.feature.booking.viewmodel.BookingReviewViewModel
import com.example.ruka.feature.booking.viewmodel.MyBookingsViewModel
import kotlinx.serialization.Serializable

@Serializable data class BookingFormRoute(val roomId: String)
@Serializable data object MyBookingsRoute
@Serializable data object BookingReviewRoute

fun NavGraphBuilder.bookingGraph(navController: NavController) {
    composable<BookingFormRoute> { entry ->
        val roomId = entry.toRoute<BookingFormRoute>().roomId
        BookingFormScreen(
            viewModel = viewModel(factory = viewModelFactory {
                initializer { BookingFormViewModel(roomId, SupabaseBookingRepository(appContainer().supabase)) }
            }),
            onBack = { navController.popBackStack() },
            onSubmitted = { navController.popBackStack() },
        )
    }
    composable<MyBookingsRoute> {
        MyBookingsScreen(viewModel(factory = viewModelFactory {
            initializer { MyBookingsViewModel(SupabaseBookingRepository(appContainer().supabase)) }
        }))
    }
    composable<BookingReviewRoute> {
        BookingReviewScreen(viewModel(factory = viewModelFactory {
            initializer { BookingReviewViewModel(SupabaseBookingRepository(appContainer().supabase)) }
        }))
    }
}
