package com.assignment.scientificcalculator

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.util.Stack

class MainActivity : AppCompatActivity() {
    private var tvDisplay: TextView? = null
    private var tvResult: TextView? = null
    private var scientificKeypad: View? = null
    private var matrixLayout: View? = null
    private var btnToggleMatrix: Button? = null
    private var isMatrixMode = false
    private val expression: StringBuilder = StringBuilder()

    // Matrix input elements
    private var m00: EditText? = null
    private var m01: EditText? = null
    private var m10: EditText? = null
    private var m11: EditText? = null

    @Override
    protected fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // UI Initialization
        tvDisplay = findViewById(R.id.tvDisplay)
        tvResult = findViewById(R.id.tvResult)
        scientificKeypad = findViewById(R.id.scientificKeypad)
        matrixLayout = findViewById(R.id.matrixLayout)
        btnToggleMatrix = findViewById(R.id.btnToggleMatrix)

        m00 = findViewById(R.id.m00)
        m01 = findViewById(R.id.m01)
        m10 = findViewById(R.id.m10)
        m11 = findViewById(R.id.m11)

        setKeypadListeners()

        // Subsystem Switch Mechanism
        btnToggleMatrix.setOnClickListener({ v ->
            isMatrixMode = !isMatrixMode
            if (isMatrixMode) {
                scientificKeypad.setVisibility(View.GONE)
                matrixLayout.setVisibility(View.VISIBLE)
                btnToggleMatrix.setText("Switch to Standard Mode")
            } else {
                matrixLayout.setVisibility(View.GONE)
                scientificKeypad.setVisibility(View.VISIBLE)
                btnToggleMatrix.setText("Switch to Matrix Mode")
            }
        })

        findViewById(R.id.btnCalcMatrix).setOnClickListener({ v -> computeMatrixDeterminant() })
    }

    private fun setKeypadListeners() {
        val numberIds = intArrayOf(
            R.id.btn0,
            R.id.btn1,
            R.id.btn2,
            R.id.btn3,
            R.id.btn4,
            R.id.btn5,
            R.id.btn6,
            R.id.btn7,
            R.id.btn8,
            R.id.btn9,
            R.id.btnDot
        )
        val numListener: View.OnClickListener = View.OnClickListener { v ->
            val b: Button = v as Button
            expression.append(b.getText().toString())
            tvDisplay.setText(expression.toString())
        }
        for (id in numberIds) findViewById(id).setOnClickListener(numListener)

        val opIds = intArrayOf(R.id.btnAdd, R.id.btnSub, R.id.btnMul, R.id.btnDiv)
        val opListener: View.OnClickListener = View.OnClickListener { v ->
            val b: Button = v as Button
            expression.append(" ").append(b.getText().toString()).append(" ")
            tvDisplay.setText(expression.toString())
        }
        for (id in opIds) findViewById(id).setOnClickListener(opListener)

        // Advanced mathematical functions
        val funcIds = intArrayOf(
            R.id.btnSin,
            R.id.btnCos,
            R.id.btnTan,
            R.id.btnSinh,
            R.id.btnCosh,
            R.id.btnTanh,
            R.id.btnLog,
            R.id.btnPerm,
            R.id.btnComb
        )
        val funcListener: View.OnClickListener = View.OnClickListener { v ->
            val b: Button = v as Button
            expression.append(b.getText().toString()).append(" ")
            tvDisplay.setText(expression.toString())
        }
        for (id in funcIds) findViewById(id).setOnClickListener(funcListener)

        findViewById(R.id.btnFact).setOnClickListener({ v ->
            expression.append("!")
            tvDisplay.setText(expression.toString())
        })

        findViewById(R.id.btnCLR).setOnClickListener({ v ->
            expression.setLength(0)
            tvDisplay.setText("")
            tvResult.setText("0")
        })

        findViewById(R.id.btnDEL).setOnClickListener({ v ->
            if (expression.length() > 0) {
                expression.deleteCharAt(expression.length() - 1)
                tvDisplay.setText(expression.toString())
            }
        })

        findViewById(R.id.btnEqual).setOnClickListener({ v -> evaluateExpression() })
    }

    private fun evaluateExpression() {
        try {
            val result = parseString(expression.toString())
            tvResult.setText(result)
        } catch (e: Exception) {
            tvResult.setText("Evaluation Error")
        }
    }

    private fun computeMatrixDeterminant() {
        try {
            val v00: Double = Double.parseDouble(m00.getText().toString())
            val v01: Double = Double.parseDouble(m01.getText().toString())
            val v10: Double = Double.parseDouble(m10.getText().toString())
            val v11: Double = Double.parseDouble(m11.getText().toString())

            // Determinant of 2x2 = (ad - bc)
            val det = (v00 * v11) - (v01 * v10)
            tvResult.setText("Det: " + det)
        } catch (e: NumberFormatException) {
            Toast.makeText(this, "Please fill all fields with valid numbers", Toast.LENGTH_SHORT)
                .show()
        }
    }

    // Mathematical String Parser Engine
    private fun parseString(input: String): String? {
        if (input.isEmpty()) return "0"
        val tokens: Array<String> = input.trim().split("\\s+")


        // Simple direct sequence tracking for calculations
        try {
            if (tokens.size == 2) {
                val func = tokens[0]
                val `val`: Double = Double.parseDouble(tokens[1])
                when (func) {
                    "sin" -> return String.valueOf(Math.sin(Math.toRadians(`val`)))
                    "cos" -> return String.valueOf(Math.cos(Math.toRadians(`val`)))
                    "tan" -> return String.valueOf(Math.tan(Math.toRadians(`val`)))
                    "sinh" -> return String.valueOf(Math.sinh(`val`))
                    "cosh" -> return String.valueOf(Math.cosh(`val`))
                    "tanh" -> return String.valueOf(Math.tanh(`val`))
                    "log" -> return String.valueOf(Math.log10(`val`))
                }
            }

            if (tokens.size == 3) {
                val a: Double = Double.parseDouble(tokens[0])
                val op = tokens[1]
                val b: Double = Double.parseDouble(tokens[2])
                when (op) {
                    "+" -> return String.valueOf(a + b)
                    "-" -> return String.valueOf(a - b)
                    "*" -> return String.valueOf(a * b)
                    "/" -> return if (b == 0.0) "Cannot divide by zero" else String.valueOf(a / b)
                    "nPr" -> return String.valueOf(factorial(a.toInt()) / factorial((a - b).toInt()))
                    "nCr" -> return String.valueOf(
                        factorial(a.toInt()) / (factorial(b.toInt()) * factorial(
                            (a - b).toInt()
                        ))
                    )
                }
            }

            if (input.endsWith("!")) {
                val `val`: Int = Integer.parseInt(input.replace("!", "").trim())
                return String.valueOf(factorial(`val`))
            }

            // Fallback default calculation execution pass
            return "Expression Unresolved"
        } catch (ex: Exception) {
            return "Error"
        }
    }

    private fun factorial(n: Int): Long {
        if (n < 0) return 0
        var fact: Long = 1
        for (i in 1..n) fact *= i.toLong()
        return fact
    }
}