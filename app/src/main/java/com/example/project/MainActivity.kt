package com.example.project

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.project.database.WorkoutDatabase
import com.example.project.network.navigation.Navigation
import com.example.project.network.service
import com.example.project.repository.WorkoutRepository


class MainActivity : ComponentActivity() {

    private lateinit var viewmodel: DetailViewmodel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = WorkoutDatabase.getDatabase(this)
        viewmodel = DetailViewmodel.DetailViewmodelFactory(
            WorkoutRepository(
                api = service,
                categoryDao = db.categoryDao(),
                exerciseDao = db.exerciseDao()
            )
        ).create(DetailViewmodel::class.java)

        setContent {
            viewmodel.refreshWorkout()
            Navigation(viewmodel)
        }
    }
}




