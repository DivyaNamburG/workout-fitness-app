package com.example.project.mvi


import com.example.project.UiState
import com.example.project.model.Category
import com.example.project.model.Exercise

data class WorkoutState(
    val selectedCategory: Category? = null,
    val exercises: List<Exercise>? = null,
    val error: String? = null,
    val uiState: UiState<List<Exercise>> = UiState.Loading,
    val categories: List<Category>? = null
)