package com.vrooma.sistemaventas.app.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.github.mikephil.charting.components.Description
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.vrooma.sistemaventas.app.R
import com.vrooma.sistemaventas.app.repository.OrderRepository

class ChartActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_charts)

        // Listen to orders and compute aggregates
        OrderRepository.listenAll({ orders ->
            val salesByProduct = mutableMapOf<String, Double>()
            orders.forEach { order ->
                order.items.forEach { item ->
                    val name = item.productName.ifEmpty { item.productId }
                    salesByProduct[name] = (salesByProduct[name] ?: 0.0) + item.totalPrice
                }
            }

            runOnUiThread {
                setupBarChart(salesByProduct)
                setupPieChart(salesByProduct)
            }
        }, { /* ignore errors */ })
    }

    private fun setupBarChart(data: Map<String, Double>) {
        val entries = data.entries.mapIndexed { index, e -> BarEntry(index.toFloat(), e.value.toFloat()) }
        val labels = data.keys.toList()
        val set = BarDataSet(entries, "Ventas por producto")
        val barData = BarData(set)
        val chart = findViewById<com.github.mikephil.charting.charts.BarChart>(R.id.barChart)
        chart.data = barData
        chart.xAxis.valueFormatter = com.github.mikephil.charting.formatter.IndexAxisValueFormatter(labels)
        chart.invalidate()
        chart.description = Description().apply { text = "" }
    }

    private fun setupPieChart(data: Map<String, Double>) {
        val entries = data.map { PieEntry(it.value.toFloat(), it.key) }
        val set = PieDataSet(entries, "Distribución de ventas")
        val pieData = PieData(set)
        val chart = findViewById<com.github.mikephil.charting.charts.PieChart>(R.id.pieChart)
        chart.data = pieData
        chart.invalidate()
        chart.description = Description().apply { text = "" }
    }
}
