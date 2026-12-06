package com.example.mymesstracker

import android.app.Activity
import android.app.DatePickerDialog
import android.os.Bundle
import android.content.Context
import android.graphics.Typeface
import android.view.Gravity
import android.widget.*
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : Activity() {
    private val rate = 5.80
    private val prefs by lazy { getSharedPreferences("meal_records", Context.MODE_PRIVATE) }
    private val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private var selected = fmt.format(Date())
    private lateinit var dateLabel: TextView
    private lateinit var dailySummary: TextView
    private lateinit var monthlySummary: TextView
    private lateinit var history: TextView
    private val counts = mutableMapOf<String, Int>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        render()
    }

    private fun key(date: String, meal: String) = "${date}_$meal"
    private fun count(meal: String) = prefs.getInt(key(selected, meal), 0)
    private fun setCount(meal: String, value: Int) = prefs.edit().putInt(key(selected, meal), value.coerceAtLeast(0)).apply()
    private fun money(v: Int) = String.format(Locale.US, "%.2f QAR", v * rate)

    private fun render() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 36, 36, 24)
            setBackgroundColor(0xFFF7F8F7.toInt())
        }
        fun text(s: String, size: Float, bold: Boolean = false): TextView =
            TextView(this).apply {
                text = s; textSize = size; setTextColor(0xFF17211B.toInt())
                if (bold) setTypeface(null, Typeface.BOLD)
                setPadding(0, 10, 0, 10)
            }
        root.addView(text("My Mess Tracker", 27f, true))
        root.addView(text("Meal rate: 5.80 QAR each", 16f))
        dateLabel = text("", 18f, true)
        val choose = Button(this).apply {
            text = "Choose date"
            setOnClickListener {
                val c = Calendar.getInstance().apply { time = fmt.parse(selected) ?: Date() }
                DatePickerDialog(this@MainActivity, { _, y, m, d ->
                    c.set(y, m, d); selected = fmt.format(c.time); render()
                }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
            }
        }
        root.addView(dateLabel); root.addView(choose)

        listOf("Breakfast", "Lunch", "Dinner").forEach { meal ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, 12, 0, 12)
            }
            val label = TextView(this).apply {
                text = "$meal  •  5.80 QAR"; textSize = 17f
                setTextColor(0xFF17211B.toInt())
            }
            row.addView(label, LinearLayout.LayoutParams(0, -2, 1f))
            val minus = Button(this).apply {
                text = "−"; setOnClickListener { setCount(meal, count(meal)-1); render() }
            }
            val number = TextView(this).apply {
                text = count(meal).toString(); textSize = 20f; gravity = Gravity.CENTER
            }
            val plus = Button(this).apply {
                text = "+"; setOnClickListener { setCount(meal, count(meal)+1); render() }
            }
            row.addView(minus); row.addView(number); row.addView(plus)
            root.addView(row)
        }
        val dayMeals = listOf("Breakfast","Lunch","Dinner").sumOf { count(it) }
        dailySummary = text("Today's total: $dayMeals meals  •  ${money(dayMeals)}", 18f, true)
        root.addView(dailySummary)
        monthlySummary = text("", 18f, true)
        root.addView(monthlySummary)
        history = text("", 14f)
        root.addView(history)
        val export = Button(this).apply {
            text = "Share monthly CSV report"
            setOnClickListener { shareCsv() }
        }
        root.addView(export)
        val scroll = ScrollView(this).apply { addView(root) }
        setContentView(scroll)
        dateLabel.text = "Selected date: $selected"
        updateMonth()
    }

    private fun updateMonth() {
        val month = selected.substring(0,7)
        var total = 0
        val lines = mutableListOf("Date,Breakfast,Lunch,Dinner,Total Meals,Total QAR")
        val parts = month.split("-")
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, parts[0].toInt())
            set(Calendar.MONTH, parts[1].toInt() - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val days = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        for (d in 1..days) {
            val date = "$month-${String.format(Locale.US, "%02d", d)}"
            val b = prefs.getInt(key(date,"Breakfast"),0)
            val l = prefs.getInt(key(date,"Lunch"),0)
            val n = prefs.getInt(key(date,"Dinner"),0)
            val meals = b+l+n
            if (meals > 0) {
                total += meals
                lines.add("$date,$b,$l,$n,$meals,${String.format(Locale.US,"%.2f",meals*rate)}")
            }
        }
        monthlySummary.text = "Monthly total: $total meals  •  ${money(total)}"
        history.text = if (lines.size == 1) "No meals recorded this month yet." else lines.drop(1).joinToString("\n")
        csvCache = lines.joinToString("\n")
    }

    private var csvCache = ""
    private fun shareCsv() {
        val send = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(android.content.Intent.EXTRA_SUBJECT, "My mess meals - ${selected.substring(0,7)}")
            putExtra(android.content.Intent.EXTRA_TEXT, csvCache)
        }
        startActivity(android.content.Intent.createChooser(send, "Share monthly report"))
    }
}
