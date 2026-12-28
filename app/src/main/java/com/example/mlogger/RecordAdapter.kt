package com.example.mlogger

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView

class RecordAdapter(
    context: Context,
    private val records: ArrayList<RecordString>,
    var firstStr: String = "",
    var secondStr: String = ""
) : ArrayAdapter<RecordString>(
    context,
    R.layout.item_record,
    records
) {

    override fun getView(
        position: Int,
        convertView: View?,
        parent: ViewGroup
    ): View {

        val row = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_record, parent, false)

        val tvTop = row.findViewById<TextView>(R.id.tvRecordTop)
        val tvBottom = row.findViewById<TextView>(R.id.tvRecordBottom)

        val record = records[position]


        // Верхняя строка
        firstStr = "id: ${record.id}  ${record.timeStr}"
        if (record.kmStr.isNotEmpty() == true) {
            firstStr = firstStr + " ${record.kmStr} км,"
        }
        if (record.rrdStr?.isNotEmpty() == true) {
            firstStr = firstStr + "  ррд:${record.rrdStr.orEmpty()}"
        }

        tvTop.text = firstStr

        // Нижняя строка
        secondStr = "${record.eventStr}  ${record.descriptionStr}"
        if (record.locStr.isNotEmpty() == true) {
            secondStr = secondStr + " gps:${record.locStr}"
        }
        tvBottom.text = secondStr

        return row
    }
}