package com.example.mlogger

import android.widget.Button
import android.widget.EditText
import java.time.LocalDate
import java.time.LocalTime

var pressCount:Int = 0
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
// Обработчик нажатия кнопки "Погр#(butLoad)"
fun butLoadPressed(mAct: MainActivity, button: Button, field_: EditText) {
    prLog("*************** butLoadPressed *******")
    val main_activity = mAct
    var text = field_.text.toString()
    field_.append(" П#")
    field_.setSelection(field_.text.length)
    main_activity.configStore = collectConfigData(
        main_activity.array_of_records,
        main_activity.configStore.gpsConfigured
    )
}
// завершение. Обработчик нажатия кнопки "Погр#(butLoad)"
// Обработчик нажатия кнопки "Разгр#(butUnload)"
fun butUnloadPressed(mAct: MainActivity, button: Button, field_: EditText) {
    prLog("*************** butUnloadPressed  *******")
    val main_activity = mAct
    field_.append(" Р#")
    field_.setSelection(field_.text.length)
    main_activity.configStore = collectConfigData(
        main_activity.array_of_records,
        main_activity.configStore.gpsConfigured
    )
}
// завершение, Обработчик нажатия кнопки "Разгр#(butUnload)"
// Обработчик нажатия кнопки "Начало смены" (butDayOn)"
fun butDayOnPressed(mAct: MainActivity, button: Button, field_: EditText) {
    prLog("*************** butDayOnPressed  *******")
    val main_activity = mAct
    field_.append(" начало смены ")
    field_.setSelection(field_.text.length)
    main_activity.configStore = collectConfigData(
        main_activity.array_of_records,
        main_activity.configStore.gpsConfigured
    )
}
// завершение, Обработчик нажатия кнопки "Начало смены" (butDayOn)"
// Обработчик нажатия кнопки 'конец смены' (butDayOff)
fun butDayOffPressed(mAct: MainActivity, button: Button, field_: EditText) {
    prLog("*************** butDayOffPressed  *******")
    val main_activity = mAct
    field_.append(" конец смены ")
    field_.setSelection(field_.text.length)
    main_activity.configStore = collectConfigData(
        main_activity.array_of_records,
        main_activity.configStore.gpsConfigured
    )
}
// завершение Обработчик нажатия кнопки 'конец смены' (butDayOff)
// Обработчик нажатия кнопки 'пауза' (butPause)
fun butPausePressed(mAct: MainActivity, button: Button, field_: EditText) {
    prLog("*************** butPausePressed  *******")
val main_activity = mAct
        field_.append(" пауза ")
        field_.setSelection(field_.text.length)
        main_activity.configStore = collectConfigData(
        main_activity.array_of_records,
        main_activity.configStore.gpsConfigured
        )
}
//___завершение, Обработчик нажатия кнопки 'пауза' (butPause)
// Обработчик нажатия кнопки 'начало' (butBegin)

fun butBeginPressed(mAct: MainActivity, button: Button, field_: EditText) {
    prLog("*************** butBeginPressed  *******")
    val main_activity = mAct
    field_.append(" начало")
    field_.setSelection(field_.text.length)
    main_activity.configStore = collectConfigData(
        main_activity.array_of_records,
        main_activity.configStore.gpsConfigured
    )
}
//___завершение, Обработчик нажатия кнопки 'начало' (butBegin)
// Обработчик нажатия кнопки 'конец' (butEnd)
fun butEndPressed(mAct: MainActivity, button: Button, field_: EditText) {
    prLog("*************** butEndPressed  *******")
    val main_activity = mAct
    field_.append(" конец")
    field_.setSelection(field_.text.length)
    main_activity.configStore = collectConfigData(
        main_activity.array_of_records,
        main_activity.configStore.gpsConfigured
    )
}
// ___завершение, Обработчик нажатия кнопки 'конец' (butEnd)
// Обработчик нажатия кнопки 'прибыл' (butArrived)
fun butArrivedPressed(mAct: MainActivity, button: Button, field_: EditText) {
    prLog("*************** butArrivedPressed  *******")
    val main_activity = mAct
    field_.append(" прибыл")
    field_.setSelection(field_.text.length)
    main_activity.configStore = collectConfigData(
        main_activity.array_of_records,
        main_activity.configStore.gpsConfigured
    )
}
// ___завершение, Обработчик нажатия кнопки 'прибыл' (butArrived)
// Обработчик нажатия кнопки 'убыл' (butGone)
fun butGonePressed(mAct: MainActivity, button: Button, field_: EditText) {
    prLog("*************** butGonePressed  *******")
    val main_activity = mAct
    field_.append(" убыл")
    field_.setSelection(field_.text.length)
    main_activity.configStore = collectConfigData(
        main_activity.array_of_records,
        main_activity.configStore.gpsConfigured
    )
}
// ___завершение, Обработчик нажатия кнопки 'убыл' (butGone)
// Обработчик нажатия кнопки 'РРД' (butRrd)
fun butRrdPressed(mAct: MainActivity, button: Button, field_: EditText) {
    prLog("*************** butRrdPressed  *******")
    val main_activity = mAct
    field_.append(" ррд ")
    field_.setSelection(field_.text.length)
    main_activity.configStore = collectConfigData(
        main_activity.array_of_records,
        main_activity.configStore.gpsConfigured
    )
}
// ___завершение, Обработчик нажатия кнопки 'РРД' (butRrd)
// Обработчик нажатия кнопки 'км' (butKm)
fun butKmPressed(mAct: MainActivity, button: Button, field_: EditText) {
    prLog("*************** butKmPressed  *******")
    val main_activity = mAct
    field_.append(" км ")
    field_.setSelection(field_.text.length)
    main_activity.configStore = collectConfigData(
        main_activity.array_of_records,
        main_activity.configStore.gpsConfigured
    )
}
// ___завершение, Обработчик нажатия кнопки 'км' (butKm)
// Обработчик нажатия кнопки "Добавить"

fun butAddPressed(mAct:MainActivity, button: Button, field_: EditText) {
    prLog("*************** butAddPressed  *******")
    val main_activity = mAct
}
// ___завершение, Обработчик нажатия кнопки "Добавить"