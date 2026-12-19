package com.example.mlogger

import android.content.Context
import android.content.Context.MODE_APPEND
import android.content.Context.MODE_PRIVATE
import android.widget.Button
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Функция сохранения массива в текстовый файл
 */
fun uploadTo(context: Context, fileName: String, arr: ArrayList<RecordString>){
    context.openFileOutput(fileName, MODE_PRIVATE).bufferedWriter().use { writer ->
        for (item in arr) {
            writer.write("${item.id};${item.dateStr};${item.timeStr};${item.kmStr};" +
                    "${item.rrdStr};${item.eventStr};${item.descriptionStr}")
            writer.newLine()
        }
    }
}

/**
 * Функция загрузки массива из текстового файла
 */
fun loadFrom(context: Context, fileName: String): ArrayList<RecordString> {
    context.openFileInput(fileName).bufferedReader().use { reader ->
        var line: String?
        var arrStr: List<String>
        var arr = ArrayList<RecordString>()

        val file = context.getFileStreamPath(fileName)
        while (true) {
            line = reader.readLine()
            if (line == null) break
// вызов функции парсинга и создания объекта RecordString, добавление его в arr
            arr.add(parsAndPut(line))
        }
        return arr
    }
}
    /**
     * Функция парсинга строк из загруженного файла и заполнения array_of_records
     */
    fun parsAndPut(str: String): RecordString {
        var arr = str.split(";")
        var rStr: RecordString
            rStr = RecordString(arr.get(0).toInt(),
            arr.get(1).trim(),
            arr.get(2).trim(),
            arr.get(3).trim(),
            arr.get(4).trim(),
            arr.get(5).trim(),
            arr.get(6).trim())
        return rStr
    }
/**
 * Функция написания обработчиков простых текстовых кнопок
 */
fun writeMeButton(context: Context, fileName: String, id: String, name: String){
    context.openFileOutput(fileName, MODE_PRIVATE).bufferedWriter().use { writer ->
        writer.write("// Обработчик нажатия кнопки '${name}' (${id})")
        writer.newLine()
        writer.write("val ${id} = findViewById<Button>(R.id.${id})")
        writer.newLine()
        writer.write("${id}.setOnClickListener {")
        writer.newLine()
        writer.write("prLog(\"*************** ${id}  *******\")")
        writer.newLine()
        writer.write("var text: String = etMultiLine.text.toString()")
        writer.newLine()
        writer.write("text = text + \" ${name}\"")
        writer.newLine()
        writer.write("etMultiLine.setText(text)")
        writer.newLine()
        writer.write("}")
        writer.newLine()
        writer.write("// завершение. Обработчик нажатия кнопки '${name}' ${id}\"")
        writer.newLine()
    }
}
/**
 * Функция сохранения логов в текстовый файл
 */
fun logSave(context: Context, fileName: String, str: String, module: String){
    context.openFileOutput(fileName, MODE_APPEND).bufferedWriter().use { writer ->
        val dateFormat = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
        val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        var timeStr = timeFormat.format(Date())
        var dateStr = dateFormat.format(Date())
        var s = str
        s = "${dateStr}, ${timeStr}, ${module}: ${s}"
        writer.write(s)
        writer.newLine()
    }
}