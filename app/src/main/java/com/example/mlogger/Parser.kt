package com.example.mlogger

import androidx.lifecycle.viewmodel.CreationExtras
import java.util.Date

var strArr: List<String>? = null
var arrToDelete: MutableList<Int> = mutableListOf()
var readnessTable = intArrayOf(0,0,0)
var summDescriptions: String = ""
var digitsOk = true

/**
 * Функция парсирования введенной пользователем строки
 * @param readnessTable - таблица найденных данных для
 * 0 - пробег,
 * 1 - ррд,
 * 2 - событие.
 * 3 - описание.
 * @param strArr - список из рассплитованной строки
 */
fun strParser(activity: MainActivity,time: String, date: String,str: String): RecordString {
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
    arrToDelete.clear()
    strArr = s.split(" ").filter { it.isNotBlank() }.toMutableList()
    var indToDelete: Int = -1

    // ========== Общий цикл, пробежка по элементам strArr ==============================
    prLog()
    printArrToDelete()
    prLog("Вход в главный цикл")

    for (i in strArr?.indices!!) {
        prLog()
        prLog("/---- проход ",i)
        prLog("readnessTable[0] != 1", readnessTable[0] != 1)
        prLog("strArr[$i]", strArr?.get(i))
        prLog("readnessTable[0]", readnessTable[0])
        // ------ Проверка на пробег ------------
        if (readnessTable[0] != 1) {
            prLog("readnessTable[0] перед входом в kmTestToo() : ${readnessTable[0].toString()}" )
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

        tEventStr = tEventStr + " " + EventTest(i).toString()
//            prLog("Сразу после EventTest, tEventStr",tEventStr)
        // ------ Проверка на событие, завершение

    } // for (i in strArr.indices) ========== Общий цикл, завершение, пробежка по элементам strArr ==================
    // ------ Удаление распознанного в StrArr ------------

    val arr = ArrayList(strArr!!)

//    PrintStrArr(strArr)
//    PrintStrArr(arr)
    prLog("arrToDelete:", arrToDelete.toString())
    printArrToDelete()
    var toDel: Int = -1
    for (m in arrToDelete.indices) {
        toDel = arrToDelete[m]
        arr[toDel] = ""
    }
//    tDescriptionStr = tDescriptionStr + summDescriptions
    for (iii in arr.indices){
        tDescriptionStr = summDescriptions + tDescriptionStr + " " + arr[iii]
    }
    // ------ Удаление распознанного в StrArr? завершение ------------

    rS = createRecordString(
        date,
        time,
        tKmStr,
        tRrdStr,
        tEventStr,
        tDescriptionStr,
        "")
    printReadnessTable()
    printArrToDelete()
    activity.callMeThatBitch(rS.id)
    prLog("readnessTable в конце strParser():")
    printReadnessTable()
    printArrToDelete()
    prLog()
prLog("--- Я тут какую-то херню создал в strParser() типа объекта записи:")
    prLog(value = printRecordString(rS))

        return rS
} // завершение, fun strParser()

/**
 * функция поиска значения пробега в строке
 * @param foundKmStr - метка, что поле километража найдено = true
 * @param str - исходная строка
 * @param str1 - исходная строка до шаблона "км"
 * @param str - исходная строка, одометр
 * @param wow - метка соответствия одометру (только цифры)
 *
 */
fun kmTest(string_index: Int): String? { prLog("*** kmTest() *****")
    var foundKmStr = false
    var index = string_index
    var str1: String = " "
    var str2: String = " "
    var single = true
    var summDescriptions: String = ""
    // Проверка на наличие слов-шаблонов "км" и "km" в исходной строке
    var str: String? = strArr?.get(index)!!.lowercase()
    if ((str?.contains("км") == true) or ((str?.contains("km") == true))) {

        prLog("!!!! Точка 1 !!!!!")
        // Приведение "км" и "km" к "км"
        str = str?.replace("km", "км")?.trim()
        if (str?.length == 2) {
            str2 = str
            if (index > 0) {
                str = strArr?.get(index - 1)!!
                if (str.length > 0) {
                    single = false
                }
                foundKmStr = true
                for (i in 0..str.length-1!!) {
                    if (!str!![i].isLetter()) {
                    } else {
                        summDescriptions = summDescriptions + str
                        str = ""
                        foundKmStr = false
                        break
                    }
                }

            } else {
                single = false
                foundKmStr = false
                summDescriptions = summDescriptions + str2
                str = ""
                arrToDelete?.add(index)
                prLog("в проверке на пустое значение в kmTest():")
//                printReadnessTable()
                printArrToDelete()
                return str
            }

        } else {
            str = str?.substringBefore("км")!!.trim()
            if (str.length > 0) {
                digitsOk = true
                single = true
                str?.let {
                    for (i in it?.indices!!) {
                        var count: Int = 0
                        str?.get(i)?.let {
                            if (it.isDigit() && !it.equals(":")) {
                                count++
                            } else {
                                summDescriptions = summDescriptions + str
                                str = ""
                                digitsOk = false
                                break
                            }
                            prLog(" str = ", str)
                        }
                    }
                }
                if (digitsOk) {
                    foundKmStr = true
                }


            }
        }
        if (single && foundKmStr) {
            prLog("if (single)")
            arrToDelete?.add(index)
            readnessTable[0] = 1
            prLog("В if (single && foundKmStr)")
            printArrToDelete()
        }
        if (!single && foundKmStr) {
            prLog("if (!single)")
            arrToDelete?.add(index)
            arrToDelete?.add(index - 1)
            readnessTable[0] = 1
            prLog("В if (!single && foundKmStr)")
            printArrToDelete()
        }
    } else {
        str = ""
    }
    prLog("В конце kmTest():")
    printReadnessTable()
    printArrToDelete()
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
    var strIn = strArr?.get(i).toString().lowercase()
    var str_1 =  strIn
    var str_2sol: String =  ""// цифровая часть ррд, выделенная из ррдхх:хх
    var str_2sep: String =  ""// цифровая часть ррд из отдельного слова формата хх:хх

    var strControl: String = ""
    var singleWord = false
    var founded = false
    var foundedSecond = false
    var oki = false
    var s = ""
    val template_1 = "x:xx"
    val template_2 = "xx:xx"

    // Проверка на наличие символов "ррд"
    str_1 = str_1.lowercase().trim()
    if (str_1.contains("ррд") && str_1.length > 3) {
        str_2sol = str_1.substringAfter("ррд")
        str_1 = "ррд"
    }
    strArr?.size?.minus(1)?.let {
        if (it > i) {
            if (str_1.contains("ррд") && str_1.length == 3) {
//                founded = true
//                foundedSecond = true
//                    singleWord = true
                str_2sep = strArr?.get(i + 1).toString().lowercase()
            }
        }
    }
    var str_test: String = ""
    if (str_2sol.isNotEmpty()) {
        str_test = str_2sol
    }
    if (str_2sep.isNotEmpty()) {
        str_test = str_2sep
    }

    if (str_test.isNotEmpty()) {
        for (j in str_test.indices) {
            if (str_test[j].isDigit()) {
                strControl = strControl + "x"
            }
            if (str_test[j].equals(':')) {
                strControl = strControl + ":"
            }
        }
    }
    if (strControl.equals(template_1)) {
        strControl = 'x' + strControl
        oki = true
    }
    if (strControl.equals(template_2)) {
        oki = true
    }

    if(str_1.equals("ррд") && str_2sep.length>0 && oki) {
        singleWord = false
    }
    if (str_1.equals("ррд") && str_2sol.length>0 && oki) {
        singleWord = true
    }

    if (singleWord && oki) {
        arrToDelete.add(i)
        readnessTable[1] = 1
        prLog("In (singleWord && oki) in RrdTest ")
        printArrToDelete()
        return str_2sol
    }
    if (!singleWord && oki) {
        arrToDelete.add(i)
        arrToDelete.add(i + 1)
        readnessTable[1] = 1
        prLog("In (!singleWord && oki) in RrdTest ")
        printArrToDelete()
        return str_2sep
    }

    prLog("s ",s)
    return s
}

/**
 * Функция выделения строки события
 */
fun EventTest(i: Int) : String {
    prLog("*** fun EventTest() *****")
    var str = ""
    var sCopy = strArr?.get((i)).toString()
    var bingo = false
    var arr = listOf("П#", "Р#", "заправка", "пауза", "начало", "конец", "смены", "граница", "прибыл", "убыл", "таможня")

    for (n in arr.indices) {
        if (sCopy.contains(arr[n])) {
            bingo = true
            break
        }
    }
    if (bingo) {
        arrToDelete.add(i)
//        readnessTable[2] = 1
        str = sCopy
    }
    prLog(" Перед завершением")
    printArrToDelete()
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
    prLog("___________Содержимое matr:")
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
    prLog("Строка при проверке в парсере, s ", s)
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

/**
 * Функция распечатки таблицы readnessTable
 */
fun printReadnessTable() {
    var str: String = ""
    if (readnessTable.size > 0) {
        prLog("---- readnessTable: ------------")
        for (i in readnessTable.indices) {
            str = str + readnessTable[i].toString() + ", "
        }
    } else {
        str = "---- readnessTable пуста ------------) "
    }
    prLog(str)
}

