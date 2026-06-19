package com.vrooma.sistemaventas.app.ui

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.github.mikephil.charting.components.Description
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.vrooma.sistemaventas.app.R
import com.vrooma.sistemaventas.app.adapter.GenericSimpleAdapter
import com.vrooma.sistemaventas.app.repository.OrderRepository
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.Calendar

class AdminReportsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_reports)

        val rvProductEarnings = findViewById<RecyclerView>(R.id.rvProductEarnings)
        val tvTotalEarnings = findViewById<TextView>(R.id.tvTotalEarnings)
        val barChartReport = findViewById<BarChart>(R.id.barChartReport)
        val lineChartReport = findViewById<LineChart>(R.id.lineChartReport)
        val tvHighlights = findViewById<TextView>(R.id.tvHighlights)
        rvProductEarnings.layoutManager = LinearLayoutManager(this)

        OrderRepository.listenAll({ orders ->
            val salesByProduct = mutableMapOf<String, Double>()
            var total = 0.0
            orders.forEach { order ->
                total += order.total
                order.items.forEach { item ->
                    val name = item.productName.ifEmpty { item.productId }
                    salesByProduct[name] = (salesByProduct[name] ?: 0.0) + item.totalPrice
                }
            }

            runOnUiThread {
                tvTotalEarnings.text = "Ganancias Totales: $${"%.2f".format(total)}"
                // Top product
                val top = salesByProduct.maxByOrNull { it.value }
                // Monthly trends
                val monthly = mutableMapOf<String, Double>()
                val sdfMonth = SimpleDateFormat("MMM yyyy", Locale.getDefault())
                orders.forEach { o ->
                    val month = sdfMonth.format(java.util.Date(o.createdAt))
                    monthly[month] = (monthly[month] ?: 0.0) + o.total
                }

                val highlights = StringBuilder()
                top?.let { highlights.append("Mejor venta: ${it.key} → $${"%.2f".format(it.value)}\n") }
                if (monthly.isNotEmpty()) {
                    val bestMonth = monthly.maxByOrNull { it.value }
                    bestMonth?.let { highlights.append("Mes crítico/Mejor: ${it.key} → $${"%.2f".format(it.value)}") }
                }
                tvHighlights.text = highlights.toString()

                setupBarChart(salesByProduct, barChartReport)
                setupLineChart(monthly, lineChartReport)

                val list = salesByProduct.entries.sortedByDescending { it.value }.map { "${it.key}: $${"%.2f".format(it.value)}" }
                rvProductEarnings.adapter = GenericSimpleAdapter(list)
            }
        }, { /* ignore errors */ })
    }

    private fun setupBarChart(data: Map<String, Double>, barChartReport: BarChart) {
        val entries = data.entries.sortedByDescending { it.value }.mapIndexed { index, e -> BarEntry(index.toFloat(), e.value.toFloat()) }
        val labels = data.entries.sortedByDescending { it.value }.map { it.key }
        val set = BarDataSet(entries, "Ventas por producto")
        set.valueTextSize = 12f
        // simple color palette
        val palette = listOf(android.graphics.Color.parseColor("#2E7D32"), android.graphics.Color.parseColor("#0288D1"), android.graphics.Color.parseColor("#F9A825"))
        set.colors = entries.mapIndexed { idx, _ -> palette[idx % palette.size] }
        val barData = BarData(set)
        barChartReport.data = barData
        barChartReport.xAxis.valueFormatter = com.github.mikephil.charting.formatter.IndexAxisValueFormatter(labels)
        barChartReport.xAxis.labelRotationAngle = -45f
        barChartReport.description = Description().apply { text = "" }
        barChartReport.animateY(600)
        barChartReport.invalidate()
    }

    private fun setupLineChart(data: Map<String, Double>, lineChart: LineChart) {
        val sorted = data.entries.sortedBy { e ->
            // parse month label MMM yyyy to Calendar for order
            try {
                val sdf = SimpleDateFormat("MMM yyyy", Locale.getDefault())
                sdf.parse(e.key)?.time ?: 0L
            } catch (ex: Exception) { 0L }
        }
        val entries = sorted.mapIndexed { idx, e -> Entry(idx.toFloat(), e.value.toFloat()) }
        val labels = sorted.map { it.key }
        val set = LineDataSet(entries, "Tendencia mensual")
        set.color = android.graphics.Color.parseColor("#0288D1")
        set.valueTextColor = android.graphics.Color.DKGRAY
        set.lineWidth = 2f
        val ld = LineData(set)
        lineChart.data = ld
        lineChart.xAxis.valueFormatter = com.github.mikephil.charting.formatter.IndexAxisValueFormatter(labels)
        lineChart.description = Description().apply { text = "" }
        lineChart.animateX(600)
        lineChart.invalidate()
    }
}
