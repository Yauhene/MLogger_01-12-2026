package com.example.mlogger

import android.Manifest
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.MenuItem
import android.widget.ListView
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.google.android.material.navigation.NavigationView
import com.example.mlogger.R.id
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.view.GravityCompat
import androidx.documentfile.provider.DocumentFile
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity(), NavigationView.OnNavigationItemSelectedListener {
    private lateinit var adapter: RecordAdapter
    lateinit var configStore: ConfigStore
    lateinit var userConf: UserConfig
    private var selectedFolderUri: Uri? = null
    private lateinit var folderPicker: ActivityResultLauncher<Uri?>
    private lateinit var drawerLayout: DrawerLayout
// Регистрация и обработка результата запроса разрешений GPS
    private val gpsPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->

            val fine = permissions[
                Manifest.permission.ACCESS_FINE_LOCATION
            ] ?: false

            val coarse = permissions[
                Manifest.permission.ACCESS_COARSE_LOCATION
            ] ?: false

            configStore.gpsConfigured = true
            toJson(this, configStore, "mlogger.cfg")

            prLog("GPS permission: fine=$fine, coarse=$coarse")
        }
// завершение, Регистрация и обработка результата запроса разрешений GPS
// GPS: получение координат

    private lateinit var fusedLocationClient: FusedLocationProviderClient

// завершение, GPS: получение координат
    /**
     * Функция определения gps-координат и внесения их в поле locStr RecordString
     */
    // GPS: однократный запрос координат
    fun callMeThatBitch(recordId: Int) {
        prLog("*** callMeThatBitch() *****")
        prLog("GPS", "this = $this")
        prLog("GPS", "applicationContext = $applicationContext")

        // Проверяем наличие разрешения
        val finePermission = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarsePermission = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!finePermission && !coarsePermission) {
            prLog("GPS", "Нет разрешения на получение координат")
            return
        }
prLog(" Перед запросом текущего местоположения:")
        // Запрашиваем текущее местоположение
        fusedLocationClient.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY,
            null
        ).addOnSuccessListener { location ->

            if (location != null) {
                val latitude = location.latitude
                val longitude = location.longitude

                val locStr = "$latitude, $longitude"

                prLog("GPS coordinates", locStr)
                // Здесь следующим шагом привяжем координаты к записи
                runOnUiThread {

                    val record = array_of_records.find { it.id == recordId }

                    val dateFormat = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
                    var dateStr = dateFormat.format(Date())

                    if (record != null) {
                        record.locStr = locStr
                        adapter.notifyDataSetChanged()
                        saveAll(this, configStore, userConf,"add", dateStr)

                        prLog("GPS", "Координаты записаны для ID=$recordId")
                    } else {
                        prLog("GPS", "Запись ID=$recordId не найдена")
                        saveAll(this, configStore, userConf,"add", dateStr)
                    }
                }
            } else {
                runOnUiThread {
                    val record = array_of_records.find { it.id == recordId }
                    val dateFormat = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
                    var dateStr = dateFormat.format(Date())
                    if (record != null) {
                        record.locStr = "= нет сигнала ="
                        adapter.notifyDataSetChanged()
                        saveAll(this, configStore, userConf,"add", dateStr)
                    }
                }
            }
        }
    }

// завершение, GPS: однократный запрос координат

    var array_of_records = ArrayList<RecordString>() // массив RecordString
//======= Начало onCreate ==================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // создаем клиента для определения координат
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
//        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        var pressCount: Int = 0
// Считывание информации из файлов =============================================================================

        array_of_records = loadFrom(this, "mlogger.txt")

        configStore = checkConfig(
            this,
            "mlogger.cfg",
            array_of_records
        )
        userConf = loadUserConfig(this)
        prLog("array_of_records в самом начале:")
        printArray_of_Records(array_of_records)


        // !!!! ТЕСТ !!!!!!!!!!!!!!
//        toUserFile(this, configStore,"mlogger.cfg")

        maximalId = configStore.maxId
        // Считывание информацнн из файлов, завершение =========================================================
        // Переменные для элементов вывода даты и времени
        val tvDate = findViewById<TextView>(R.id.tvDate)

//        val now = Date()
// Создаем форматировщик даты-времени
        val dateFormat = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
        val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        var timeStr = timeFormat.format(Date())
        var dateStr = dateFormat.format(Date())

//===== Механизм запуска окна настроек
        folderPicker = registerForActivityResult(
            ActivityResultContracts.OpenDocumentTree()
        ) { uri ->

            if (uri != null) {
                try {
                    contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION or
                                Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                    )

                    selectedFolderUri = uri
                    prLog("Выбрана папка: ", uri.toString())
                    userConf.userFolderUri = uri.toString()
                    uploadUserConfig(this, userConf)

                    val testConf = loadUserConfig(this)!!
                    prLog("Проверка чтения из файла:")
                    printUserConfig(testConf)
//                    prLog("Конфигурация пользователя после вызова окна выбора папки:")
//                    printUserConfig(userConf)

                } catch (e: Exception) {
                    prLog("Ошибка доступа к папке: ", e.message)
                }
            }
        }
//===== завершение, Механизм запуска окна настроек

        // Проверка от ChatGPT------------------------------
        val now = Date()
        var timeStr1 = timeFormat.format(now)
        // Проверка от ChatGPT, завершение------------------------------

        tvDate.setText(dateFormat.format(now))

        val etMultiLine = findViewById<MyEditText>(R.id.etMultiLine) // переменная поля ввода
        val butAdd = findViewById<Button>(R.id.butAdd) // переменная кнопки "Добавить"


// Обработка нажатия иконки Меню
        drawerLayout = findViewById<DrawerLayout>(R.id.drawerLayout)
        val ivMenu = findViewById<ImageView>(R.id.iv_menu)

        ivMenu.setOnClickListener {
            drawerLayout.openDrawer(GravityCompat.START)
        }
        // завершение, Обработка нажатия иконки Меню
        // Обработчик нажатия кнопки "Добавить"
        var id_Number: Int = -1
        butAdd.setOnClickListener {
            prLog("*** Нажата кнопка 'Добавить' ****************")
            // Увеличение счетчика нажатий "Добавить"
            pressCount++
            prLog("при нажатии кнопки 'Добавить' pressCount", pressCount)
            // Подготовка данных дата-время
            timeStr = timeFormat.format(Date())
            dateStr = dateFormat.format(Date())
            // Проверка, пустое ли поле ввода
            var etMultiLineString = etMultiLine.text.toString()
            var elRs: RecordString

//            logSave(this, "string_logs.log", etMultiLineString, "butAdd.setOnClickListener")


            if (etMultiLineString.isEmpty()) {
                etMultiLine.setBackgroundColor(Color.YELLOW)
//                pressCount++
                prLog("при пустой строке в поле ввода pressCount", pressCount)
//                prLog("pressCount", pressCount.toString())
                if (pressCount == 1) {
                    prLog("клавиша нажата впервые")
                    etMultiLineString = "ожидается ввод данных"
                    val elRs = pressAdd(this@MainActivity, timeStr, dateStr, etMultiLineString)
                    id_Number = elRs.id
                    array_of_records.add(0, elRs)
                    updateList()
                    configStore = collectConfigData(
                        array_of_records,
                        configStore.gpsConfigured
                    )
                    saveAll(this, configStore, userConf, "add", dateStr)
                    printRecordString(elRs)
                    etMultiLine.setBackgroundColor(Color.YELLOW)
                    // Очистка поля
                    etMultiLine.text?.clear()

                }
                if (pressCount > 1) {
//                    prLog("Добавляем пустую запись")
                    prLog("Второе нажатие без ввода данных, pressCount ", pressCount)
                    etMultiLineString = "== пустая запись =="
                    prLog("id_Number перед изменением описания",id_Number)
                    val record = array_of_records.find { it.id == id_Number }
                    record?.descriptionStr = etMultiLineString
//                    val elRs = pressAdd(this@MainActivity, timeStr, dateStr, etMultiLineString)
//                    array_of_records.add(0, elRs)
                    updateList()
                    configStore = collectConfigData(
                        array_of_records,
                        configStore.gpsConfigured
                    )
                    saveAll(this, configStore, userConf, "add", dateStr)
//                    printRecordString(elRs)
                    etMultiLine.setBackgroundColor(Color.WHITE)
                    // Очистка поля
                    etMultiLine.text?.clear()
                    pressCount = 0
                }
            } else {
   // !!! Вставка было утерянного
                elRs = pressAdd(this@MainActivity,timeStr, dateStr, etMultiLineString)

                etMultiLine.text?.clear()
                etMultiLine.setBackgroundColor(Color.WHITE)

                array_of_records.add(0, elRs)
//                updateList()
//                save...
                pressCount = 0
   // завершение !!! Вставка было утерянного
//

                updateList()
                configStore = collectConfigData(
                    array_of_records,
                    configStore.gpsConfigured
                )
////                prLog("Отработал configStore = collectConfigData(array_of_records)")
                saveAll(this, configStore, userConf, "add", dateStr)

//                printRecordString(elRs)
                pressCount = 0
            }
            printArray_of_Records(array_of_records)

        }
// завершение. Обработчик нажатия кнопки "Добавить"

//======= 2 Тестовый обработчик клавиши Enter
        etMultiLine.onEnterPressed = {
            prLog()
            prLog("****** Всем на пол! Работает Enter! ******")

            var etMultiLineString = etMultiLine.text.toString()

            val timeStr = timeFormat.format(Date())
            val dateStr = dateFormat.format(Date())
            var elRs: RecordString

//            logSave(this, "string_logs.log", etMultiLineString, "etMultiLine.onEnterPressed")
            if (!etMultiLineString.isEmpty()) {

//                elRs = pressAdd(this@MainActivity, timeStr, dateStr, emptyRecord)
                elRs = pressAdd(this, timeStr, dateStr, etMultiLineString)
                // Добавляем запись в массив записей

            } else {
                etMultiLineString = "== пустая запись =="
//                elRs = pressAdd(this@MainActivity, timeStr, dateStr, etMultiLineString)
                elRs = pressAdd(this, timeStr, dateStr, etMultiLineString)
            }
            // Очистка поля
            etMultiLine.text?.clear()
            updateList()
//            printRecordString(elRs)
//            printArray_of_String(array_of_records)
            array_of_records.add(0, elRs)
            etMultiLine.setBackgroundColor(Color.WHITE)
            saveAll(this, configStore, userConf, "add", dateStr)
//            saveAll(this, configStore, userConf, "add", dateStr)
//            printConfigStore(configStore)

            pressCount = 0
        }
//======= Обработчик клавиши Enter, завершение
        // Обработчик нажатия кнопки "Погр#(butLoad)"
        val butLoad = findViewById<Button>(R.id.butLoad)
        butLoad.setOnClickListener {
            prLog("*************** butLoad *******")
            var text: String = etMultiLine.text.toString()
            text = text + " П#"
            etMultiLine.setText(text)
            etMultiLine.setSelection(etMultiLine.text!!.length)
            configStore = collectConfigData(
                array_of_records,
                configStore.gpsConfigured
            )

        }
// завершение. Обработчик нажатия кнопки "Погр#(butLoad)"

        // Обработчик нажатия кнопки "Разгр#(butUnload)"
        val butUnload = findViewById<Button>(R.id.butUnload)
        butUnload.setOnClickListener {
            prLog("*************** butLoad *******")
            var text: String = etMultiLine.text.toString()
            text = text + " Р#"
            etMultiLine.setText(text)
            etMultiLine.setSelection(etMultiLine.text!!.length)
        }
// завершение. Обработчик нажатия кнопки "Погр#(butLoad)"

        // Обработчик нажатия кнопки "Начало смены" (butDayOn)"
        val butDayOn = findViewById<Button>(R.id.butDayOn)
        butDayOn.setOnClickListener {
            prLog("*************** butDayOn *******")
            var text: String = etMultiLine.text.toString()
            text = text + " начало смены "
            etMultiLine.setText(text)
            etMultiLine.setSelection(etMultiLine.text!!.length)
        }
        // Обработчик нажатия кнопки 'конец смены' (butDayOff)
        val butDayOff = findViewById<Button>(R.id.butDayOff)
        butDayOff.setOnClickListener {
            prLog("*************** butDayOff  *******")
            var text: String = etMultiLine.text.toString()
            text = text + " конец смены "
            etMultiLine.setText(text)
            etMultiLine.setSelection(etMultiLine.text!!.length)
        }
// завершение. Обработчик нажатия кнопки 'пауза' butPause"
        // Обработчик нажатия кнопки 'пауза' (butPause)
        val butPause = findViewById<Button>(R.id.butPause)
        butPause.setOnClickListener {
            prLog("*************** butPause  *******")
            var text: String = etMultiLine.text.toString()
            text = text + " пауза "
            etMultiLine.setText(text)
            etMultiLine.setSelection(etMultiLine.text!!.length)
        }
// завершение. Обработчик нажатия кнопки 'пауза' butPause"
        // Обработчик нажатия кнопки 'начало' (butBegin)
        val butBegin = findViewById<Button>(R.id.butBegin)
        butBegin.setOnClickListener {
            prLog("*************** butBegin  *******")
            var text: String = etMultiLine.text.toString()
            text = text + " начало"
            etMultiLine.setText(text)
            etMultiLine.setSelection(etMultiLine.text!!.length)
        }
// завершение. Обработчик нажатия кнопки 'начало' butBegin"
        // Обработчик нажатия кнопки 'конец' (butEnd)
        val butEnd = findViewById<Button>(R.id.butEnd)
        butEnd.setOnClickListener {
            prLog("*************** butEnd  *******")
            var text: String = etMultiLine.text.toString()
            text = text + " конец"
            etMultiLine.setText(text)
            etMultiLine.setSelection(etMultiLine.text!!.length)
        }
// завершение. Обработчик нажатия кнопки 'конец' butEnd"
        // Обработчик нажатия кнопки 'прибыл' (butArrived)
        val butArrived = findViewById<Button>(R.id.butArrived)
        butArrived.setOnClickListener {
            prLog("*************** butArrived  *******")
            var text: String = etMultiLine.text.toString()
            text = text + " прибыл"
            etMultiLine.setText(text)
            etMultiLine.setSelection(etMultiLine.text!!.length)
        }
// завершение. Обработчик нажатия кнопки 'прибыл' butGone"
        // Обработчик нажатия кнопки 'убыл' (butGone)
        val butGone = findViewById<Button>(R.id.butGone)
        butGone.setOnClickListener {
            prLog("*************** butGone  *******")
            var text: String = etMultiLine.text.toString()
            text = text + " убыл"
            etMultiLine.setText(text)
            etMultiLine.setSelection(etMultiLine.text!!.length)
        }
// завершение. Обработчик нажатия кнопки 'РРД' butRrd"
        // завершение. Обработчик нажатия кнопки 'конец' butEnd"
        // Обработчик нажатия кнопки 'прибыл' (butArrived)
        val butRrd = findViewById<Button>(R.id.butRrd)
        butRrd.setOnClickListener {
            prLog("*************** butArrived  *******")
            var text: String = etMultiLine.text.toString()
            text = text + " ррд "
            etMultiLine.setText(text)
            etMultiLine.setSelection(etMultiLine.text!!.length)
        }
// завершение. Обработчик нажатия кнопки 'км' (butKm)"
        // Обработчик нажатия кнопки 'км' (butKm)
        val butKm = findViewById<Button>(R.id.butKm)
        butKm.setOnClickListener {
            prLog("*************** butKm  *******")
            var text: String = etMultiLine.text.toString()
            text = text + " км "
            etMultiLine.setText(text)
            etMultiLine.setSelection(etMultiLine.text!!.length)
        }
// завершение. Обработчик нажатия кнопки 'убыл' butGone"

        // ------------------ Завершение блока обработчиков кнопок ------------------------------
        // ------------------------ ListView -------------------------------------
        var listView: ListView? = null

        listView = findViewById(id.lvArray)

        // объявление переменной - меню nav_view
        var nav_view = findViewById<NavigationView>(R.id.nav_view)

        // назначаем объект работы листенера - nav-view
        nav_view.setNavigationItemSelectedListener(this) // в данном случае this обозначает,
        // что листенер будет слушать данный класс

        // ---------- Адаптер ListWiew
        adapter = RecordAdapter(
            this,
            array_of_records
        )

        listView?.adapter = adapter

        // ---- обработка нажатий на элемент listView ----
        listView?.setOnItemClickListener { parent, view, position, id ->

//            Toast.makeText(this, "Pressed item position : $position", Toast.LENGTH_SHORT).show()
//            Toast.makeText(this, "Position: $position, ID: $id", Toast.LENGTH_SHORT).show()
//            Toast.makeText(this, "Position: ${parent.count.toString()}, ID: $id", Toast.LENGTH_SHORT).show()

            Toast.makeText(
                this,
                "Pressed item position : ${array_of_records.get(position).id}",
                Toast.LENGTH_SHORT
            ).show()
        }

        // ВРЕМЕННАЯ !!!! Убить тестовый список
//        array_of_records.clear()
// Сохранение в файл
        prLog("Before saving:")
        prLog("В самом конце:")
        printArray_of_Records(array_of_records)
        printConfigStore(configStore)
        // TEST !!!! Удалить!!!!
//        array_of_records.clear()
//        configStore.maxId = 0
        //
        var configStore = loadUserConfig(this)
//        killUser(this, configStore)
        printUserConfig(configStore)
        uploadTo(this, "mlogger.txt", array_of_records)


//        showFiles(this)
//        this.deleteFile("mlogger_21-12-2026.txt")
//        prLog("-----------------------")
//        showFiles(this)
    }
    /**
     * Функция проверки разрешений для gps-сервисов
     */
// Проверка необходимости первоначальной настройки GPS
    fun checkGpsPermission() {

        if (!configStore.gpsConfigured) {

            AlertDialog.Builder(this)
                .setTitle("Настройка GPS")
                .setMessage(
                    "Разрешить MLogger получать GPS-координаты " +
                            "для записей событий?\n\n" +
                            "Координаты будут запрашиваться только при " +
                            "создании записей. Постоянного отслеживания нет."
                )
                .setPositiveButton("Разрешить") { _, _ ->
                    gpsPermissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                }
                .setNegativeButton("Не разрешать") { _, _ ->
                    configStore.gpsConfigured = true
                    toJson(this, configStore, "mlogger.cfg")
                }
                .setCancelable(false)
                .show()
        }
    }
// завершение, Проверка необходимости первоначальной настройки GPS
    /**
     * Функция обновления адаптера ListView
     */
    fun updateList() {
        prLog("fun updateList() *****************************************************")
        adapter.notifyDataSetChanged()
    }

    /**
     * Функция распечатки в Logcat текущего состояния массива array_of_records
     */
    fun printArray_of_Records(arr: ArrayList<RecordString>) {
        Log.d(
            "TEST",
            "================== Распечатка из fun printArray_of_Records()  ================================="
        )
        Log.d("TEST", "Size of array_of_records = ${arr.size}")
        for (i in arr.indices) {
            Log.d(
                "TEST", "i = $i --> "
                        + "${arr.get(i).id.toString()}, "
                        + "${arr.get(i).dateStr.toString()}, "
                        + "${arr.get(i).timeStr.toString()}, "
                        + "${arr.get(i).kmStr.toString()}, "
                        + "${arr.get(i).rrdStr.toString()}, "
                        + "${arr.get(i).eventStr.toString()}, "
                        + "${arr.get(i).descriptionStr.toString()}, "
            )
        }
    }

    /**
     * Функция-листенер, возвращающая id выбранной опции меню nav_view
     */
    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        drawerLayout = findViewById<DrawerLayout>(R.id.drawerLayout)
        drawerLayout.closeDrawer(GravityCompat.START)
        val dateFormat = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
        var dateStr = dateFormat.format(Date())

        when (item.itemId) {

            R.id.id_save -> {
                if (userConf.userFolderUri.isEmpty()) {

                    AlertDialog.Builder(this)
                        .setTitle("Настройки пользователя")
                        .setMessage("Первоначальная настройка не выполнена. Настроить сейчас?")
                        .setPositiveButton("Да") { _, _ ->
                            showUserSettings(this)
                        }
                        .setNegativeButton("Нет", null)
                        .show()

                } else {

                    printUserConfig(userConf)

                    dateStr = dateFormat.format(Date()).toString()

                    saveAll(this, configStore, userConf, "save", dateStr)
                }
            }

            R.id.id_clear -> {
                prLog("*** R.id.id_clear ->  *****")
                Toast.makeText(this, "Pressed id_clear", Toast.LENGTH_SHORT).show()
                if (userConf.userFolderUri.isNotBlank()) {
                    val clearDir = getClearFilesFolder()

                    if (clearDir != null) {
                        saveBackup(dateStr, clearDir)
                    }
                }
                array_of_records.clear()
                saveAll(this, configStore, userConf, "clear", dateStr)

                updateList()

            } //Toast.makeText(this, "Pressed id_clear", Toast.LENGTH_SHORT).show()
            R.id.id_settings -> {
                Toast.makeText(this, "Pressed id_settings", Toast.LENGTH_SHORT).show()
                userConf = loadUserConfig(this)!!

                prLog("Имеем такую конфигурацию пользователя:")
                printUserConfig(userConf)

                showUserSettings(this) // Вызываем окно выбора папки

                if (userConf.userFolderUri.isNotEmpty()) {
                    showUserSettings(this)
                } else {
                    AlertDialog.Builder(this)
                        .setTitle("Настройки пользователя")
                        .setMessage("Первоначальная настройка не выполнена. Настроить сейчас?")
                        .setPositiveButton("Да") { _, _ ->
                            showUserSettings(this)
                        }
                        .setNegativeButton("Нет", null)
                        .show()
                }
            }

            R.id.kill_user -> {
                Toast.makeText(this, "Pressed kill_user", Toast.LENGTH_SHORT).show()
                killUser(this, userConf)
//                userConf = loadUserConfig(this)!!
                array_of_records.clear()
                uploadTo(this, "mlogger.txt", array_of_records)
                configStore.maxId = 0
                configStore.listFreight = emptyList()

                updateList()
            }
        }
        return true
    }

    /**
     * Функция преобразования данных каждого экземпляра RecordString в одну строковую переменную
     */
    fun makeStringArray(arr: ArrayList<RecordString>): ArrayList<String> {
//        var recordsArr = arr
        var strArr = ArrayList<String>()
        var str: String
        for (i in 0..arr.size - 1) {
            str = "id: " + arr.get(i).id.toString()
            str = str + "   " + arr.get(i).timeStr
            str = str + "   " + arr.get(i).kmStr
            str = str + "   " + arr.get(i).rrdStr
            str = str + "   " + arr.get(i).eventStr
            str = str + "   " + arr.get(i).descriptionStr
            strArr.add(str)

//            Log.d("TEST", "i ${i}:   ${strArr.get(i)}")
//            Log.d("TEST", str)
        }
//        Log.d("TEST", "///////  закончили перобразовывать в строку")
        return strArr
    }

    /**
     * Функция вызова окна настроек
     */

    private fun showUserSettings(context: Context) {
        prLog("*** showUserSettings() *********")
//        val userConf = loadUserConfig(context)

        folderPicker.launch(null)


        // Здесь создаём и показываем окно настроек
    }

    /**
     *Функция объявления подпапки
     */
    fun getClearFilesFolder(): DocumentFile? {

        prLog("*** fun getClearFilesFolder() *****")
        val rootUri = Uri.parse(userConf.userFolderUri)
        val rootDir = DocumentFile.fromTreeUri(this, rootUri)

        return rootDir?.findFile("ClearFiles")
            ?: rootDir?.createDirectory("ClearFiles")
    }

    /**
     *
     */
    fun saveBackup(dateStr: String, clearDir: DocumentFile) {

        val file = clearDir?.createFile(
            "text/plain",
            "mlogger_${dateStr}.clr"
        )

        if (file != null) {
            contentResolver.openOutputStream(file.uri)?.use {
                var str: String = ""
                for (i in array_of_records.indices) {
                    str = array_of_records[i].id.toString() + ";" +
                    array_of_records[i].dateStr + ";" +
                    array_of_records[i].timeStr + ";" +
                    array_of_records[i].kmStr + ";" +
                    array_of_records[i].rrdStr + ";" +
                    array_of_records[i].eventStr + ";" +
                    array_of_records[i].descriptionStr + ";" + "\n"

                    it.write(str.toByteArray())
                }
            }
        }
    }


}

    /**
     * Функция распечатки конфигурации пользователя
     */
    fun printUserConfig(confU: UserConfig?) {
        var userConf = confU
        prLog("Содержимое UserConfig: --------------------------------------------")
        prLog("userConf.userFolderUri: ", userConf!!.userFolderUri)
        prLog("userConf.userFileName: ", userConf.userFileName)
        prLog("userConf.folderName: ", userConf.folderName)
        prLog("userConf.extensionFileName: ", userConf.extensionFileName)
    }


    fun prLog(str: String? = null, value: Any? = null) {
        if (str == null && value == null) {
            Log.d("TEST", "==================================================================")
        } else if (value == null) {
            Log.d("TEST", "-----/ $str")
        } else {
            Log.d("TEST", " $str = $value")
        }
    }


