package com.example.project.model


data class Category(
    val id: Int,
    val name: String?

)

data class CategoryResponse(
    val count: Int,
    val next: String?,
    val previous: String?,
    val results: List<Category>
)

