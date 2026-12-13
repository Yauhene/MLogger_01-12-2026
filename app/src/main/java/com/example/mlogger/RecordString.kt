package com.example.mlogger

/**
 * Класс для хранения записи
 */
class RecordString(
    var id: Int, // id записи
    var dateStr: String, // дата записи
    var timeStr: String, // время записи
    var kmStr: String, // показания одометра
    var rrdStr: String, // работа за рулем за день
    var eventStr: String, // имя события
    var descriptionStr: String // описание
    )

