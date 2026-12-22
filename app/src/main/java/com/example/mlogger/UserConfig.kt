package com.example.mlogger

import android.content.Context
import com.google.gson.Gson
import java.io.File

/**
 * Класс, содержащий информацию о предпочтениях юзера, чтоб о был здоров!
 * @param folderName - папка со служебными файлами
 * @param fileName - название файла пользовательской конфигурации
 * @param userPath - путь к папке приложения, указанный пользователем
 */
class UserConfig(
    val folderName: String = "MLogger",
    val fileName: String = "mlogger.usr",
    var userPath: String = ""
)

