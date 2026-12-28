package com.example.mlogger

import android.content.Context
import android.content.Context.MODE_APPEND
import android.content.Context.MODE_PRIVATE
import android.net.Uri
import android.util.Log
import androidx.documentfile.provider.DocumentFile
import com.google.gson.Gson
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Функция сохранения массива в текстовый файл
 */
fun uploadTo(context: Context, fileName: String, arr: ArrayList<RecordString>) {

//    prLog("uploadTo: START")
//    prLog("uploadTo: arr.size = ${arr.size}")
//    prLog("uploadTo: открываем файл $fileName")

    try {
        context.openFileOutput(fileName, Context.MODE_PRIVATE)
            .bufferedWriter().use { writer ->

//                prLog("uploadTo: файл открыт")
                prLog("----- перед записью строк")
                for (i in (arr.size - 1) downTo 0) {
                    val item = arr[i]

//                    prLog("uploadTo: index=$i, id=${item.id}")

                    printRecordString(arr[i])
//                    prLog("arr[${i}]: ${arr[i].toString()}")
                    writer.write(
                        "${item.id};${item.dateStr};${item.timeStr};${item.kmStr};" +
                                "${item.rrdStr};${item.eventStr};${item.descriptionStr};${item.locStr}"
                    )
                    writer.newLine()
                }
            }

//        prLog("uploadTo: SUCCESS")

    } catch (e: Exception) {
        prLog("uploadTo ERROR: ${e.javaClass.name}")
        prLog("uploadTo ERROR MESSAGE: ${e.message}")
        throw e
    }
}

/**
 * Функция загрузки массива из текстового файла
 */
fun loadFrom(context: Context, fileName: String): ArrayList<RecordString> {

    val file = context.getFileStreamPath(fileName)
    if (!file.exists()) return ArrayList()

    return context.openFileInput(fileName).bufferedReader().use { reader ->

        var line: String?
        val arr = ArrayList<RecordString>()

        while (true) {
            line = reader.readLine()
            if (line == null) break

            arr.add(0,parsAndPut(line))
//            printRecordString(parsAndPut(line))
        }

        arr
    }
}
    /**
     * Функция парсинга строк из загруженного файла и заполнения array_of_records
     */
    fun parsAndPut(str: String): RecordString {
        prLog("************* parsAndPut ***********")
        var arr = str.split(";")
        var rStr: RecordString
            rStr = RecordString(arr.get(0).toInt(),
            arr.get(1).trim(),
            arr.get(2).trim(),
            arr.get(3).trim(),
            arr.get(4).trim(),
            arr.get(5).trim(),
            arr.get(6).trim(),
                locStr = arr.get(7).trim())

//        prLog("rStr", printRecordString(rStr))
        return rStr
    }
/**
 * Функция написания обработчиков простых текстовых кнопок
 */
fun writeMeButton(context: Context, fileName: String, id: String, name: String){
    context.openFileOutput(fileName, MODE_PRIVATE).bufferedWriter().use { writer ->
        writer.write("// Обработчик нажатия кнопки '${name}' (${id})")
        writer.newLine()
        writer.write("val ${id} = findViewById<Button>(R.id.${id})")
        writer.newLine()
        writer.write("${id}.setOnClickListener {")
        writer.newLine()
        writer.write("prLog(\"*************** ${id}  *******\")")
        writer.newLine()
        writer.write("var text: String = etMultiLine.text.toString()")
        writer.newLine()
        writer.write("text = text + \" ${name}\"")
        writer.newLine()
        writer.write("etMultiLine.setText(text)")
        writer.newLine()
        writer.write("}")
        writer.newLine()
        writer.write("// завершение. Обработчик нажатия кнопки '${name}' ${id}\"")
        writer.newLine()
    }
}
/**
 * Функция сохранения логов в текстовый файл
 */
fun logSave(context: Context, fileName: String, str: String, module: String) {
    context.openFileOutput(fileName, MODE_APPEND).bufferedWriter().use { writer ->
        val dateFormat = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
        val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        var timeStr = timeFormat.format(Date())
        var dateStr = dateFormat.format(Date())
        var s = str
        s = "${dateStr}, ${timeStr}, ${module}: ${s}"
        writer.write(s)
        writer.newLine()
    }
}
    /**
     * Тестовая функция, запись файла в произвольный каталог
     */
    fun toUserFile(context: Context, conf: ConfigStore, fileName: String) {
        val gson = Gson()
        val jsonString = gson.toJson(conf)
//    prLog("готовая строка JSON jsonString   ", jsonString)
//        val file = File(context.filesDir, fileName)
//        file.writeText(jsonString)
//        if (context.getFileStreamPath(fileName).exists()) {
//            prLog("файл mlogger.cnf существует: ")
//            prLog("PATH = file.absolutePath", file.absolutePath)
//        }
        val fileUser = File(context.filesDir,"/storage/emulated/0/Download/mlogger.cfg")
        fileUser.writeText(jsonString)
        if (context.getFileStreamPath(fileName).exists()) {
//            prLog("файл mlogger.cnf существует: ")
//            prLog("PATH = file.absolutePath", fileUser.absolutePath)
        }
    }
/**
 * Функция сохранения основных параметров
 * @param mark - указание на вариант сохранения
 * "save" - при сохранении основных параметров и создания копии mlogger.txt в папке пользователя
 * "clear" - при очистке коллекции записей
 */
fun saveAll(activity: MainActivity, config: ConfigStore, user_conf: UserConfig, mark: String, date: String) {
    val fileName =
        "${user_conf.userFileName}_${date}${user_conf.extensionFileName}"
    var item = mark
    var newFileNameTxt = "mlogger_${date}.txt"
prLog("*** fun saveAll ***")
    when(mark)  {
        "add" -> {
                uploadTo(activity, "mlogger.txt", activity.array_of_records)
                collectConfigData(activity.array_of_records,activity.configStore.gpsConfigured )
                toJson(activity, config,"mlogger.cfg" )

        }
        "save" -> {
            uploadTo(activity, "mlogger.bak", activity.array_of_records)
            uploadTo(activity, "mlogger.txt", activity.array_of_records)
//            printUserConfig(user_conf)

            uploadToUserFolder(
                activity,
                user_conf.userFolderUri,
                fileName,
                activity.array_of_records
            )

            toJson(activity, config,"mlogger.cfg" )
        }
        "clear" -> {


//            uploadTo(activity, "mlogger.clr", activity.array_of_records)
            uploadTo(activity, "mlogger.txt", activity.array_of_records)

            toJson(activity, config,"mlogger.cfg" )
        }
    }
}
/**
 * Функция получения конфигурации пользователя из файла
 */

fun loadUserConfig(context: Context): UserConfig {
    val file = File(context.filesDir, "mlogger.usr")

    prLog("*** loadUserConfig() ***")

    if (!file.exists()) {
        prLog("Файл пользовательской конфигурации отсутствует")
        return UserConfig()
    }

    return try {
        val jsonString = file.readText()
        Gson().fromJson(jsonString, UserConfig::class.java) ?: UserConfig()

    } catch (e: Exception) {
        prLog("Ошибка чтения UserConfig: ${e.message}")
        UserConfig()
    }
}

/**
 * Функция сохранения конфигурации пользователя в файл
 */
fun uploadUserConfig(context: Context, conf: UserConfig?) {
    prLog("*** fun uploadUserConfig() *************")
    val fileName: String = "mlogger.usr"
    val gson = Gson()
    val jsonString = gson.toJson(conf)
//    prLog("готовая строка JSON jsonString   ", jsonString)
    val file = File(context.filesDir, fileName)
    file.writeText(jsonString)
    if (context.getFileStreamPath(fileName).exists()) {
        prLog("файл mlogger.usr существует: ")
        prLog("PATH = file.absolutePath", file.absolutePath)
    }
}
/**
 * Функция записи файла в папку, определенную пользователем
 */
fun uploadToUserFolder(
    context: Context,
    folderUriString: String,
    fileName: String,
    arr: ArrayList<RecordString>
) {
    Log.d("TEST", "*** fun uploadToUserFolder() *****")
    val folderUri = Uri.parse(folderUriString)
    val folder = DocumentFile.fromTreeUri(context, folderUri)
        ?: throw IOException("Не удалось получить папку")

    val file = folder.createFile("text/plain", fileName)
        ?: throw IOException("Не удалось создать файл")

    context.contentResolver.openOutputStream(file.uri)?.bufferedWriter()?.use { writer ->

        for (i in (arr.size - 1) downTo 0) {
            val item = arr[i]

            writer.write(
                "${item.id};${item.dateStr};${item.timeStr};${item.kmStr};" +
                        "${item.rrdStr};${item.eventStr};${item.descriptionStr};${item.locStr}"
            )
            writer.newLine()
        }
    } ?: throw IOException("Не удалось открыть поток записи")
}

/**
 * Функция вывода списка всех файлов в системной папке
 */
fun showFiles(context: Context) {
    prLog("А чего у нас там в системной папке?")
    val files = context.filesDir.listFiles()

    if (files == null || files.isEmpty()) {
        Log.d("TEST", "Папка пуста")
        return
    }

    files.forEach { file ->
        Log.d(
            "TEST",
            "${file.name}  |  ${file.length()} bytes"
        )
    }
}