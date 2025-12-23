package com.example.project.mvi

import com.example.project.model.Category
import com.example.project.model.Exercise

sealed class WorkoutAction() {
    data class SelectCategory(val category: Category) : WorkoutAction()
    object FetchListOfExercises : WorkoutAction()
    data class FetchSuccess(val exercises: List<Exercise>) : WorkoutAction()
    data class FetchError(val error: String) : WorkoutAction()
}
