package com.example.calculator2

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.util.Stack // для дужок

class MainActivity : AppCompatActivity() {

    private lateinit var tvResult: TextView //
    private var expression = "" // рядок який вводить користувач

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvResult = findViewById(R.id.tvResult)

        val buttons = listOf(
            R.id.button0, R.id.button1, R.id.button2, R.id.button3,
            R.id.button4, R.id.button5, R.id.button6, R.id.button7,
            R.id.button8, R.id.button9, R.id.buttoneplus, R.id.buttonminus,
            R.id.buttonmultiply, R.id.buttondivide, R.id.buttonls,
            R.id.buttonrs
        )

        //обробка натискань
        for (id in buttons) {
            findViewById<Button>(id).setOnClickListener {
                val text = (it as Button).text.toString()

                //заборона подвійних операторів
                if (expression.isNotEmpty()) {
                    val last = expression.last()
                    if (isOperator(last) && isOperator(text.first())) {
                        return@setOnClickListener // ігнорує повтор
                    }
                }

                expression += text
                tvResult.text = expression
            }
        }

        //С
        findViewById<Button>(R.id.buttonC).setOnClickListener {
            expression = ""
            tvResult.text = "0"
        }

        //=
        findViewById<Button>(R.id.buttonequal).setOnClickListener {
            try {
                val result = evaluateExpression(expression)
                tvResult.text = result.toString()
                expression = result.toString()
            } catch (e: Exception) {
                tvResult.text = "Error"
            }
        }
    }

    private fun isOperator(ch: Char): Boolean {
        return ch in listOf('+', '-', '*', '/')
    }

    private fun evaluateExpression(expr: String): Double {
        val cleanExpr = expr.replace("×", "*")//????
        if (cleanExpr.isEmpty()) throw IllegalArgumentException("Empty expression")
        return calculateWithBrackets(cleanExpr)
    }

    private fun calculateWithBrackets(expr: String): Double {
        val stack = Stack<Char>()
        var currentExpr = ""
        var i = 0

        while (i < expr.length) {
            val ch = expr[i]
            if (ch == '(') {
                stack.push(ch)
                var j = i + 1
                var depth = 1
                while (j < expr.length && depth > 0) {
                    if (expr[j] == '(') depth++
                    if (expr[j] == ')') depth--
                    j++
                }
                if (depth != 0) throw IllegalArgumentException("Unbalanced brackets")

                // обчислюємо вираз усередині дужок
                val inside = expr.substring(i + 1, j - 1)
                val value = calculateWithBrackets(inside)
                currentExpr += value.toString()
                i = j - 1 // пропускаємо закриту дужку
            } else if (ch != ')') {
                currentExpr += ch
            }
            i++
        }
        return simpleCalculate(currentExpr)
    }

    private fun simpleCalculate(expr: String): Double {
        val parts = mutableListOf<Double>() // числа
        val ops = mutableListOf<Char>()     // оператори
        var num = ""
        var i = 0

        while (i < expr.length) {
            val ch = expr[i]

            // мінус перед цифрою
            if (ch == '-' && (i == 0 || expr[i - 1] in "+-*/(")) {
                num += ch // якщо мінус на початку або після оператора — це частина числа
            }
            else if (ch.isDigit() || ch == '.') {
                num += ch
            }
            else if (ch in "+-*/") {
                if (num.isNotEmpty()) {
                    parts.add(num.toDouble())
                    num = ""
                }
                ops.add(ch)
            }
            i++
        }
        if (num.isNotEmpty()) parts.add(num.toDouble())

        if (parts.isEmpty()) return 0.0
        if (parts.size <= ops.size) return parts.lastOrNull() ?: 0.0

        var j = 0
        while (j < ops.size) {
            if (ops[j] == '*' || ops[j] == '/') {
                if (ops[j] == '/' && parts[j + 1] == 0.0) {
                    throw ArithmeticException("Division by zero")
                }
                val res = if (ops[j] == '*') parts[j] * parts[j + 1] else parts[j] / parts[j + 1]
                parts[j] = res
                parts.removeAt(j + 1)
                ops.removeAt(j)
            } else j++
        }

        var result = parts[0]
        for (k in ops.indices) {
            when (ops[k]) {
                '+' -> result += parts[k + 1]
                '-' -> result -= parts[k + 1]
            }
        }

        return result
    }
}
