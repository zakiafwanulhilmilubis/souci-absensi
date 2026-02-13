package com.example.souci_absensi.data.utils

import com.example.souci_absensi.data.model.HistoryItem
import com.example.souci_absensi.data.response.HistoryAbsensiItem
import java.text.SimpleDateFormat
import java.util.*

fun HistoryAbsensiItem.toHistoryItem(): HistoryItem {

    val input = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val output = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale("id"))

    val formattedDate = runCatching {
        output.format(input.parse(tanggal)!!)
    }.getOrDefault(tanggal)

    return HistoryItem(
        date = formattedDate,
        hours = totalKerja,
        shiftType = shift?.namaShift ?: "-",
        shiftJamMasuk = shift?.jamMasuk ?: "-",
        shiftJamKeluar = shift?.jamPulang ?: "-",
        jamMasuk = jamMasuk ?: "-",
        jamKeluar = jamPulang ?: "-",
        status = status,
        isOnTime = status.equals("Tepat Waktu", true)


    )
}
