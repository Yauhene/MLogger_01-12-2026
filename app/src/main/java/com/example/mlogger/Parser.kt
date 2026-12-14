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
//    prLog("str", str)
//        prLog("str.contains(\"км\")", str.contains("км"))
//        prLog("str.contains(\"П#\")", str.contains("П#"))
//        prLog("str.contains(\"54\")", str.contains("54"))
    rS = RecordString(1, "28-11-2026", "11:03","111111",
        "01:00","подъем", "состоялся")
    prLog("rS", rS.toString())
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
                if(tKmStr.length > 0) {
                readnessTable[0] = 1
                } // конец if(tKmStr) != null)
        } // конец if (readnessTable[0] != 1)

        if (tKmStr.length > 0) {
            readnessTable[0] = 1
        }
        // если пробег
//        more = rrdTest(strArr[i])
//        more = eventTest(strArr[i])
    } // for (i in strArr.indices) ========== Общий цикл, завершение, пробежка по элементам strArr ==================
    // Проверка строки на соответствие времени


//        return rS
} // fun strParser

/**
 * функция поиска значения пробега в строке
 */
fun kmTest(string_in: String): String {
    var foundKmStr = false
    var str = string_in
    var str1: String = ""
    var str2: String = ""
    var wow: Boolean = true
    prLog("========= Вход в foundKmStr")
    prLog("Входящая строка str", str)
    prLog("str.lowercase().contains(\"км\") or (str.lowercase().contains(\"km\"))",
        (str.lowercase().contains("км")) or (str.lowercase().contains("km")))

        if ((str.lowercase().contains("км")) or ((str.lowercase().contains("km")))) {
            str.replace("km", "км")
            prLog("Входящая строка str после проверки/правки", str)
            foundKmStr = true
        }
    prLog("!!!!!!!!!!!foundKmStr", foundKmStr)
    if (foundKmStr) {

        str2 = str.substringAfter("км").trim()
        str1 = str.substringBefore("км").trim()
        prLog("после trim(), str2", str2)
        prLog("str", str)
        prLog("str1", str1)
        prLog("str2", str2)

        prLog("str2.size", str2?.length.toString())

        // проверка на наличие только цифр
        if (str1.length != 0)
            for (n in str1.indices) {
                if (str1[n] !in '0'..'9') {
                    prLog("****** str1[n ", str1[n])
                    wow = false
                    break
                }
            }
        }
    prLog("wow", wow)
        if (wow == true) {
            str = str1 + " км"

            prLog("str1", str1)
            prLog("str2", str2)
            prLog("str", str)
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