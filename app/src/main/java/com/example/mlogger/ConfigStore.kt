package com.example.mlogger

import android.content.Context
import android.util.Log
import androidx.core.R


/**
 * Класс для хранения данных конфигурации
 * @param maxId - значение максимального id записи (автоматическое назначение id)
 * @param listFreight - список активных фрахтов (загружен, но не разгружен)
 */
class ConfigStore (
    var maxId: Int,
    var listFreight: List<String>
)

/**
 * Функция проверки наличия файла mlogger.cnf
 * При наличии файла - чтение данных из него и создание объекта ConfigStore
 * При отсутствии файла - подготовка данных для объекта ConfigStore, создание объекта и запись его в файл
 */
fun checkConfig(context: Context, fileName: String, arr: ArrayList<RecordString>) {
    //1. Проверка наличия файла mlogger.cnf
    if (context.getFileStreamPath(fileName).exists()) {
        // Файл существует
        //1.1 Действия при наличии файла
        prLog("Файл ${fileName} существует", null)

    } else {
        prLog("Файл ${fileName} не существует", null)
        //1.2. Действия при отсутствии файла
        // собираем информацию для конфигурации
        collectConfigData(arr)
    }

}

/**
 * Фунция подготовки данных и создания экземпляра ConfigStore
 * получаемы данные для файла конфигурации и экземпляра ConfigStore:
 * @param maximalId - максимальный id
 * @param loadNumbers - массив незавершенных загрузок
 */
fun collectConfigData(arr: ArrayList<RecordString>) {
    var maximalId: Int = 0
    var currentId: Int = 0
    var currentEvent: String
    var loadNumbers = ArrayList<String>() // номер загрузки
    var shortArr: List<String>

    for (i in 0..arr.size - 1) {
        prLog("======= i = ", i)
        currentId = arr.get(i).id
        if (currentId > maximalId) {
            maximalId = currentId
        }
        currentEvent = arr.get(i).eventStr

        shortArr = currentEvent.split("#")
        // Если это погрузка - добавляем ее в массив загрузок
        if ((shortArr.size == 2) and (shortArr[0].equals("П"))) {
            prLog("это погрузка: ", shortArr)
            prSep("добавляем этот номер в массив погрузок")
            loadNumbers.add(shortArr[1])
            printLoadNumbers(loadNumbers)
        }
        // Если это разгрузка - ищем ее в массиве загрузок и удаляем из массива
        if ((shortArr.size == 2) and (shortArr[0].equals("Р"))) {
            prSep("побежали по массиву в поиске погрузок")
            for (n in loadNumbers.indices) {
                prSep("ищем погрузку с номером, совпадающим с номером разгрузки:")
                if (loadNumbers[n].equals(shortArr[1]))
                 {
                    prSep(" Погнали удалять!")
                    loadNumbers.removeAt(n)
                }
            }
        }
        printLoadNumbers(loadNumbers)
    }
    //?????????? Тестовая распечатка loadNumbers
    printLoadNumbers(loadNumbers)

}

fun printLoadNumbers(arr: ArrayList<String>) {
    prSep(" ?????????? сейчас loadNumbers содержит количество записей: ${arr.size}")
    for (id in arr.indices) {
        prLog("${id}:    ", arr.get(id))
    }
}


//fun loadFrom(context: Context, fileName: String): ArrayList<RecordString> {
//    context.openFileInput(fileName).bufferedReader().use { reader ->
//        var line: String?
//        var arrStr: List<String>
//        var arr = ArrayList<RecordString>()
//
//        val file = context.getFileStreamPath(fileName)
//        while (true) {
//            line = reader.readLine()
//            if (line == null) break
//// вызов функции парсинга и создания объекта RecordString, добавление его в arr
//            arr.add(parsAndPut(line))
//        }
//        return arr
//    }
//}