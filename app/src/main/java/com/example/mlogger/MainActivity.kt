package com.example.mlogger

import android.graphics.Color
import android.icu.util.TimeZone
import android.os.Bundle
import android.util.Log
import android.view.MenuItem
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.google.android.material.navigation.NavigationView
import com.example.mlogger.R.id
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import java.sql.Time
import java.text.SimpleDateFormat
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity(), NavigationView.OnNavigationItemSelectedListener {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
//        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        var waitForAdd = false // переменная мгновенный/отложенный ввод данных
        var pressCount: Int = 0
        var textField: String = "" // переменная для отложенного ввода строки


        var array_of_records = ArrayList<RecordString>() // массив RecordString
// Считывание информации из файлов =============================================================================
        array_of_records = loadFrom(this, "mlogger.txt")
        var configStore = checkConfig(this, "mlogger.cfg", array_of_records)

        maximalId = configStore.maxId
        // Считывание информацнн из файлов, завершение =========================================================
        // Переменные для элементов вывода даты и времени
        val tvDate = findViewById<TextView>(R.id.tvDate)
        val tvTime = findViewById<TextView>(R.id.tvTime)

//        val now = Date()
// Создаем форматировщик даты-времени
        val dateFormat = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
        val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        var timeStr = timeFormat.format(Date())
        var dateStr = dateFormat.format(Date())


        // Проверка от ChatGPT------------------------------
        val now = Date()
        var timeStr1 = timeFormat.format(now)
        // Проверка от ChatGPT, завершение------------------------------

        tvDate.setText(dateFormat.format(now))
        tvTime.setText(timeFormat.format(now))

        val etMultiLine = findViewById<MyEditText>(R.id.etMultiLine) // переменная поля ввода
        val butAdd = findViewById<Button>(R.id.butAdd) // переменная кнопки "Добавить"

//        Тест. Проверка функции strParser(str: String?):RecordString
//        var testString = "28-11-2026, 11:03, 111111 км, ррд 01:00, заправка, прибыл"
//        etMultiLine.setText(testString)
//        var testRecordString = strParser(testString).toString()
//        strParser(testString)

        // Обработчик нажатия клавиши Enter в etMultiLine
//        etMultiLine.setOnEditorActionListener { v, actionId, event ->
//            prLog()
//            prLog("******* Всем на пол! Работает обработчик 'Enter' ******")
////            prLog("actionId", actionId)
////            etMultiLine.setText("\", 28-11-2026, 11:03, 111111 км, ррд 01:00, заправка, прибыл\"")
//            prLog("etMultiLine.text", etMultiLine.text)
//            var etMultiLineString: String = etMultiLine.text.toString()
//
//            val timeStr = timeFormat.format(Date())
//            val dateStr = dateFormat.format(Date())
//
//            var elRs: RecordString = pressAdd(timeStr, dateStr, etMultiLineString)
//            array_of_records.add(elRs)
//            printRecordString(elRs)
//            arrPrint(array_of_records)
//            configStore = collectConfigData(array_of_records)
//            printConfigStore(configStore)
//            true
//        }
        // Обработчик нажатия клавиши Enter в etMultiLine, завершение
        // Обработчик нажатия кнопки "Добавить"
        butAdd.setOnClickListener {
            // Увеличение счетчика нажатий "Добавить"
            pressCount++
            // Подготовка данных дата-время
            timeStr = timeFormat.format(Date())
            dateStr = dateFormat.format(Date())
            // Проверка, пустое ли поле ввода
            var etMultiLineString = etMultiLine.text.toString()
            if (etMultiLineString.isEmpty()) {
                etMultiLine.setBackgroundColor(Color.YELLOW)
                if (pressCount != 1) {
                    prLog("Добавляем пустую запись")
                    etMultiLineString = "пустая запись"
                    val elRs = pressAdd(timeStr, dateStr, etMultiLineString)
                    array_of_records.add(elRs)
                    printRecordString(elRs)
                    etMultiLine.setBackgroundColor(Color.YELLOW)
                    // Очистка поля
                    etMultiLine.text?.clear()
                    pressCount = 0
                }
            } else {
                prLog("Добавляем запись")
                val elRs = pressAdd(timeStr, dateStr, etMultiLineString)
                // Очистка поля
                etMultiLine.text?.clear()
                etMultiLine.setBackgroundColor(Color.WHITE)
                array_of_records.add(elRs)
                printRecordString(elRs)
                pressCount = 0
            }
            arrPrint(array_of_records)
        }


        // Обработчик нажатия кнопки "Добавить", завершение

//======= 1 Тестовый обработчик клавиши Enter
//        etMultiLine.setOnKeyListener { _, keyCode, event ->
//
//            Log.d("!!!!!!   TEST", "KEY: code=$keyCode, action=${event.action}")
//
//            false
//        }

//======= 1 Тестовый обработчик клавиши Enter, завершение

//======= 2 Тестовый обработчик клавиши Enter
        etMultiLine.onEnterPressed = {
            prLog()
            prLog("****** Всем на пол! Работает Enter! ******")

            val etMultiLineString = etMultiLine.text.toString()

            val timeStr = timeFormat.format(Date())
            val dateStr = dateFormat.format(Date())

            val elRs = pressAdd(timeStr, dateStr, etMultiLineString)

// Добавляем запись в массив записей
            array_of_records.add(elRs)
            // Очистка поля
            etMultiLine.text?.clear()

            printRecordString(elRs)
            arrPrint(array_of_records)

            configStore = collectConfigData(array_of_records)
            printConfigStore(configStore)
        }
//======= 2 Тестовый обработчик клавиши Enter, завершение

        var listView: ListView? = null

        listView = findViewById(id.lvArray)






//        temporaryPlug(array_of_records)
//checkConfig()

//        printConfigStore(configStore)

//        arrPrint(array_of_records)
        //??????? временная процедура заполнения массива
//        temporaryPlug(array_of_records)

        // объявление переменной - меню nav_view
        var nav_view = findViewById<NavigationView>(R.id.nav_view)

        // назначаем объект работы листенера - nav-view
        nav_view.setNavigationItemSelectedListener(this) // в данном случае this обозначает,
        // что листенер будет слушать данный класс

    // ---------- Адаптер ListWiew
        val adapter = ArrayAdapter(
            this,
            R.layout.item_record,
            R.id.tvRecord,
            makeStringArray(array_of_records)
        )

        listView?.adapter = adapter
        // ---- обработка нажатий на элемент listView ----
        listView?.setOnItemClickListener{parent, view, position, id ->

//            Toast.makeText(this, "Pressed item position : $position", Toast.LENGTH_SHORT).show()
//            Toast.makeText(this, "Position: $position, ID: $id", Toast.LENGTH_SHORT).show()
//            Toast.makeText(this, "Position: ${parent.count.toString()}, ID: $id", Toast.LENGTH_SHORT).show()

            Toast.makeText(this, "Pressed item position : ${array_of_records.get(position).id}", Toast.LENGTH_SHORT).show()


        }

// Сохранение в файл
        uploadTo(this, "mlogger.txt", array_of_records)

    }



    /**
     * Временная процедура, заполнение массива array_of_records из RecordString данными  */
    fun temporaryPlug(arr: ArrayList<RecordString>) {
        Log.d("TEST", "Start of plug")
        arr.add(RecordString(1, "28-11-2026", "11:03","111111","01:00","подъем", "состоялся"))
        arr.add(RecordString(2, "28-11-2026", "11:04","111111","01:00","П#28112026", "прибыл"))
        arr.add(RecordString(3, "28-11-2026", "11:06","111111","01:00","Р#28112026", "убыл"))
        arr.add(RecordString(374, "28-11-2026", "11:13","111111","01:00","зубы", "проигнорил"))
        arr.add(RecordString(5, "29-11-2026", "12:03","111111","01:00","П#29112026", "прибыл"))
        arr.add(RecordString(6, "29-11-2026", "13:08","111111","01:00","подъем", "состоялся"))
        arr.add(RecordString(7, "29-11-2026", "13:24","111111","01:00","Р#29112026", "убыл"))
        arr.add(RecordString(8, "29-11-2026", "14:06","111111","01:00","жопу", "почесал"))
        arr.add(RecordString(9, "30-11-2026", "14:13","111111","01:00","П#30112026", "прибыл"))
        arr.add(RecordString(10, "30-11-2026", "16:03","111111","01:00","Р#30112026", "убыл"))
//        arrPrint(arr)
    }

    /**
     * Функция распечатки в Logcat текущего состояния массива array_of_records
     */
    fun arrPrint(arr: ArrayList<RecordString>) {
        Log.d("TEST", "================== Распечатка из fun arrPrint()  =================================")
        Log.d("TEST", "Size of array_of_records = ${arr.size}")
        for (i in arr.indices) {
            Log.d("TEST", "i = $i --> "
                   + "${arr.get(i).id.toString()}, "
                    + "${arr.get(i).dateStr.toString()}, "
                    + "${arr.get(i).timeStr.toString()}, "
                    + "${arr.get(i).kmStr.toString()}, "
                    + "${arr.get(i).rrdStr.toString()}, "
                    + "${arr.get(i).eventStr.toString()}, "
                    + "${arr.get(i).descriptionStr.toString()}, "
            )
        }

        Log.d("TEST", "================== Конец распечатки ============================")
    }

    /**
     * Функция преобразования строки в объект RecordString
     */


    /**
     * Функция-листенер, возвращающая id выбранной опции меню nav_view
     */
    override fun onNavigationItemSelected(item: MenuItem): Boolean {

        when(item.itemId) {
            R.id.id_save -> Toast.makeText(this, "Pressed id_save", Toast.LENGTH_SHORT).show()
            R.id.id_clear -> Toast.makeText(this, "Pressed id_clear", Toast.LENGTH_SHORT).show()
        }
        return true
    }

    /**
     * Функция преобразования данных каждого экземпляра RecordString в одну строковую переменную
     */
    fun makeStringArray(arr: ArrayList<RecordString>) : ArrayList<String> {
//        var recordsArr = arr
        var strArr = ArrayList<String>()
        var str: String
        for (i in 0..arr.size-1) {
            str = "id: " + arr.get(i).id.toString()
            str = str + "   " + arr.get(i).timeStr
            str = str + "   " + arr.get(i).kmStr
            str = str + "   " + arr.get(i).rrdStr
            str = str + "   " + arr.get(i).eventStr
            str = str + "   " + arr.get(i).descriptionStr
            strArr.add(str)

//            Log.d("TEST", "i ${i}:   ${strArr.get(i)}")
//            Log.d("TEST", str)
        }
//        Log.d("TEST", "///////  закончили перобразовывать в строку")
        return strArr
    }
}

/**
 * Функция написания логов в Logcat
 */
//fun prLog(str:String?,value: Any?) {
//    if (value != null) {
//        Log.d("TEST", "-----/ $str = $value")
//    } else {
//        Log.d("TEST", "==================================================================")
//    }
//}
fun prLog(str: String? = null, value: Any? = null) {
    if (str == null && value == null) {
        Log.d("TEST", "==================================================================")
    } else if (value == null) {
        Log.d("TEST", "-----/ $str")
    } else {
        Log.d("TEST", "-----/ $str = $value")
    }
}

fun prSep(str:String?) {
    if (str != null) {
        Log.d("TEST", "-----/  $str")
    } else {
        Log.d("TEST", "==================================================================")
    }
}