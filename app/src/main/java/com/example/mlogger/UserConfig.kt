package com.example.mlogger

import android.content.Context
import com.google.gson.Gson
import java.io.File

/**
 * Класс, содержащий информацию о предпочтениях юзера, чтоб о был здоров!
 * Опции сохранения:
 * -- папка для хранения файлов записей
 * -- шаблон имени файла записей
 * @param folderName - папка для хранения файлов записей
 * @param userFolderUri - путь к папке приложения, указанный пользователем
 * @param userFileName- шаблон имени файла, определенный пользователем, к нему при сохранении
 *  * добавляется дата и расширение, типа fileName = "${userFileName}_${dataStr}${extensionFileName}"
 *  @param extensionFileName - расширение файла
 */
//class UserConfig(
//    val folderName: String = "MLogger",
//    val fileName: String = "mlogger.usr",
//    var userFolderUri: String = ""
//)

// Новая версия
class UserConfig(
    val folderName: String = "MLogger",
    var userFileName: String = "mlogger",
    var extensionFileName: String = ".txt",
    var userFolderUri: String = ""
)