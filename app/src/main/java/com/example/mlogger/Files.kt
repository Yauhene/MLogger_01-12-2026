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
            writer.write("${item.id};${item.dateStr};${item.timeStr};${item.eventStr};${item.descriptionStr}")
            writer.newLine()
        }
    }
}

/**
 * Функция загрузки массива из текстового файла
 */
fun loadFrom(context: Context, fileName: String): ArrayList<RecordString> {
    Log.d("TEST", "&&&&   start of loading")
    context.openFileInput(fileName).bufferedReader().use { reader ->
        var line: String?
        var arrStr: List<String>
        var arr = ArrayList<RecordString>()

        val file = context.getFileStreamPath(fileName)

        //            Проверки всяко-разно по файлу
        Log.d("TEST", "PATH = ${file.absolutePath}")
        Log.d("TEST", "EXISTS = ${file.exists()}")
        Log.d("TEST", "SIZE = ${file.length()}")
        Log.d("TEST", "CAN READ = ${file.canRead()}")
        Log.d("TEST", "цикл пошел")
        var count: Int = 0
        while (true) {

            line = reader.readLine()
            arrStr = line.split(";")

            // Печатаем содержимое arrStr
//            printList(arrStr)

            arr.add(
                RecordString(
                    arrStr[0].toInt(),
                    arrStr[1].trim(),
                    arrStr[2].trim(),
                    arrStr[3].trim(),
                    arrStr[4].trim()
                )
            )
            Log.d("TEST", "--- print arr from loadFrom() in while()")
            Log.d("TEST", "arr[${count}] : ${arr.get(count).id}," +
                    "${arr.get(count).dateStr}," +
                    "${arr.get(count).timeStr}," +
                    "${arr.get(count).eventStr}," +
                    "${arr.get(count).descriptionStr},")

//            Log.d("TEST", "line = ${line}")
//            Log.d("TEST", "arr.size = ${arr.size}")
            if (line == null) break
            count++
        }
//        Log.d("TEST", "arr.size = ${arr.size}")
//        Log.d("TEST", "arr.get(9).id.toString() = ${arr[9].id.toString()}")

        // --- print arr from loadFrom()
        Log.d("TEST", "--- print arr from loadFrom()")
            for (i in arr.indices) {
                Log.d("TEST", "i = $i --> "
                        + "${arr.get(i).id.toString()}, "
                        + "${arr.get(i).dateStr.toString()}, "
                        + "${arr.get(i).timeStr.toString()}, "
                        + "${arr.get(i).eventStr.toString()}, "
                        + "${arr.get(i).descriptionStr.toString()}, "
            )
        }
        return arr
    }
}
    /**
     * Функция парсинга строк из загруженного файла и заполнения array_of_records
     */
//    fun parsAndPut(str: String): RecordString {
//        var arr = str.split(";")
//        var rStr RecordString
//            rStr = RecordString(arr.get(0).toInt(),
//            arr.get(1).toString().trim(),
//            arr.get(2).toString().trim(),
//            arr.get(3).toString().trim(),
//            arr.get(4).toString().trim())
//        return rStr
//    }
//    /**
//     *
//     * */
//    fun printList(list: List<String>) {
////        for (i in list.indices) {
////            Log.d("TEST", "элемент ${i}: ${list.get(0)}, ${list.get(0)}, ${list.get(0)},${list.get(0)},${list.get(0)")
////        }
//    }
//
/**
 * Функция распечатки элемента коллекции List
 */
fun printList(list: List<String>) {
        for (i in list.indices) {
            Log.d("TEST", "элемент ${i}: ${list.get(0)}, " +
                    "${list.get(1)}, " +
                    "${list.get(2)}," +
                    "${list.get(3)}," +
                    "${list.get(4)}")
        }
    }