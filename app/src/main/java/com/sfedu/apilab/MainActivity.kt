package com.sfedu.apilab

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.sfedu.apilab.data.local.AnimeDatabase
import com.sfedu.apilab.data.repository.AnimeRepository
import com.sfedu.apilab.ui.navigation.NavGraph
import com.sfedu.apilab.ui.theme.AnimeAppTheme
import com.sfedu.apilab.util.NetworkUtils

class MainActivity : ComponentActivity() {

    companion object {
        private const val TAG = "MainActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate started")

        try {
            val database = AnimeDatabase.getDatabase(this)
            val repository = AnimeRepository(database.animeDao())

            setContent {
                AnimeAppTheme {
                    val isNetworkAvailable by NetworkUtils.observeNetworkStatus(this@MainActivity)
                        .collectAsState(initial = NetworkUtils.isNetworkAvailable(this@MainActivity))

                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        val navController = rememberNavController()
                        NavGraph(
                            navController = navController,
                            repository = repository,
                            isNetworkAvailable = isNetworkAvailable
                        )
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error in onCreate", e)
        }
    }
}