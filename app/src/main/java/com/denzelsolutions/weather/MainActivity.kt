package com.denzelsolutions.weather

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import com.denzelsolutions.weather.ui.WeatherScreen
import com.denzelsolutions.weather.ui.WeatherViewModel
import com.denzelsolutions.weather.ui.WeatherViewModelFactory
import com.denzelsolutions.weather.ui.theme.WeatherAppTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: WeatherViewModel by viewModels {
        val app = application as WeatherApplication
        WeatherViewModelFactory(app.repository, app.locationProvider)
    }

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { grants ->
            val granted = grants.values.any { it }
            if (granted) viewModel.refresh()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WeatherAppTheme {
                WeatherScreen(
                    viewModel = viewModel,
                    onRequestPermission = ::requestLocationPermission,
                )
            }
        }
        lifecycleScope.launch { viewModel.refresh() }
    }

    private fun requestLocationPermission() {
        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION,
            ),
        )
    }
}
