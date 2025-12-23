package com.example.project.mvi

import com.example.project.UiState
import com.example.project.model.Category
import com.example.project.model.CategoryRef
import com.example.project.model.Exercise
import com.example.project.model.ExerciseTranslation
import org.junit.Assert.*
import org.junit.Test

class WorkoutReducerTest {

    private val cat = Category(id = 1, name = "Arms")
    private val catRef = CategoryRef(id = 1, name = "Arms")

    private val ex1 = Exercise(
        id = 1,
        category = catRef,
        translations = listOf(
            ExerciseTranslation(id = 101, language = 2, name = "Push Up", description = "Chest")
        )
    )

    private val ex2 = Exercise(
        id = 2,
        category = catRef,
        translations = listOf(
            ExerciseTranslation(id = 102, language = 2, name = "Squat", description = "Legs")
        )
    )

    @Test
    fun selectCategory_updatesSelectedCategory() {
        val initial = WorkoutState()

        val result = WorkoutReducer(initial, WorkoutAction.SelectCategory(cat))

        assertEquals(cat, result.selectedCategory)
    }

    @Test
    fun fetchListOfExercises_setsLoading() {
        val initial = WorkoutState(uiState = UiState.Error("Old"), error = "Old")

        val result = WorkoutReducer(initial, WorkoutAction.FetchListOfExercises)

        assertTrue(result.uiState is UiState.Loading)
    }

    @Test
    fun fetchSuccess_setsUiStateSuccess() {
        val initial = WorkoutState(uiState = UiState.Loading)
        val exercises = listOf(ex1, ex2)

        val result = WorkoutReducer(initial, WorkoutAction.FetchSuccess(exercises))

        assertTrue(result.uiState is UiState.Success)
        assertEquals(exercises, (result.uiState as UiState.Success).data)

    }

    @Test
    fun fetchSuccess_emptyList_setsUiStateSuccessWithEmpty() {
        val initial = WorkoutState(uiState = UiState.Loading)
        val exercises = emptyList<Exercise>()

        val result = WorkoutReducer(initial, WorkoutAction.FetchSuccess(exercises))

        assertTrue(result.uiState is UiState.Success)
        assertEquals(exercises, (result.uiState as UiState.Success).data)

    }

    @Test
    fun fetchError_setsUiStateError() {
        val initial = WorkoutState(uiState = UiState.Loading)
        val msg = "Network error"

        val result = WorkoutReducer(initial, WorkoutAction.FetchError(msg))

        assertTrue(result.uiState is UiState.Error)
    }
}
