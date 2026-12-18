package com.example.mlogger

import java.time.LocalDate
import java.time.LocalTime

fun pressAdd(timeVal: String, dateVal: String, strIn: String): RecordString {
    prLog("******** И вот я в pressAdd() ********")
    var obRs : RecordString = strParser(timeVal,dateVal,strIn)

//    prLog("Объект записи в pressAdd()")
//    printRecordString(obRs)

//    obRs.id = id
    return obRs
}