package com.example.todo.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.todo.ui.components.ColorfulWeekdayHeader
import com.example.todo.ui.components.FullMonthGrid
import com.example.todo.ui.components.displayName
import com.example.todo.ui.theme.paletteGradient
import com.example.todo.view_models.MonthViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate

// Calendario a intera schermata del mese scelto
@Composable
fun MonthsScreen(
    onDayClick: (LocalDate, TransformOrigin) -> Unit,
    viewModel: MonthViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val today = remember { LocalDate.now() }
    val colors = paletteGradient(state.yearMonth.monthValue - 1)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = viewModel::previousMonth) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Mese precedente")
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Brush.horizontalGradient(colors)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${state.yearMonth.displayName()} ${state.yearMonth.year}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            IconButton(onClick = viewModel::nextMonth) {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Mese successivo")
            }
        }

        ColorfulWeekdayHeader(modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp))

        FullMonthGrid(
            yearMonth = state.yearMonth,
            countsByDay = state.countsByDay,
            today = today,
            onDayClick = onDayClick,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(top = 6.dp)
        )
    }
}
