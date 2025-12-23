package com.example.project.network


import com.example.project.model.CategoryResponse
import com.example.project.model.Exercise
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import java.util.concurrent.TimeUnit

data class PagedResponse<T>(
    val count: Int,
    val next: String?,
    val previous: String?,
    val results: List<T>
)

data class ExerciseImageDto(
    val id: Int,
    val exercise: Int,
    val image: String,
    val is_main: Boolean? = null
)
interface ApiService {
    @GET("exercisecategory/")
    suspend fun  getCategory(
        @Query("language") language: Int = 2,
        @Query("limit") limit: Int = 20
    ):CategoryResponse

    @GET("exerciseinfo/")
    suspend fun getExercises(
        @Query("category") categoryId: List<Int>,
        @Query("language") language: Int = 2,
        @Query("limit") limit: Int = 50
    ): PagedResponse<Exercise>

    @GET("exerciseimage/")
    suspend fun getExerciseImages(
        @Query("exercise") exerciseId: Int,
        @Query("limit") limit: Int = 25
    ): PagedResponse<ExerciseImageDto>
}



private val logging = HttpLoggingInterceptor().apply {
    level = HttpLoggingInterceptor.Level.BODY
}

private val client = OkHttpClient.Builder()
    .addInterceptor(logging)
    .connectTimeout(20, TimeUnit.SECONDS)
    .readTimeout(20, TimeUnit.SECONDS)
    .writeTimeout(20, TimeUnit.SECONDS)
    .build()
val service: ApiService = Retrofit.Builder()
    .baseUrl("https://wger.de/api/v2/")
    .addConverterFactory(GsonConverterFactory.create())
    .client(client)
    .build()
    .create(ApiService::class.java)