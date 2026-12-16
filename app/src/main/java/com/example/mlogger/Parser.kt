package com.example.mlogger

import android.util.Log
import androidx.lifecycle.viewmodel.CreationExtras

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
fun strParser(str: String) {
    var rS: RecordString? = null

//    rS = RecordString(1, "28-11-2026", "11:03","111111",
//        "01:00","подъем", "состоялся")
    var tId: Int? = null
    var tDateStr: String? = null
    var tTimeStr: String? = null
    var tKmStr: String = ""
    var tRrdStr: String? = null
    var tEventStr: String? = null
    var tDescriptionStr: String? = ""
    var more: Boolean = true

    var s = str.trim()
    var delStr = 0
    resetParser()


    // ВРЕМЕННЫЙ ПЛАГ ДЛЯ ОТЛАДКИ
//    s = "1, 28-11-2026, 11:03,111111,01:00,подъем, состоялся"
    s = ", 28-11-2026, 11:03, 111111 км, ррд 01:00, заправка, прибыл"
    s = StrPrepar(s)
    prLog("После первичной обработки строки s:", s.toString())
    strArr = s.split(" ").filter { it.isNotBlank() }.toMutableList()
    var indToDelete: Int = -1

    // ========== Общий цикл, пробежка по элементам strArr ==============================
    prLog()
    PrintStrArr(strArr)
//    prLog("Первый символ строки сейчас: '${s[0]}'")
    prLog("Вход в главный цикл")
//    s= s.trim()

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
        prLog("readnessTable: ", readnessTable)
        prLog("readnessTable[1] != 1) ", (readnessTable[1] != 1) )
        if (readnessTable[1] != 1) {
            tRrdStr = RrdTest(i)
        }
        // ------ Проверка на работу за рулем, завершение ------------
        // ------ Проверка на событие
        if (readnessTable[2] != 1) {
            tEventStr = EventTest(i)
            prLog("Сразу после EventTest, tEventStr",tEventStr)
        } // ------ Проверка на событие, завершение

    } // for (i in strArr.indices) ========== Общий цикл, завершение, пробежка по элементам strArr ==================
    // ------ Удаление распознанного в StrArr ------------

    val arr = ArrayList(strArr!!)

    PrintStrArr(strArr)
    PrintStrArr(arr)
    var toDel: Int = -1
    for (m in arrToDelete.indices) {
        prLog("=============================")
        prLog(" Цикл ", m)
        toDel = arrToDelete[m]
        arr[toDel] = ""
    }
    for (iii in arr.indices){
        tDescriptionStr = tDescriptionStr + " " + arr[iii]
    }
    // ------ Удаление распознанного в StrArr? завершение ------------
    prLog()
    prLog("tKmStr ",tKmStr)
    prLog("tRrdStrr ",tRrdStr)
    prLog("tEventStr ",tEventStr)
    prLog("tDescriptionStr", tDescriptionStr)

    prLog()

//        return rS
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
    prLog("---------------------")
    prLog("Вошли в kmTest")
        // Проверка на наличие слов-шаблонов "км" и "km" в исходной строке
    var str = strArr?.get(index)
        if ((str?.lowercase()?.contains("км") == true) or ((str?.lowercase()?.contains("km") == true))) {
            // Приведение "км" и "km" к "км"
            str = str?.replace("km", "км")
            //
            foundKmStr = true  // установка метки о том, что поле километража потенциально найдено

        }
    if (foundKmStr) {
//        foundKmStr = false
        str2 = str?.substringAfter("км")!!.trim()
        str1 = str?.substringBefore("км")!!.trim()

        prLog("Проверка на наличие пробела между пробегом и 'км' в исходной строке:")
        if (str1.length > 0) {
            str = str1
        } else {
            single = false
            str = strArr?.get(index-1)
        }

        prLog("str", str)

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
//            str = strArr?.get(index-1)
            prLog("index to arrToDelete -->", index)
            arrToDelete?.add(index)
            arrToDelete?.add(index-1)
            readnessTable[0] = 1

            prLog("arrToDelete: ", arrToDelete.toString())
        } else {
            str = ""
        }
    prLog("Значение перед возвратом из функции, str",str)
    return str
}
/**
 * Функция определения времени ррд.
 * При наличии информации об ррд вносит индексы удаляемых позиций в arrToDelete и
 * маркера о найденном ррд в readnessTable
 */
fun RrdTest(string_index: Int) : String {
    prLog("-------- Вход в RrdTest ---------")
    var i = string_index
    var str = strArr?.get(i).toString().lowercase()
    var str2: String = ""
    var single = true
    var bingo = false
    var oki = false
    var s = ""
    prLog("перед проверкой на 'ррд' строка: ", str)
    // Проверка на наличие символов "ррд"
    if (str.contains("ррд")) {
        prLog("!!! решили , что 'ррд' есть в строке: ${str}")
//        prLog("нашел 'ррд': ", str )
        if (str.length > 3) {
            prLog("Строка длиннее 3 символов, длина строки: ", str.length)
            str2 = str.substringAfter("ррд")
            prLog("Выделена часть строки начиная с 4-го символа: ", str2)
            str = str.take(3)
            str = str2
        } else {
            single = false
            str = strArr?.get(i + 1).toString()
        }
        oki = true
        prLog("single", single)
        // Проверка на цифры полученного значения

        var suspect = str.split(":")
        var timeStr = ""
        // troubleshooting

        for (n in 0..suspect.size - 1) {
            timeStr = suspect[n]
            for (j in timeStr.indices) {
                if (!timeStr[j].isDigit()) {
                    oki = false
                    break
                }
            }
        }
        prLog("ok", oki)

            if (single && oki) {
                arrToDelete.add(i)
                readnessTable[1] = 1
            } else {
                arrToDelete.add(i)
                arrToDelete.add(i + 1)
                readnessTable[1] = 1
            }



    }// Проверка на цифры полученного значения, завершение

    if (oki) {
        prLog("Маркер найденного ррд oki:", oki)
        prLog("Присвоение найденного значения переменной s: ", s)
       s = str
    }
     // Проверка на наличие символов "ррд, завершение"
    prLog("В конце RrdTest, s:", s)
    prLog("-------- Выход из RrdTest ---------")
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
    prLog("Вошли в EventTest")
    prLog("sCopy", sCopy)

    for (n in arr.indices) {
       prLog("Сверяем sCopy '${sCopy}' c  arr[n] '${arr[n]}'")
        if (sCopy.contains(arr[n])) {
            bingo = true
            prLog("bingo", bingo)
            break
        }
    }
    if (bingo) {
        prLog("Завершающие действия")
        arrToDelete.add(i)
        readnessTable[2] = 1
        str = sCopy
        prLog(" В итоге str: ", str)
    }


    prLog(" В итоге перед возвращением значения str: ", str)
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
//    s = "....2026-10-12; 15:12:28; Прибыл; 718992 км; П#08.10.2026-2;."
    // ***************** Первичная обработка, избавление от ненужных знаков препинания
    Log.d("TEST", "перед первичной обработкой = ${s}")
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
    // Убираем символы ',' и ';' во всей строке
//    for (y in s.indices) {
//        if (s[y].equals(",") || s[y].equals(";")) {
//            s[y] = " h"
//        }
//    }
    // Убираем символы ',' и ';' во всей строке, завершение
    // ***************** завершение: Первичная обработка, избавление от ненужных знаков препинания
    // ********** Разбиваем строку на логические группы
    val StringCollect = listOf(":", ";", ".", ",")
    // --- бежим по строке

// ---Замена знаков препинания внутри строки пробелами
    prLog("длина строки: ${s.length}")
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
                prLog("Вошли в обработку запятых в строке ${s}")
                s = s.replaceRange(i, i + 1, " ")
                if (i == s.length-1) {
                    prLog("Значение s: ", s)
                    s = s.dropLast(1)
                    prLog("Удалили последний символ: ${s[i]}")
                    prLog("После обработки запятых в строке '${s[i]}'")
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
                        prLog("i = $i , s.length-1 = ${s.length - 1} ")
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
//    s = s.trim()

    // ********** завершение: Разбиваем строку на логические группы

    return s
}
/**
 * Функция распечатки значений списка arrToDelete
 */
fun PrintArrToDelete(arr: MutableList<Any?>) {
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