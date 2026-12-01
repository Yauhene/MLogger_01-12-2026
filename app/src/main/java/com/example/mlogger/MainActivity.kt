package com.example.mlogger

import android.os.Bundle
import android.util.Log
import android.view.MenuItem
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

class MainActivity : ComponentActivity(), NavigationView.OnNavigationItemSelectedListener {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
//        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        var array_of_records = ArrayList<RecordString>() // массив RecordString
        temporaryPlug(array_of_records) // временная процедура заполнения массива

        // объявление переменной - меню nav_view
        var nav_view = findViewById<NavigationView>(R.id.nav_view)

        // назначаем объект работы листенера - nav-view
        nav_view.setNavigationItemSelectedListener(this) // в данном случае this обозначает,
                                                        // что листенер будет слушать данный класс
    }

    /**
     * Временная процедура, заполнение массива array_of_records из RecordString данными  */
    fun temporaryPlug(arr: ArrayList<RecordString>) {
        Log.d("TEST", "Start of plug")
        arr.add(RecordString(1, "28-11-2026", "11:03","подъем", "состоялся"))
        arr.add(RecordString(1, "28-11-2026", "11:04","глаза", "продрал"))
        arr.add(RecordString(1, "28-11-2026", "11:06","жопу", "почесал"))
        arr.add(RecordString(1, "28-11-2026", "11:13","зубы", "проигнорил"))
        arr.add(RecordString(1, "28-11-2026", "11:03","Android Studio", "запустил"))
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

}


