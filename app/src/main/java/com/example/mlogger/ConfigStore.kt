package com.example.mlogger

import android.content.Context
import android.util.Log
import androidx.core.R
import com.google.gson.Gson
import java.io.File
import kotlin.jvm.java


/**
 * Класс для хранения данных конфигурации
 * @param maxId - значение максимального id записи (автоматическое назначение id)
 * @param listFreight - список активных фрахтов (загружен, но не разгружен)
 */
class ConfigStore (
    var maxId: Int,
    var listFreight: List<String>,
    var gpsConfigured: Boolean = false
)

/**
 * Функция проверки наличия файла mlogger.cnf
 * При наличии файла - чтение данных из него и создание объекта ConfigStore
 * При отсутствии файла - подготовка данных для объекта ConfigStore, создание объекта и запись его в файл
 */
fun checkConfig(context: Context, fileName: String, arr: ArrayList<RecordString>): ConfigStore {
    var conf_Data: ConfigStore?
    //1. Проверка наличия файла mlogger.cnf
    if (context.getFileStreamPath(fileName).exists() && (fileName.length > 0)) {
        // Файл существует
        //1.1 Действия при наличии файла
//        prLog("Файл ${fileName} существует", null)
//        prLog("Path:  ", context.getFileStreamPath(fileName).absolutePath)
//        prSep("из fun fun checkConfig()")
        conf_Data = fromJson(context, "mlogger.cfg")
//        prSep("из fun fun checkConfig()")
    } else {
//        prLog("Файл ${fileName} не существует", null)
        //1.2. Действия при отсутствии файла
        // собираем информацию для конфигурации
        conf_Data = collectConfigData(arr, false)

        // место для toJson()(conf_Data)
        var strJSON = toJson(context,conf_Data, "mlogger.cfg")
    }
    return conf_Data
}

/**
 * Фунция подготовки данных и создания экземпляра ConfigStore
 * получаемы данные для файла конфигурации и экземпляра ConfigStore:
 * @param maximalId - максимальный id
 * @param loadNumbers - массив незавершенных загрузок
 */
fun collectConfigData(arr: ArrayList<RecordString>, gpsConfigured: Boolean): ConfigStore {
    var maximalId: Int = 0
    var currentId: Int = 0
    var currentEvent: String
    var loadNumbers = ArrayList<String>() // массив номеров загрузок
    var shortArr: List<String>
    var conf: ConfigStore?

    for (i in 0..arr.size - 1) {
        currentId = arr.get(i).id
        if (currentId > maximalId) {
            maximalId = currentId
        }
        currentEvent = arr.get(i).eventStr

        shortArr = currentEvent.split("#")
        // Если это погрузка - добавляем ее в массив загрузок
        if ((shortArr.size == 2) and (shortArr[0].equals("П"))) {
            // Это загрузка
            // Проверяем, не упомянута ли она уже в массиве
            var oops: Boolean = true
            for (m in loadNumbers.indices) {
                if (shortArr[1].equals(loadNumbers[m])) {oops = false}
            }
            if (oops) {
                loadNumbers.add(shortArr[1])
            }
//            printLoadNumbers(loadNumbers)
        }
        // Если это разгрузка - ищем ее в массиве загрузок и удаляем из массива
        var deleteIndex: Int = -1
        if ((shortArr.size == 2) and (shortArr[0].equals("Р"))) {
            for (n in loadNumbers.indices) {
                if (loadNumbers[n].equals(shortArr[1]))
                 {
                    deleteIndex = n
                 }
            }
            if (deleteIndex >= 0) {
                loadNumbers.removeAt(deleteIndex)
            }
        }

    }
    conf = ConfigStore(maximalId, loadNumbers, gpsConfigured)
//    printConfigStore(conf)
    return conf
}

/**
 * Тестовая функция для распечатки содержимого списка
 * незавершенных загрузок
 */
fun printLoadNumbers(arr: ArrayList<String>) {
    prLog(" <<<<<<<<<<<<<<>>>>>>>>>>>>>> сейчас loadNumbers содержит количество записей: ${arr.size}")
    for (id in arr.indices) {
        prLog("${id}:    ", arr.get(id))
    }
}

/**
 * Функция распечатки экземпляра ConfigStore в logcat
 */
fun printConfigStore (cStor: ConfigStore) {
    prLog("************  fun printConfigStore() ********************")
    prLog("cStor.maxId.toString()", cStor.maxId.toString())
    var list: List<String> = cStor.listFreight
    for (i in list.indices) {
prLog("list[i]", list[i])
    }
}

/**
 * Функция записи файла конфигурации
 * @param conf экземпляр класса конфигурации
 * @param fileName имя файла для записи
 */
fun toJson(context: Context,conf: ConfigStore, fileName: String) {
    val gson = Gson()
    val jsonString = gson.toJson(conf)
//    prLog("готовая строка JSON jsonString   ", jsonString)
    val file = File(context.filesDir, fileName)
    file.writeText(jsonString)
    if (context.getFileStreamPath(fileName).exists()) {
        prLog("файл mlogger.cfg существует: ")
        prLog("PATH = file.absolutePath", file.absolutePath)
    }
//    fileUser.writeText(jsonString)
}

/**
 * Функция чтения файла конфигурации
 */
fun fromJson(context: Context, fileName: String): ConfigStore {
    val file = File(context.filesDir, fileName)
    val jsonString = file.readText()
    val gson = Gson()
    val conf = gson.fromJson(jsonString, ConfigStore::class.java)
    return conf
}

