package com.example.mlogger

import android.content.Context
import android.content.Context.MODE_PRIVATE
import android.util.Log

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
