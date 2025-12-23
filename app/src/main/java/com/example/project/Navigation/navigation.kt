package com.example.project.network.navigation

import androidx.compose.runtime.Composable

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.project.DetailViewmodel
import com.example.project.ui.screens.DetailsScreen
import com.example.project.ui.screens.CategoriesScreen
import com.example.project.ui.screens.ExerciseDetailScreen
import com.example.project.ui.screens.WorkoutSessionScreen


@Composable
fun Navigation(viewmodel: DetailViewmodel) {
    val navController = rememberNavController()


    NavHost(
        navController = navController,
        startDestination = "category"
    ) {
        composable("category") {
            CategoriesScreen(
                navController = navController,
                viewModel = viewmodel
            )
        }

        composable("details") {
            DetailsScreen(
                navController = navController,
                viewModel = viewmodel
            )
        }
        composable("exercise_detail") {
            ExerciseDetailScreen(
                navController = navController,
                viewModel = viewmodel
            )
        }
        composable("workout_session") {
            WorkoutSessionScreen(
                viewModel = viewmodel,
                navController = navController
            )
        }

        }
    }
