package com.worklenz.mvp.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.worklenz.mvp.data.AppDatabase
import com.worklenz.mvp.data.GoalRepository
import com.worklenz.mvp.data.QuotesProvider
import com.worklenz.mvp.ui.navigation.WorklenzNavGraph
import com.worklenz.mvp.viewmodel.GoalsViewModel
import com.worklenz.mvp.viewmodel.GoalsViewModelFactory

@Composable
fun WorklenzApp() {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        val navController = rememberNavController()
        val context = androidx.compose.ui.platform.LocalContext.current
        val repository = remember { GoalRepository(AppDatabase.get(context).goalDao()) }
        val goalsViewModel: GoalsViewModel = viewModel(
            factory = GoalsViewModelFactory(repository, QuotesProvider.dailyQuote())
        )

        val backStack by navController.currentBackStackEntryAsState()
        val progress by animateFloatAsState(
            targetValue = if (backStack?.destination?.route?.startsWith("onboarding") == true) 0.2f else 1f,
            label = "topProgress"
        )

        AnimatedContent(
            targetState = progress,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "screenTransition"
        ) {
            WorklenzNavGraph(navController, goalsViewModel)
        }
    }
}
