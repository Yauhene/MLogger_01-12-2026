package com.example.mlogger

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.MenuItem
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.mlogger.ui.theme.MLoggerTheme
import com.google.android.material.navigation.NavigationView
import com.example.mlogger.R.id

class MainActivity : ComponentActivity(), NavigationView.OnNavigationItemSelectedListener {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
//        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        var listView: ListView? = null

        listView = findViewById(id.lvArray)

        var array_of_records = ArrayList<RecordString>() // массив RecordString
        //??????? временная процедура заполнения массива
//        temporaryPlug(array_of_records)

        // объявление переменной - меню nav_view
        var nav_view = findViewById<NavigationView>(R.id.nav_view)

        // назначаем объект работы листенера - nav-view
        nav_view.setNavigationItemSelectedListener(this) // в данном случае this обозначает,
        // что листенер будет слушать данный класс

    // ---------- Адаптер ListWiew
        val adapter = ArrayAdapter(
            this,
            R.layout.item_record,
            R.id.tvRecord,
            makeStringArray(array_of_records)
        )

        listView?.adapter = adapter
        // ---- обработка нажатий на элемент listView ----
        listView?.setOnItemClickListener{parent, view, position, id ->

//            Toast.makeText(this, "Pressed item position : $position", Toast.LENGTH_SHORT).show()
//            Toast.makeText(this, "Position: $position, ID: $id", Toast.LENGTH_SHORT).show()
//            Toast.makeText(this, "Position: ${parent.count.toString()}, ID: $id", Toast.LENGTH_SHORT).show()

            Toast.makeText(this, "Pressed item position : ${array_of_records.get(position).id}", Toast.LENGTH_SHORT).show()


        }
        array_of_records = loadFrom(this, "mlogger.txt")
        Log.d("TEST", "Print from MainActivity")
        arrPrint(array_of_records)
//        uploadTo(this, "mlogger.txt", array_of_records)

    }



    /**
     * Временная процедура, заполнение массива array_of_records из RecordString данными  */
    fun temporaryPlug(arr: ArrayList<RecordString>) {
        Log.d("TEST", "Start of plug")
        arr.add(RecordString(1, "28-11-2026", "11:03","подъем", "состоялся"))
        arr.add(RecordString(2, "28-11-2026", "11:04","глаза", "продрал"))
        arr.add(RecordString(3, "28-11-2026", "11:06","жопу", "почесал"))
        arr.add(RecordString(374, "28-11-2026", "11:13","зубы", "проигнорил"))
        arr.add(RecordString(5, "28-11-2026", "12:03","Android Studio", "запустил"))
        arr.add(RecordString(6, "28-11-2026", "13:08","подъем", "состоялся"))
        arr.add(RecordString(7, "28-11-2026", "13:24","глаза", "продрал"))
        arr.add(RecordString(8, "28-11-2026", "14:06","жопу", "почесал"))
        arr.add(RecordString(9, "28-11-2026", "14:13","зубы", "проигнорил"))
        arr.add(RecordString(10, "28-11-2026", "16:03","Android Studio", "запустил"))
//        arrPrint(arr)
    }

    /**
     * Функция распечатки в Logcat текущего состояния массива array_of_records
     */
    fun arrPrint(arr: ArrayList<RecordString>) {
        Log.d("TEST", "================== Распечатка =================================")
        arrPrint(arr)
        Log.d("TEST", "Size of array_of_records = ${arr.size}")
        for (i in arr.indices) {
            Log.d("TEST", "i = $i --> "
                   + "${arr.get(i).id.toString()}, "
                    + "${arr.get(i).dateStr.toString()}, "
                    + "${arr.get(i).timeStr.toString()}, "
                    + "${arr.get(i).eventStr.toString()}, "
                    + "${arr.get(i).descriptionStr.toString()}, "
            )
        }

        Log.d("TEST", "================== Конец распечатки ============================")
    }


    /**
     * Функция-листенер, возвращающая id выбранной опции меню nav_view
     */
    override fun onNavigationItemSelected(item: MenuItem): Boolean {

        when(item.itemId) {
            R.id.id_save -> Toast.makeText(this, "Pressed id_save", Toast.LENGTH_SHORT).show()
            R.id.id_clear -> Toast.makeText(this, "Pressed id_clear", Toast.LENGTH_SHORT).show()
        }
        return true
    }

    /**
     * Функция преобразования данных каждого экземпляра RecordString в одну строковую переменную
     */
    fun makeStringArray(arr: ArrayList<RecordString>) : ArrayList<String> {
//        var recordsArr = arr
        var strArr = ArrayList<String>()
        var str: String
        Log.d("TEST", "///////  погнали перобразовывать в строку")
        Log.d("TEST", "а у нас тут вот столько: " + arr.size)
//        arrPrint(arr)
        Log.d("TEST", "Size of array_of_records = ${arr.size}")
//        for (i in arr.indices) {
//            Log.d("TEST", "i = $i --> "
//                    + " ${arr.get(i).id.toString()}, "
//                    + " ${arr.get(i).dateStr.toString()}, "
//                    + " ${arr.get(i).timeStr.toString()}, "
//                    + " ${arr.get(i).eventStr.toString()}, "
//                    + " ${arr.get(i).descriptionStr.toString()}, "
//            )}
//        arrPrint(arr)
        for (i in 0..arr.size-1) {
            str = "id: " + arr.get(i).id.toString()
            str = str + "   " + arr.get(i).timeStr
            str = str + "   " + arr.get(i).eventStr
            str = str + "   " + arr.get(i).descriptionStr
            strArr.add(str)

//            Log.d("TEST", "i ${i}:   ${strArr.get(i)}")
            Log.d("TEST", str)
        }
        Log.d("TEST", "///////  закончили перобразовывать в строку")
        return strArr
    }


}


