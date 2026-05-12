package com.example.capstone

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.example.capstone.data.local.AppDatabase
import com.example.capstone.data.network.service
import com.example.capstone.data.repository.triviaRepository
import com.example.capstone.navigation.NavGraph

class MainActivity : ComponentActivity() {

    private val db by lazy { AppDatabase.getInstance(applicationContext) }
    private val repository by lazy { triviaRepository(service, db.triviaDao()) }

    val vm: triviaViewModel by viewModels {
        triviaViewModelFactory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            NavGraph(vm = vm)
        }
    }
}