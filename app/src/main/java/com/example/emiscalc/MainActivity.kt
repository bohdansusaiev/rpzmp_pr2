package com.yourusername.emissioncalculator

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.card.MaterialCardView
import com.google.android.material.textfield.TextInputEditText

class MainActivity : AppCompatActivity() {

    // UI Elements
    private lateinit var taskSelector: RadioGroup
    private lateinit var radioTask1: RadioButton
    private lateinit var radioTask2: RadioButton

    private lateinit var task1Container: LinearLayout
    private lateinit var task2Container: LinearLayout

    private lateinit var btnCalculate: Button
    private lateinit var resultsCard: MaterialCardView
    private lateinit var tvResults: TextView

    // Task 1 inputs
    private lateinit var editH: TextInputEditText
    private lateinit var editC: TextInputEditText
    private lateinit var editO: TextInputEditText
    private lateinit var editS: TextInputEditText
    private lateinit var editW: TextInputEditText
    private lateinit var editA: TextInputEditText
    private lateinit var editV: TextInputEditText

    // Task 2 inputs
    private lateinit var editCoal: TextInputEditText
    private lateinit var editMazut: TextInputEditText
    private lateinit var editGas: TextInputEditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        setupListeners()
    }

    private fun initViews() {
        taskSelector = findViewById(R.id.taskSelector)
        radioTask1 = findViewById(R.id.radioTask1)
        radioTask2 = findViewById(R.id.radioTask2)

        task1Container = findViewById(R.id.task1Container)
        task2Container = findViewById(R.id.task2Container)

        btnCalculate = findViewById(R.id.btnCalculate)
        resultsCard = findViewById(R.id.resultsCard)
        tvResults = findViewById(R.id.tvResults)

        // Task 1 inputs
        editH = findViewById(R.id.editH)
        editC = findViewById(R.id.editC)
        editO = findViewById(R.id.editO)
        editS = findViewById(R.id.editS)
        editW = findViewById(R.id.editW)
        editA = findViewById(R.id.editA)
        editV = findViewById(R.id.editV)

        // Task 2 inputs
        editCoal = findViewById(R.id.editCoal)
        editMazut = findViewById(R.id.editMazut)
        editGas = findViewById(R.id.editGas)
    }

    private fun setupListeners() {
        taskSelector.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.radioTask1 -> showTask(1)
                R.id.radioTask2 -> showTask(2)
            }
            resultsCard.visibility = View.GONE
        }

        btnCalculate.setOnClickListener {
            calculate()
        }
    }

    private fun showTask(taskNumber: Int) {
        task1Container.visibility = if (taskNumber == 1) View.VISIBLE else View.GONE
        task2Container.visibility = if (taskNumber == 2) View.VISIBLE else View.GONE
    }

    private fun calculate() {
        when {
            radioTask1.isChecked -> calculateTask1()
            radioTask2.isChecked -> calculateTask2()
        }
    }

    private fun calculateTask1() {
        try {
            val h = editH.text.toString().toDoubleOrNull()
            val c = editC.text.toString().toDoubleOrNull()
            val o = editO.text.toString().toDoubleOrNull()
            val s = editS.text.toString().toDoubleOrNull()
            val w = editW.text.toString().toDoubleOrNull()
            val a = editA.text.toString().toDoubleOrNull()
            val v = editV.text.toString().toDoubleOrNull()

            if (h == null || c == null || o == null || s == null ||
                w == null || a == null || v == null) {
                showError("Будь ласка, заповніть всі поля коректними числами")
                return
            }

            val nt = 40.40
            val kf = (100 - w - a) / 100

            val hr = h * kf
            val cr = c * kf
            val sr = s * kf

            val vr = v * (100 - 2) / 100
            val ar = a * (100 - 2) / 100
            val or = o * (100 - 0.2 - 0.015) / 100

            val qri = (nt * ((100 - w - ar) / 100)) - 0.025 * w

            val results = """
                ЗАВДАННЯ №1 - Результати розрахунку:
                
                H^г = ${formatNumber(hr)} %
                C^г = ${formatNumber(cr)} %
                O^г = ${formatNumber(or)} %
                S^г = ${formatNumber(sr)} %
                V^г = ${formatNumber(vr * 100)} мг/кг
                W^г = $w %
                A^г = ${formatNumber(ar)} %
                Q^г_н = ${formatNumber(qri)} МДж/кг
                
                ───────────────────────────
                Вхідні дані:
                Вуглець (H): $h %
                Водень (C): $c %
                Кисень (O): $o %
                Сірка (S): $s %
                Вологість (W): $w %
                Зола (A): $a %
                Ванадій (V): $v %
            """.trimIndent()

            showResults(results)

        } catch (e: Exception) {
            showError("Помилка розрахунку: ${e.message}")
        }
    }

    private fun calculateTask2() {
        try {
            var coalAmount = editCoal.text.toString().toDoubleOrNull() ?: 0.0
            var mazutAmount = editMazut.text.toString().toDoubleOrNull() ?: 0.0
            var gasAmount = editGas.text.toString().toDoubleOrNull() ?: 0.0

            val efficiencyFactor = 0.985

            // Константи для вугілля
            val coalFactor = 1.5
            val coalEmissionRate = 0.8
            val coalEmissionConst = 25.20
            val coalHeatValue = 20.47

            // Константи для мазуту
            val mazutFactor = 0.0
            val mazutEmissionRate = 1.0
            val mazutEmissionConst = 0.15
            val mazutHeatValue = 40.40

            // Розрахунок коефіцієнтів емісії
            val coalEmissionCoeff = (1e6 / coalHeatValue) * coalEmissionRate *
                    (coalEmissionConst / (100 - coalFactor)) *
                    (1 - efficiencyFactor)

            val mazutEmissionCoeff = (1e6 / mazutHeatValue) * mazutEmissionRate *
                    (mazutEmissionConst / (100 - mazutFactor)) *
                    (1 - efficiencyFactor)

            val gasEmissionCoeff = 0.0

            // Розрахунок емісій
            val coalEmission = (coalEmissionCoeff * coalAmount) / 1e6
            val mazutEmission = (mazutEmissionCoeff * mazutAmount) / 1e6
            val gasEmission = 0.0

            val results = """
                ЗАВДАННЯ №2 - Результати розрахунку:
                
                ВУГІЛЛЯ:
                Коефіцієнт: ${formatNumber(coalEmissionCoeff)} г/ГДж
                Емісія: ${formatNumber(coalEmission)} т
                
                МАЗУТ:
                Коефіцієнт: ${formatNumber(mazutEmissionCoeff)} г/ГДж
                Емісія: ${formatNumber(mazutEmission)} т
                
                ПРИРОДНИЙ ГАЗ:
                Коефіцієнт: ${formatNumber(gasEmissionCoeff)} г/ГДж
                Емісія: ${formatNumber(gasEmission)} т
                
                ───────────────────────────
                Вхідні дані:
                Вугілля: $coalAmount т
                Мазут: $mazutAmount т
                Природний газ: $gasAmount м³
                
                Примітка: При спалюванні природного
                газу тверді частинки відсутні
            """.trimIndent()

            showResults(results)

        } catch (e: Exception) {
            showError("Помилка розрахунку: ${e.message}")
        }
    }

    private fun showResults(text: String) {
        tvResults.text = text
        resultsCard.visibility = View.VISIBLE

        findViewById<ScrollView>(R.id.mainScrollView)?.post {
            findViewById<ScrollView>(R.id.mainScrollView)?.fullScroll(View.FOCUS_DOWN)
        }
    }

    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    private fun formatNumber(value: Double): String {
        return when {
            value >= 1000 -> String.format("%.2f", value)
            value >= 1 -> String.format("%.4f", value)
            else -> String.format("%.6f", value)
        }
    }
}