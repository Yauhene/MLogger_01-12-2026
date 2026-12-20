package com.example.mlogger

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView

class RecordAdapter(
    context: Context,
    private val records: ArrayList<RecordString>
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
        tvTop.text = "id: ${record.id}   ${record.timeStr}   ${record.kmStr} км, ррд: ${record.rrdStr.orEmpty()}"

        // Нижняя строка
        tvBottom.text = "${record.eventStr}   ${record.descriptionStr}"

        return row
    }
}