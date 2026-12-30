package com.td.tiemchung.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

data class GrowthRecord(
    val id: Int,
    val childId: Int,
    val monthLabel: String,
    val date: String,
    val weight: String,
    val height: String
)

object GrowthStorage {
    private val gson = Gson()

    fun load(ctx: Context): MutableList<GrowthRecord> {
        val prefs = ctx.getSharedPreferences("td_vaccine", Context.MODE_PRIVATE)
        val json = prefs.getString("growth_records", null)
        if (json == null) {
            val init = mutableListOf(
                GrowthRecord(1, 1, "Sơ sinh", "20/02/2024", "3,3 kg", "50 cm"),
                GrowthRecord(2, 1, "12 tháng", "20/02/2025", "9,8 kg", "76 cm"),
                GrowthRecord(3, 1, "24 tháng", "20/02/2026", "12,5 kg", "86 cm")
            )
            save(ctx, init)
            return init
        }
        val type = object : TypeToken<MutableList<GrowthRecord>>() {}.type
        return gson.fromJson(json, type)
    }

    fun save(ctx: Context, list: List<GrowthRecord>) {
        ctx.getSharedPreferences("td_vaccine", Context.MODE_PRIVATE)
            .edit().putString("growth_records", gson.toJson(list)).apply()
    }
}
