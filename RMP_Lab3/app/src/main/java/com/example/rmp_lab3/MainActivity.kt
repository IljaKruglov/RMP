package com.example.rmp_lab3

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private var weightEditText: EditText? = null
    private var heightEditText: EditText? = null
    private var bmiTextView: TextView? = null
    private var categoryTextView: TextView? = null
    private var calculateButton: Button? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        weightEditText = findViewById<EditText>(R.id.weightEditText)
        heightEditText = findViewById<EditText>(R.id.heightEditText)
        bmiTextView = findViewById<TextView>(R.id.bmiTextView)
        categoryTextView = findViewById<TextView>(R.id.categoryTextView)
        calculateButton = findViewById<Button>(R.id.calculateButton)

        calculateButton!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                try {
                    val weight = weightEditText!!.getText().toString()
                        .toDouble() //получаем значение веса от пользователя
                    val height = heightEditText!!.getText().toString()
                        .toDouble() //получаем значение роста от пользователя

                    if (weight <= 0 || height <= 0) { //проверяем значения на корректность
                        bmiTextView!!.setText("Ошибка")
                        categoryTextView!!.setText("Введите корректные значения")
                        return
                    }

                    val heightInMeters = height / 100 //переводим сантиметры в метры
                    val bmi = weight / (heightInMeters * heightInMeters) //расчёт индекса массы тела

                    val bmiFormatted = String.format(
                        "%.2f",
                        bmi
                    ) //форматирование значения ИМТ до 2-х знаков после запятой
                    bmiTextView!!.setText(bmiFormatted) //вывод значения ИМТ пользователю

                    val category: String?
                    if (bmi < 18.5) { // определение категории ИМТ с помощью классификации
                        category = getString(R.string.underweight)
                    } else if (bmi < 25) {
                        category = getString(R.string.normal)
                    } else if (bmi < 30) {
                        category = getString(R.string.overweight)
                    } else {
                        category = getString(R.string.obesity)
                    }
                    categoryTextView!!.setText(category)
                } catch (e: NumberFormatException) {
                    bmiTextView!!.setText("Ошибка")
                    categoryTextView!!.setText("Введите числа")
                }
            }
        })
    }
}