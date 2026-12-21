package com.example.mlogger

import androidx.lifecycle.viewmodel.CreationExtras
import java.util.Date

var strArr: List<String>? = null
var arrToDelete: MutableList<Int> = mutableListOf()
var readnessTable = intArrayOf(0,0,0)

/**
 * Функция парсирования введенной пользователем строки
 * @param readnessTable - таблица найденных данных для
 * 0 - пробег,
 * 1 - ррд,
 * 2 - событие.
 * 3 - описание.
 * @param strArr - список из рассплитованной строки
 */
fun strParser(time: String, date: String,str: String): RecordString {
    var rS: RecordString? = null


    var tId: Int? = null
    var tDateStr: String? = ""
    var tTimeStr: String? = ""
    var tKmStr: String = ""
    var tRrdStr: String? = ""
    var tEventStr: String = ""
    var tDescriptionStr: String = ""
    var more: Boolean = true
    var dateStr = Date()

    var s = str.trim()
//    s= "154324 км Ррд5:13 П#76543 приб"
    var delStr = 0
    resetParser()
    prLog("************* Вошел в strParser() ****************")
//    prLog("arrToDelete:", arrToDelete.toString())

    // ВРЕМЕННЫЙ ПЛАГ ДЛЯ ОТЛАДКИ
//    s = "1, 28-11-2026, 11:03,111111,01:00,подъем, состоялся"
//    s = ", 28-11-2026, 11:03, 111111 км, ррд 01:00, заправка, прибыл"

    s = StrPrepar(s)
    prLog("После первичной обработки строки s:", s.toString())
    strArr = s.split(" ").filter { it.isNotBlank() }.toMutableList()
    var indToDelete: Int = -1

    // ========== Общий цикл, пробежка по элементам strArr ==============================
    prLog()

    prLog("Вход в главный цикл")

    for (i in strArr?.indices!!) {
        prLog()
        prLog("/---- проход ",i)
        prLog("readnessTable[0] != 1", readnessTable[0] != 1)
        prLog("strArr[$i]", strArr?.get(i))
        prLog("readnessTable[0]", readnessTable[0])
        // ------ Проверка на пробег ------------
        if (readnessTable[0] != 1) {
            kmTest(i).toString().also { tKmStr = it }
                if(tKmStr.length > 0) {
                    readnessTable[0] = 1
                } // конец if(tKmStr) != null)
        } // конец if (readnessTable[0] != 1)
        // ------ Проверка на пробег, завершение ------------
        // ------ Проверка на работу за рулем ------------
        // Отладка!
//        prLog("readnessTable: ", readnessTable)
//        prLog("readnessTable[1] != 1) ", (readnessTable[1] != 1) )
        if (readnessTable[1] != 1) {
//            prLog("if (readnessTable[1] != 1) arrToDelete:", arrToDelete.toString())
            tRrdStr = RrdTest(i)
        }
        // ------ Проверка на работу за рулем, завершение ------------
        // ------ Проверка на событие
        if (readnessTable[2] != 1) {
            tEventStr = EventTest(i)
//            prLog("Сразу после EventTest, tEventStr",tEventStr)
        } // ------ Проверка на событие, завершение

    } // for (i in strArr.indices) ========== Общий цикл, завершение, пробежка по элементам strArr ==================
    // ------ Удаление распознанного в StrArr ------------

    val arr = ArrayList(strArr!!)

//    PrintStrArr(strArr)
//    PrintStrArr(arr)
    prLog("arrToDelete:", arrToDelete.toString())
    var toDel: Int = -1
    for (m in arrToDelete.indices) {
        toDel = arrToDelete[m]
        arr[toDel] = ""
    }
    for (iii in arr.indices){
        tDescriptionStr = tDescriptionStr + " " + arr[iii]
    }
    // ------ Удаление распознанного в StrArr? завершение ------------

    rS = createRecordString(
        date,
        time,
        tKmStr,
        tRrdStr,
        tEventStr,
        tDescriptionStr)
    prLog()
prLog("--- Я тут какую-то херню создал в strParser() типа объекта записи:")
    prLog(value = printRecordString(rS))

        return rS
} // fun strParser

/**
 * функция поиска значения пробега в строке
 * @param foundKmStr - метка, что поле километража найдено = true
 * @param str - исходная строка
 * @param str1 - исходная строка до шаблона "км"
 * @param str - исходная строка, одометр
 * @param wow - метка соответствия одометру (только цифры)
 *
 */
fun kmTest(string_index: Int): String? {
    var foundKmStr = false
    var index = string_index
    var str1: String = " "
    var str2: String = " "
    var single = true
        // Проверка на наличие слов-шаблонов "км" и "km" в исходной строке
    var str: String? = strArr?.get(index)!!.lowercase()
    if ((str?.lowercase()?.contains("км") == true) or ((str?.lowercase()?.contains("km") == true))) {
            // Приведение "км" и "km" к "км"
            str = str?.replace("km", "км")
            //
            foundKmStr = true  // установка метки о том, что поле километража потенциально найдено

    }
    if (foundKmStr) {
        str1 = str?.substringBefore("км")!!.trim()
        // Проверка на наличие пробела между пробегом и 'км' в исходной строке
        if (str1.length > 0) {
            str = str1
        } else {
            single = false
            str = strArr?.get(index - 1)
        }
// проверка на наличие только цифр
        if (str?.length != 0)
//            str = strArr?.get(index - 1)
            for (n in str?.indices!!) {
                if (str[n] !in '0'..'9') {
                    foundKmStr = false
                    break
                }
            }

    }
        if (foundKmStr == true) {
            prLog("1 index to arrToDelete -->", index)
            prLog("single", single)
            if (single) {
                arrToDelete?.add(index)
            } else {
                arrToDelete?.add(index)
                arrToDelete?.add(index-1)
            }


            readnessTable[0] = 1

            prLog("2 arrToDelete: ", arrToDelete.toString())
        } else {
            str = ""
        }
    return str
}
/**
 * Функция определения времени ррд.
 * При наличии информации об ррд вносит индексы удаляемых позиций в arrToDelete и
 * маркера о найденном ррд в readnessTable
 */
fun RrdTest(string_index: Int) : String {
    prLog("************* RrdTest() *************")
    var i = string_index
    var str = strArr?.get(i).toString().lowercase()
    var strControl: String = ""
    var singleWord = true
    var bingo = false
    var oki = false
    var s = ""
    val template_1 = "x:xx"
    val template_2 = "xx:xx"

    // Проверка на наличие символов "ррд"

//    prLog("arrToDelete:", arrToDelete.toString())
//    str = "Ррд0:12"
    str = str.lowercase()
    prLog("0:  str", str)
    if (str.contains("ррд") && str.length > 3) {

        str = str.substringAfter("ррд")
        prLog("1:  str", str)
    }
    if (str.contains("ррд") && str.length == 3) {
        singleWord = false
        str = strArr?.get(i + 1).toString().lowercase()
        prLog("2:  str", str)
    }
    if (str.isNotEmpty()) {
        prLog("3:  str", str)
        for (j in str.indices) {
            if (str[j].isDigit()) {
                strControl = strControl + "x"
            }
            if (str[j].equals(':')) {
                strControl = strControl + ":"
            }
        }
    }
    prLog("before templates str = ", str)
    prLog("strControl.equals(template_1):  ", strControl.equals(template_1))
    prLog("strControl", strControl)
    prLog("template_1", template_1)
    if (strControl.equals(template_1)) {
        strControl = 'x' + strControl
        oki = true
        str = "0" + str
        s = str
        prLog("After \"0\" + str, s: ", s)
    }

    prLog("strControl", strControl)
    prLog("template_1", template_2)
    prLog("strControl.equals(template_2)", strControl.equals(template_2))
    if (strControl.equals(template_2)) {
        oki = true
        s = str
        prLog("After template_2, s: ", s)
    } else {
        s = ""
    }
    prLog("singleWord",singleWord)
    prLog("oki", oki)
    if (singleWord && oki) {
        arrToDelete.add(i)
        readnessTable[1] = 1
        return s
    }
    if (!singleWord && oki) {
        arrToDelete.add(i)
        arrToDelete.add(i + 1)
        readnessTable[1] = 1
        return s
    }

//    prLog("arrToDelete:", arrToDelete.toString())
     // Проверка на наличие символов "ррд, завершение"
    return s
}

/**
 * Функция выделения строки события
 */
fun EventTest(i: Int) : String {
    var str = ""
    var sCopy = strArr?.get((i)).toString()
    var bingo = false
    var arr = listOf("П#", "Р#", "заправка", "пауза")

    for (n in arr.indices) {
        if (sCopy.contains(arr[n])) {
            bingo = true
            break
        }
    }
    if (bingo) {
        arrToDelete.add(i)
        readnessTable[2] = 1
        str = sCopy
    }
    return str

}

/**
 * Функция распечатки списка фрагментов строки записи
 */
fun PrintStrArr(list: List<String>?) {
    prLog("___________Содержимое strArr:")
    for (i in list?.indices!!) {
        prLog("i = $i, '${list[i]}'")
    }
}

/**
 * Функция распечатки матрицы парсинга
 */
fun PrintReadnessTable(matr: IntArray){
    var str: String = ""
    prLog("матрица: ")
    for (j in matr.indices) {
        str = str + matr[j] +
                ", "
    }
            prLog("матрица: ", str)

}

fun StrPrepar(str: String): String {
    var s = str
    var ready = false
    var count: Int = 0
//    s = "....2026-10-12; 15:12:28; Прибыл; Убыл, 718992 км; П#08.10.2026-2;."
    // ***************** Первичная обработка, избавление от ненужных знаков препинания
//    Log.d("TEST", "перед первичной обработкой = ${s}")
        // Удаляем знаки препинания в начале строки
    while (!ready) {
        if ((s[0].equals(',')) or (s[0].equals('.')) or (s[0].equals(';')) or (s[0].equals(':'))) {
            s = s.drop(1)
            count++
        } else {
            ready = true
        }
    }
    ready = false
    // Убираем знаки препинания в конце строки
    var ind = s.length-1

    while (!ready) {
        if ((s[ind].equals(',')) or (s[ind].equals('.')) or (s[ind].equals(';')) or (s[ind].equals(':'))) {
            s = s.dropLast(1)
            ind = ind-1
        } else {
            ready = true
        }
    }
    // ***************** завершение: Первичная обработка, избавление от ненужных знаков препинания
    // ********** Разбиваем строку на логические группы
    val StringCollect = listOf(":", ";", ".", ",")
    // --- бежим по строке

// ---Замена знаков препинания внутри строки пробелами
    for (i in 0..s.length-1) {
        when (s[i]) {
            '.' -> {
                // --обработчик точки
                if (i == s.length-1) {
                    s = s.dropLast(1)
                } else {
                    if ((s[i - 1] !in '0'..'9') && (s[i + 1] !in '0'..'9')) {
                        s = s.replaceRange(i, i + 1, " ")
                    }
                }

            }  // --обработчик точки? завершение
            '!' -> {
                // обработчик восклицательного знака
            }
            ',' -> { // обработчик запятой
                s = s.replaceRange(i, i + 1, " ")
                if (i == s.length-1) {
                    s = s.dropLast(1)
                } else {
                    if ((s[i - 1] !in '0'..'9') && (s[i + 1] !in '0'..'9')) {
                        s = s.replaceRange(i, i + 1, " ")
                    }
                }
            }  // обработчик запятой, завершение
            ';' -> {// обработчик точки с запятой
                s = s.replaceRange(i, i + 1, " ")
                if (i == s.length-1) {
                    s = s.dropLast(1)
                } else {
                    if (i == s.length - 1) {
                        s = s.dropLast(1)
                    }
                    if (s[i + 1] == ' ') {
                        s = s.replaceRange(i, i + 1, " ")
                    }
                }

            }// обработчик точки с запятой, завершение
        }
    }   // ---Замена знаков препинания внутри строки пробелами, завершение

    // --- бежим по строке, завершение

    // ********** завершение: Разбиваем строку на логические группы
    return s
}
/**
 * Функция распечатки значений списка arrToDelete
 */
fun printArrToDelete() {
    prLog("Состояние списка arrToDelete (Размер = ${arrToDelete?.size}):")
//    prLog("Размер:", arrToDelete?.size)
    if (arrToDelete.size > 0) {
        for (n in arrToDelete?.indices!!) {
            prLog("------------- индекс: $n, значение arrToDelete[$n]", arrToDelete!!?.get(n))
        }
    }
}

/**
 * Функция подготовки исходных коллекций для работы strParser()
 */
fun resetParser() {
    strArr = emptyList()
    arrToDelete.clear()
    readnessTable.fill(0)
}

// Копия теста ррд на всякий
//fun RrdTest(string_index: Int) : String {
//    prLog("************* RrdTest() *************")
//    var i = string_index
//    var str = strArr?.get(i).toString().lowercase()
//    var str2: String = ""
//    var single = true
//    var bingo = false
//    var oki = false
//    var s = ""
//
//    // Проверка на наличие символов "ррд"
//
////    prLog("arrToDelete:", arrToDelete.toString())
//    if (str.contains("ррд")) {
//        if (str.length > 3) {
//            str = str.substringAfter("ррд")
//        } else {
//            single = false
//            str = strArr?.get(i + 1).toString()
//        }
//        oki = true
//        // Проверка на цифры полученного значения
//        var suspect = str.split(":")
//        var timeStr = ""
//        // troubleshooting
//
//        for (n in 0..suspect.size - 1) {
//            timeStr = suspect[n]
//            for (j in timeStr.indices) {
//                if (!timeStr[j].isDigit()) {
//                    oki = false
//                    break
//                }
//            }
//        }
//        if (single && oki) {
//            arrToDelete.add(i)
//            readnessTable[1] = 1
//        } else {
//            arrToDelete.add(i)
//            arrToDelete.add(i + 1)
//            readnessTable[1] = 1
//        }
//
//
//
//    }// Проверка на цифры полученного значения, завершение
//
//    if (oki) {
//        s = str
//    }