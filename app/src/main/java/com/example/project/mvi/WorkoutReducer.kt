package com.example.project.mvi

import com.example.project.UiState


//oldstate + action -> new state
fun  WorkoutReducer (oldState : WorkoutState, action: WorkoutAction) : WorkoutState{
    return when(action){
        is WorkoutAction.FetchError -> {
            oldState.copy(
                uiState = UiState.Error(action.error)
            )
        }
        is WorkoutAction.FetchListOfExercises -> {
            oldState.copy(
                uiState = UiState.Loading,
                error = null
            )
        }
        is WorkoutAction.FetchSuccess -> {
            oldState.copy(

                uiState = UiState.Success(action.exercises),
                error = null
            )
        }
        is WorkoutAction.SelectCategory -> {
            oldState.copy(
                selectedCategory = action.category
            )
        }
    }
}