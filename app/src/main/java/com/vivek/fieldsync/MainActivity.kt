package com.vivek.fieldsync

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import com.vivek.fieldsync.core.utils.theme.FieldSyncTheme
import com.vivek.fieldsync.core.utils.theme.FieldTokens
import com.vivek.fieldsync.features.sync_health.presentation.SyncHealthRoute
import com.vivek.fieldsync.features.sync_health.presentation.SyncHealthViewModel
import com.vivek.fieldsync.features.visits.presentation.VisitsRoute
import com.vivek.fieldsync.features.visits.presentation.VisitsViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FieldSyncTheme {
                val colors = FieldTokens.colors
                var selectedTab by rememberSaveable { mutableIntStateOf(0) }
                val visitsVm: VisitsViewModel = hiltViewModel()
                val healthVm: SyncHealthViewModel = hiltViewModel()
                Scaffold(
                    containerColor = colors.background,
                    topBar = {
                        TopAppBar(
                            colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.surface),
                            title = {
                                Column {
                                    Text(text = stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge)
                                    Text(
                                        text = stringResource(R.string.tagline_crm),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textSecondary,
                                    )
                                }
                            },
                        )
                    },
                    bottomBar = {
                        NavigationBar(containerColor = colors.surface) {
                            NavigationBarItem(
                                selected = selectedTab == 0,
                                onClick = { selectedTab = 0 },
                                icon = {},
                                label = { Text(stringResource(R.string.nav_visits_tab)) },
                            )
                            NavigationBarItem(
                                selected = selectedTab == 1,
                                onClick = { selectedTab = 1 },
                                icon = {},
                                label = { Text(stringResource(R.string.nav_health_tab)) },
                            )
                        }
                    },
                ) { padding ->
                    Box(modifier = Modifier.padding(padding)) {
                        when (selectedTab) {
                            0 -> VisitsRoute(viewModel = visitsVm)
                            else -> SyncHealthRoute(viewModel = healthVm)
                        }
                    }
                }
            }
        }
    }
}
