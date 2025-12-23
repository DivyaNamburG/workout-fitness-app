package com.example.project.model

data class Exercise(
    val id: Int,
    val category: CategoryRef?,
    val translations: List<ExerciseTranslation>
)
data class CategoryRef(
    val id: Int,
    val name: String?
)

data class ExerciseTranslation(
    val id: Int,
    val language: Int,
    val name: String?,
    val description: String?
)
