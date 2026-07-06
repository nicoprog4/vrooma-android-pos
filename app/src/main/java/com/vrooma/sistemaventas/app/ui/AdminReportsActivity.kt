package com.vrooma.sistemaventas.app.ui

import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.Description
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.vrooma.sistemaventas.app.R
import com.vrooma.sistemaventas.app.adapter.GenericSimpleAdapter
import com.vrooma.sistemaventas.app.databinding.ActivityAdminReportsBinding
import com.vrooma.sistemaventas.app.repository.SaleRepository
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AdminReportsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminReportsBinding
    private val nf = NumberFormat.getNumberInstance(Locale("es", "CO"))
    private var cachedSales = listOf<com.vrooma.sistemaventas.app.models.SaleRecord>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminReportsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.rvProductEarnings.layoutManager = LinearLayoutManager(this)

        binding.fabExportReport.setOnClickListener { exportAnalisisCSV() }

        SaleRepository.listenAll({ sales ->
            cachedSales = sales
            if (sales.isEmpty()) {
                binding.tvTotalEarnings.text = "$0"
                binding.tvTotalSales.text = "0"
                binding.tvTotalItems.text = "0"
                binding.tvAvgOrder.text = "$0"
                binding.tvHighlights.text = "No hay datos de ventas aún. Registra tu primera venta para ver el análisis."
                return@listenAll
            }

            val totalRevenue = sales.sumOf { it.totalVenta }
            val totalSales = sales.size
            val totalItems = sales.sumOf { it.items.sumOf { i -> i.cantidad } }
            val avgOrder = totalRevenue / totalSales

            val salesByProduct = mutableMapOf<String, Double>()
            val qtyByProduct = mutableMapOf<String, Int>()
            val salesByCategory = mutableMapOf<String, MutableList<Double>>()

            sales.forEach { sale ->
                sale.items.forEach { item ->
                    val name = item.productName.ifEmpty { item.productId }
                    salesByProduct[name] = (salesByProduct[name] ?: 0.0) + item.totalLinea
                    qtyByProduct[name] = (qtyByProduct[name] ?: 0) + item.cantidad

                    val cat = item.categoria.ifBlank { "General" }
                    salesByCategory.getOrPut(cat) { mutableListOf() }.add(item.totalLinea)
                }
            }

            runOnUiThread {
                binding.tvTotalEarnings.text = "$ ${nf.format(totalRevenue)}"
                binding.tvTotalSales.text = "$totalSales"
                binding.tvTotalItems.text = "$totalItems"
                binding.tvAvgOrder.text = "$ ${nf.format(avgOrder.toLong())}"

                val topProduct = salesByProduct.maxByOrNull { it.value }
                val topCategory = salesByCategory.maxByOrNull { it.value?.sumOf { d -> d } ?: 0.0 }

                val highlights = StringBuilder()
                topProduct?.let {
                    highlights.append("★ Mejor producto: ${it.key}  ·  $${nf.format(it.value)}\n")
                }
                topCategory?.let {
                    val total = it.value.sumOf { d -> d }
                    highlights.append("★ Categoría líder: ${it.key}  ·  $${nf.format(total)}\n")
                }
                val bestMonth = getBestMonth(sales)
                bestMonth?.let { (month, amount) ->
                    highlights.append("★ Mejor mes: $month  ·  $${nf.format(amount)}")
                }
                binding.tvHighlights.text = highlights.toString()

                setupBarChart(salesByProduct, binding.barChartReport)
                setupLineChart(sales, binding.lineChartReport)
                setupCategoryStats(salesByCategory)

                val list = salesByProduct.entries
                    .sortedByDescending { it.value }
                    .mapIndexed { idx, (name, rev) ->
                        val qty = qtyByProduct[name] ?: 0
                        "#${idx + 1}  $name  ·  $${nf.format(rev)}  ·  $qty uds."
                    }
                binding.rvProductEarnings.adapter = GenericSimpleAdapter(list)
            }
        }, { /* ignore errors */ })
    }

    private fun getBestMonth(sales: List<com.vrooma.sistemaventas.app.models.SaleRecord>): Pair<String, Double>? {
        val monthly = mutableMapOf<String, Double>()
        val sdf = SimpleDateFormat("MMM yyyy", Locale("es", "CO"))
        sales.forEach { s ->
            val month = sdf.format(Date(s.createdAt))
            monthly[month] = (monthly[month] ?: 0.0) + s.totalVenta
        }
        return monthly.maxByOrNull { it.value }?.let { it.key to it.value }
    }

    private fun setupBarChart(data: Map<String, Double>, barChart: BarChart) {
        val sorted = data.entries.sortedByDescending { it.value }
        val entries = sorted.mapIndexed { index, e -> BarEntry(index.toFloat(), e.value.toFloat()) }
        val labels = sorted.map { it.key }

        val set = BarDataSet(entries, "Ventas por producto")
        set.valueTextSize = 11f
        set.valueTextColor = ContextCompat.getColor(this, R.color.text_soft)
        val palette = listOf(
            ContextCompat.getColor(this, R.color.rose_primary),
            ContextCompat.getColor(this, R.color.rose_dark),
            ContextCompat.getColor(this, R.color.gold_warm),
            ContextCompat.getColor(this, R.color.sage),
            ContextCompat.getColor(this, R.color.rose_gold_dark)
        )
        set.colors = entries.mapIndexed { idx, _ -> palette[idx % palette.size] }

        val barData = BarData(set).apply { barWidth = 0.7f }
        barChart.data = barData
        barChart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
        barChart.xAxis.labelRotationAngle = -35f
        barChart.xAxis.textSize = 10f
        barChart.xAxis.setDrawGridLines(false)
        barChart.axisLeft.setDrawGridLines(true)
        barChart.axisLeft.gridColor = ContextCompat.getColor(this, R.color.divider)
        barChart.axisRight.isEnabled = false
        barChart.legend.isEnabled = false
        barChart.extraBottomOffset = 30f
        barChart.description = Description().apply { text = "" }
        barChart.setPinchZoom(false)
        barChart.animateY(800)
        barChart.invalidate()
    }

    private fun setupLineChart(sales: List<com.vrooma.sistemaventas.app.models.SaleRecord>, lineChart: LineChart) {
        val monthly = mutableMapOf<String, Double>()
        val sdf = SimpleDateFormat("MMM yyyy", Locale("es", "CO"))
        sales.forEach { s ->
            val month = sdf.format(Date(s.createdAt))
            monthly[month] = (monthly[month] ?: 0.0) + s.totalVenta
        }

        val sorted = monthly.entries.sortedBy { e ->
            try { SimpleDateFormat("MMM yyyy", Locale("es", "CO")).parse(e.key)?.time ?: 0L }
            catch (ex: Exception) { 0L }
        }

        val entries = sorted.mapIndexed { idx, e -> Entry(idx.toFloat(), e.value.toFloat()) }
        val labels = sorted.map { it.key }

        val set = LineDataSet(entries, "Tendencia mensual")
        set.color = ContextCompat.getColor(this, R.color.rose_primary)
        set.valueTextColor = ContextCompat.getColor(this, R.color.text_soft)
        set.valueTextSize = 10f
        set.lineWidth = 3f
        set.setCircleColor(ContextCompat.getColor(this, R.color.rose_dark))
        set.circleRadius = 4f
        set.setDrawFilled(true)
        set.fillColor = ContextCompat.getColor(this, R.color.rose_primary)
        set.fillAlpha = 30

        val ld = LineData(set)
        lineChart.data = ld
        lineChart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
        lineChart.xAxis.textSize = 10f
        lineChart.xAxis.setDrawGridLines(false)
        lineChart.axisLeft.setDrawGridLines(true)
        lineChart.axisLeft.gridColor = ContextCompat.getColor(this, R.color.divider)
        lineChart.axisRight.isEnabled = false
        lineChart.legend.isEnabled = false
        lineChart.description = Description().apply { text = "" }
        lineChart.setPinchZoom(false)
        lineChart.animateX(800)
        lineChart.invalidate()
    }

    private fun setupCategoryStats(salesByCategory: Map<String, List<Double>>) {
        binding.layoutCategoryStats.removeAllViews()

        val totalAll = salesByCategory.values.flatten().sum()

        salesByCategory.entries
            .sortedByDescending { it.value.sumOf { d -> d } }
            .forEachIndexed { idx, (cat, amounts) ->
                val catTotal = amounts.sumOf { d -> d }
                val pct = if (totalAll > 0) (catTotal / totalAll * 100) else 0.0
                val count = amounts.size

                val row = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(0, if (idx == 0) 0 else 12, 0, 12)
                }

                val headerRow = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                }

                headerRow.addView(TextView(this).apply {
                    text = cat
                    setTextColor(ContextCompat.getColor(this@AdminReportsActivity, R.color.text_dark))
                    textSize = 13f
                    setTypeface(null, Typeface.BOLD)
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                })

                headerRow.addView(TextView(this).apply {
                    text = "$ ${nf.format(catTotal)}"
                    setTextColor(ContextCompat.getColor(this@AdminReportsActivity, R.color.primary_boho))
                    textSize = 13f
                    setTypeface(null, Typeface.BOLD)
                })

                row.addView(headerRow)

                val detailRow = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                }

                detailRow.addView(TextView(this).apply {
                    text = "${"%.1f".format(pct)}%  ·  $count ventas"
                    setTextColor(ContextCompat.getColor(this@AdminReportsActivity, R.color.text_soft))
                    textSize = 11f
                })

                row.addView(detailRow)

                // Progress bar
                val barContainer = LinearLayout(this).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, 6.dpToPx()
                    ).also { it.topMargin = 6.dpToPx() }
                    val bg = ContextCompat.getDrawable(this@AdminReportsActivity, R.drawable.bg_stock_badge)?.mutate()
                    bg?.setTint(ContextCompat.getColor(this@AdminReportsActivity, R.color.divider))
                    background = bg
                }

                val barFill = android.view.View(this).apply {
                    layoutParams = LinearLayout.LayoutParams(0, 6.dpToPx(), pct.toFloat())
                    setBackgroundColor(ContextCompat.getColor(this@AdminReportsActivity, R.color.rose_primary))
                }
                barContainer.addView(barFill)
                row.addView(barContainer)

                binding.layoutCategoryStats.addView(row)

                if (idx < salesByCategory.size - 1) {
                    val separator = android.view.View(this)
                    separator.layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, 1
                    ).also { it.topMargin = 4 }
                    separator.setBackgroundColor(ContextCompat.getColor(this@AdminReportsActivity, R.color.divider))
                    binding.layoutCategoryStats.addView(separator)
                }
            }
    }

    private fun exportAnalisisCSV() {
        if (cachedSales.isEmpty()) {
            android.widget.Toast.makeText(this, "No hay datos para exportar", android.widget.Toast.LENGTH_SHORT).show()
            return
        }
        val sales = cachedSales
        val displaySdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        val fileSdf = SimpleDateFormat("yyyy-MM-dd_HH-mm", Locale.getDefault())
        val now = displaySdf.format(Date())
        val sb = StringBuilder()

        sb.appendLine("VROOMA — ANÁLISIS COMERCIAL")
        sb.appendLine("Generado: $now")
        sb.appendLine("")
        sb.appendLine("KPIs GENERALES")
        sb.appendLine("Ingresos totales,$${"%.0f".format(sales.sumOf { it.totalVenta })}")
        sb.appendLine("Ventas registradas,${sales.size}")
        sb.appendLine("Unidades vendidas,${sales.sumOf { s -> s.items.sumOf { it.cantidad } }}")
        sb.appendLine("Promedio por venta,$${"%.0f".format(if (sales.isNotEmpty()) sales.sumOf { it.totalVenta } / sales.size else 0.0)}")
        sb.appendLine("")

        sb.appendLine("RANKING POR REFERENCIA")
        sb.appendLine("REFERENCIA,CATEGORÍA,UNIDADES,INGRESOS")
        val byProd = mutableMapOf<String, Triple<com.vrooma.sistemaventas.app.models.SaleItem, Int, Double>>()
        sales.forEach { sale -> sale.items.forEach { item ->
            val k = item.productId.ifBlank { item.productName }
            val e = byProd[k]
            byProd[k] = if (e == null) Triple(item, item.cantidad, item.totalLinea)
                        else Triple(e.first, e.second + item.cantidad, e.third + item.totalLinea)
        }}
        byProd.entries.sortedByDescending { it.value.third }.forEach { (_, d) ->
            sb.appendLine("\"${d.first.productName}\",\"${d.first.categoria}\",${d.second},${"%.0f".format(d.third)}")
        }
        sb.appendLine("")

        sb.appendLine("RANKING POR CATEGORÍA")
        sb.appendLine("CATEGORÍA,UNIDADES,INGRESOS,% DEL TOTAL")
        val totalRev = sales.sumOf { it.totalVenta }
        val byCat = mutableMapOf<String, Pair<Int, Double>>()
        sales.forEach { sale -> sale.items.forEach { item ->
            val c = item.categoria.ifBlank { "Sin categoría" }
            val e = byCat[c] ?: Pair(0, 0.0)
            byCat[c] = Pair(e.first + item.cantidad, e.second + item.totalLinea)
        }}
        byCat.entries.sortedByDescending { it.value.second }.forEach { (cat, d) ->
            val pct = if (totalRev > 0) d.second / totalRev * 100 else 0.0
            sb.appendLine("\"$cat\",${d.first},${"%.0f".format(d.second)},${"%.1f".format(pct)}%")
        }

        val file = java.io.File(getExternalFilesDir(android.os.Environment.DIRECTORY_DOCUMENTS) ?: cacheDir,
            "Analisis_Vrooma_${fileSdf.format(Date())}.csv")
        file.writeText(sb.toString(), Charsets.UTF_8)
        val uri = androidx.core.content.FileProvider.getUriForFile(this, "${packageName}.provider", file)
        startActivity(android.content.Intent.createChooser(
            android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(android.content.Intent.EXTRA_STREAM, uri)
                addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }, "Exportar análisis"
        ))
    }

    private fun Int.dpToPx(): Int {
        return (this * resources.displayMetrics.density).toInt()
    }
}
