package com.example.mlogger

/**
 * Функция парсирования введенной пользователем строки
 * @param readnessTable - таблица найденных данных для
 * 0 - пробег,
 * 1 - ррд,
 * 2 - событие.
 * @param strArr - список из рассплитованной строки
 */
fun strParser(str: String) {
    var rS: RecordString? = null
    var strArr: List<String> = str.split(";")
    rS = RecordString(1, "28-11-2026", "11:03","111111",
        "01:00","подъем", "состоялся")
    var tId: Int? = null
    var tDateStr: String? = null
    var tTimeStr: String? = null
    var tKmStr: String = ""
    var tRrdStr: String? = null
    var tEventStr: String? = null
    var tDescriptionStr: String? = null
    var more: Boolean = true
    var readnessTable = intArrayOf(0,0,0)

    // ========== Общий цикл, пробежка по элементам strArr ==============================
    prLog()
    PrintStrArr(strArr)
    prLog("Вход в главный цикл")
    for (i in strArr.indices) {
        prLog()
        prLog("/---- проход ",i)
        prLog("readnessTable[0] != 1", readnessTable[0] != 1)
        prLog("strArr[$i]", strArr[i])
        prLog("readnessTable[0]", readnessTable[0])
        if (readnessTable[0] != 1) {
            tKmStr = kmTest(strArr[i])
            prLog("tKmStr", tKmStr)
                if(tKmStr.length > 0) {
                    readnessTable[0] = 1
                } // конец if(tKmStr) != null)
        } // конец if (readnessTable[0] != 1)

        if (tKmStr.length > 0) {
            readnessTable[0] = 1
        }

    } // for (i in strArr.indices) ========== Общий цикл, завершение, пробежка по элементам strArr ==================

PrintReadnessTable(readnessTable)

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
fun kmTest(string_in: String): String {
    var foundKmStr = false
    var str = string_in
    var str1: String = ""
    var str2: String = ""
//    var wow: Boolean = true
        // Проверка на наличие слов-шаблонов "км" и "km" в исходной строке
        if ((str.lowercase().contains("км")) or ((str.lowercase().contains("km")))) {
            // Приведение "км" и "km" к "км"
            str = str.replace("km", "км")
            //
            foundKmStr = true  // установка метки о том, что поле километража потенциально найдено
        }
    if (foundKmStr) {
//        foundKmStr = false
        str2 = str.substringAfter("км").trim()
        str1 = str.substringBefore("км").trim()

        // проверка на наличие только цифр
        if (str1.length != 0)
            for (n in str1.indices) {
                if (str1[n] !in '0'..'9') {
                    prLog("****** str1[n ", str1[n])
//                    wow = false
                    foundKmStr = false
                    break
                }
            }
        }
        if (foundKmStr == true) {
            str = str1 + " км"
        } else {
            str = ""
        }
    return str
}

/**
 * Функция распечатки списка фрагментов строки записи
 */
fun PrintStrArr(list: List<String>) {
    prLog("___________Содержимое strArr:")
    for (i in list.indices) {
        prLog("i $i", list[i])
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