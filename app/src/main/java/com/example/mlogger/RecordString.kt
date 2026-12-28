package com.example.mlogger

/**
 * Класс для хранения записи
 */
var maximalId: Int = 0
class RecordString(
    var id: Int, // id записи
    var dateStr: String, // дата записи
    var timeStr: String, // время записи
    var kmStr: String, // показания одометра
    var rrdStr: String?, // работа за рулем за день
    var eventStr: String, // имя события
    var descriptionStr: String, // описание
    var locStr: String = "= не определено =" // координаты gps
    )

fun printRecordString(rs: RecordString) {
    prLog("===========printRecordString() Распечатка объекта RecordString:")
    var str: String = ""
    str = "id: " + rs.id.toString()
    str = str + "   " + rs.timeStr
    str = str + "   " + rs.kmStr
    str = str + "   " + rs.rrdStr
    str = str + "   " + rs.eventStr
    str = str + "   " + rs.descriptionStr
    str = str + "   " + rs.locStr
    prLog(str)
    prLog()
}

/**
 * Функция преобразования строки в объект RecordString
 */
fun createRecordString(
    dateStr: String, timeStr: String, kmStr: String,
    rrdStr: String?, eventStr: String, descriptionStr: String,
    locStr: String
): RecordString {
    prLog(" ************* createRecordString() *************")
    var newId = maximalId + 1
    var res = RecordString(newId, dateStr, timeStr, kmStr, rrdStr, eventStr, descriptionStr)
    maximalId = newId
//    prLog("maximalId", maximalId)
//    prLog("newId в createRecordString() перед созданием объекта записи", newId)
//    prLog("id в созданном объекте", res.id)
    return res
}