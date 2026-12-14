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
    prLog("rS", rS)
    var tId: Int? = null
    var tDateStr: String? = null
    var tTimeStr: String? = null
    var tKmStr: String? = null
    var tRrdStr: String? = null
    var tEventStr: String? = null
    var tDescriptionStr: String? = null
    var more: Boolean = true
    var readnessTable = intArrayOf(0,0,0)


    // ========== Общий цикл, пробежка по элементам strArr ==============================
    for (i in strArr.indices) {
        prLog("Вошли в главный цикл")
        prLog("readnessTable[0] != 1", readnessTable[0] != 1)
        if (readnessTable[0] != 1) {
            tKmStr = kmTest(strArr[i])
                if(tKmStr.length > 0) {
                readnessTable[0] = 1
                } // конец if(tKmStr) != null)
        } // конец if (readnessTable[0] != 1)

        if (kmTest(strArr[i]).length > 0) {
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
fun kmTest(str: String): String {
    var foundKmStr = false
        if (str.lowercase().contains("km")) {
            str.replace("km", "км")
            foundKmStr = true
        }
    if (foundKmStr) {
        var str2: String? = str.substringAfter("км").trim()

        prLog("str2.size",str2?.length.toString())
//        var str1: String? = substringBefore()
//        var str1 = str.substringBefore()
//        var list = str.split(" ")
//        if ((list.size > 1) && list[1].trim().lowercase().equals("км") or list[1].trim().lowercase().equals("km")) {
//            var str1 = list[0].trim()
//

    }

    return str
}