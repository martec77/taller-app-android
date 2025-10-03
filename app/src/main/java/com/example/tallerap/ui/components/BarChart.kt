package com.example.tallerap.ui.components

import android.graphics.Color
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter

@Composable
fun BarChart(
    serviciosPorMes: List<Int>,
    clientesPorMes: List<Int>,
    nombresMeses: List<String>
) {
    val primaryColor = MaterialTheme.colorScheme.primary.hashCode()
    val secondaryColor = MaterialTheme.colorScheme.secondary.hashCode()

    AndroidView(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 8.dp),
        factory = { context ->
            BarChart(context).apply {
                description.isEnabled = false
                legend.isEnabled = true
                setDrawGridBackground(false)
                setDrawBarShadow(false)
                setDrawValueAboveBar(true)
                
                xAxis.apply {
                    position = XAxis.XAxisPosition.BOTTOM
                    setDrawGridLines(false)
                    valueFormatter = IndexAxisValueFormatter(nombresMeses)
                }
                
                axisLeft.apply {
                    setDrawGridLines(true)
                    axisMinimum = 0f
                }
                
                axisRight.isEnabled = false
            }
        },
        update = { chart ->
            val entries1 = serviciosPorMes.mapIndexed { index, value ->
                BarEntry(index.toFloat(), value.toFloat())
            }
            val entries2 = clientesPorMes.mapIndexed { index, value ->
                BarEntry(index.toFloat(), value.toFloat())
            }

            val dataSet1 = BarDataSet(entries1, "Servicios").apply {
                color = primaryColor
            }
            val dataSet2 = BarDataSet(entries2, "Clientes").apply {
                color = secondaryColor
            }

            chart.data = BarData(dataSet1, dataSet2).apply {
                barWidth = 0.3f
            }
            
            chart.invalidate()
        }
    )
} 