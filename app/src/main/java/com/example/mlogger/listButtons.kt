package com.example.mlogger

import java.time.LocalDate
import java.time.LocalTime

fun pressAdd(activity: MainActivity, timeVal: String, dateVal: String, strIn: String): RecordString {
    prLog("******** И вот я в pressAdd() ********")
//    prLog("strIn", strIn)
    prLog("timeVal",timeVal)
    var obRs : RecordString = strParser(activity,timeVal, dateVal, strIn)

    prLog("От strParser принят объект записи в pressAdd()")
    printRecordString(obRs)

//    obRs.id = id
    return obRs
}