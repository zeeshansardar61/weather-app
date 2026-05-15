package com.denzelsolutions.weather.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.denzelsolutions.weather.domain.CurrentWeather
import com.denzelsolutions.weather.domain.DailyForecast
import com.denzelsolutions.weather.domain.TemperatureFormatter
import com.denzelsolutions.weather.domain.WeatherReport
import java.time.format.DateTimeFormatter

@Composable
fun WeatherScreen(
    viewModel: WeatherViewModel,
    onRequestPermission: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 32.dp),
        ) {
            when (val s = state) {
                WeatherUiState.Idle, WeatherUiState.Loading -> LoadingBlock()
                is WeatherUiState.Error -> ErrorBlock(
                    message = s.message,
                    needsPermission = s.needsPermission,
                    onRetry = { viewModel.refresh() },
                    onRequestPermission = onRequestPermission,
                )
                is WeatherUiState.Ready -> ReportBlock(s.report) { viewModel.refresh() }
            }
        }
    }
}

@Composable
private fun LoadingBlock() {
    Column(
        modifier = Modifier.fillMaxSize().testTag("loading"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CircularProgressIndicator()
        Spacer(Modifier.height(16.dp))
        Text("Loading current conditions…")
    }
}

@Composable
private fun ErrorBlock(
    message: String,
    needsPermission: Boolean,
    onRetry: () -> Unit,
    onRequestPermission: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().testTag("error"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(text = message, color = MaterialTheme.colorScheme.error)
        Spacer(Modifier.height(16.dp))
        Button(onClick = if (needsPermission) onRequestPermission else onRetry) {
            Text(if (needsPermission) "Grant permission" else "Retry")
        }
    }
}

@Composable
private fun ReportBlock(report: WeatherReport, onRefresh: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .testTag("ready"),
    ) {
        Text(
            text = report.locationLabel,
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
        )
        Spacer(Modifier.height(8.dp))
        CurrentBlock(report.current)
        Spacer(Modifier.height(24.dp))
        Text("Next days", fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(12.dp))
        report.daily.forEach { ForecastRow(it) }
        Spacer(Modifier.height(24.dp))
        Button(onClick = onRefresh) { Text("Refresh") }
    }
}

@Composable
private fun CurrentBlock(current: CurrentWeather) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = current.code.emoji, fontSize = 64.sp)
        Spacer(Modifier.height(4.dp))
        Text(
            text = TemperatureFormatter.formatCelsius(current.temperatureC),
            fontSize = 56.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(text = current.code.description)
        Spacer(Modifier.height(12.dp))
        Row {
            MetricChip(label = "Humidity", value = "${current.humidityPercent}%")
            Spacer(Modifier.width(8.dp))
            MetricChip(label = "Wind", value = "${current.windKmh.toInt()} km/h")
        }
    }
}

@Composable
private fun MetricChip(label: String, value: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Column {
            Text(text = label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            Text(text = value, fontWeight = FontWeight.SemiBold)
        }
    }
}

private val dayFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE")

@Composable
private fun ForecastRow(day: DailyForecast) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = day.date.format(dayFormatter), modifier = Modifier.width(48.dp))
        Text(text = day.code.emoji, fontSize = 22.sp)
        Spacer(Modifier.width(12.dp))
        Text(text = day.code.description, modifier = Modifier.weight(1f))
        Text(text = TemperatureFormatter.formatRange(day.minC, day.maxC))
    }
}
