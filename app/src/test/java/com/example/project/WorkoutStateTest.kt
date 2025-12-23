package com.example.project

import com.example.project.mvi.WorkoutState
import org.junit.Assert.assertTrue
import kotlin.test.Test
import kotlin.test.assertNull

class WorkoutStateTest {

    @Test
    fun defaultState_isLoading() {
        val state = WorkoutState()

        assertTrue(state.uiState is UiState.Loading)
        assertNull(state.selectedCategory)
        assertNull(state.exercises)
        assertNull(state.error)
    }
}
