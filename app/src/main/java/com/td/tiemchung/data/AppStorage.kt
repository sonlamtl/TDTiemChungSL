package com.td.tiemchung.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

data class ChildProfile(
    val id: Int,
    val fullName: String,
    val dob: String,
    val gender: String,
    val recordCode: String,
    val nationalImmunizationId: String,
    val address: String,
    val phoneNumber: String,
    val avatarUri: String? = null
)

data class VaccineRecord(
    val id: Int,
    val childId: Int,
    val groupName: String,
    val diseaseName: String,
    val vaccineName: String,
    val dosage: String,
    val doseNumber: String,
    val dateAdministered: String,
    val facility: String,
    val isCompleted: Boolean,
    val note: String = "",
    val enableAlarm: Boolean = true
)

class AppStorage(context: Context) {
    private val prefs = context.getSharedPreferences("td_tiem_chung_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun getChildren(): MutableList<ChildProfile> {
        val json = prefs.getString("children_list", null)
        if (json.isNullOrEmpty()) {
            val defaultChild = ChildProfile(
                id = 1,
                fullName = "NGUYỄN HƯNG LONG",
                dob = "20/02/2024",
                gender = "Nam",
                recordCode = "PA-0303240015 / 2401167780",
                nationalImmunizationId = "707080120240028",
                address = "Tổ 9, KP. Trung Lợi, P. Chơn Thành, TP. Đồng Nai",
                phoneNumber = "0866.493.193"
            )
            val list = mutableListOf(defaultChild)
            saveChildren(list)
            getRecords()
            return list
        }
        val type = object : TypeToken<MutableList<ChildProfile>>() {}.type
        return gson.fromJson(json, type) ?: mutableListOf()
    }

    fun saveChildren(list: List<ChildProfile>) {
        prefs.edit().putString("children_list", gson.toJson(list)).apply()
    }

    fun getRecords(): MutableList<VaccineRecord> {
        val json = prefs.getString("records_list", null)
        if (json.isNullOrEmpty()) {
            val initVaccines = mutableListOf(
                VaccineRecord(1, 1, "TCMR", "Lao", "BCG", "-", "Sơ sinh", "21/02/2024", "Bệnh viện Từ Dũ", true),
                VaccineRecord(2, 1, "TCMR", "Viêm gan B", "VGB (Sơ sinh)", "-", "Sơ sinh", "21/02/2024", "Bệnh viện Từ Dũ", true),
                VaccineRecord(3, 1, "6 trong 1", "Bạch hầu, Ho gà, Uốn ván, Bại liệt, VGB, Hib", "Hexaxim", "0,5 ml", "Mũi 4 (Nhắc)", "06/07/2025", "PKĐK Hạnh Phúc", true),
                VaccineRecord(4, 1, "Phế cầu", "Bệnh do Phế cầu", "Prevenar 20", "0,5 ml", "Mũi bổ sung", "25/10/2026", "VNVC Chơn Thành", true),
                VaccineRecord(5, 1, "Tay chân miệng", "Tay chân miệng (EV71)", "Envacgen (EV71)", "0,5 ml", "Mũi 2", "13/12/2026", "VNVC Chơn Thành", true),
                VaccineRecord(6, 1, "Lịch nhắc", "Cúm mùa", "Influvac Tetra", "0,5 ml", "Mũi nhắc hằng năm", "02/08/2027", "VNVC Chơn Thành", false, enableAlarm = true),
                VaccineRecord(7, 1, "Lịch nhắc", "Viêm não Nhật Bản B", "Imojev", "0,5 ml", "Nhắc theo chỉ định", "01/08/2027", "VNVC Chơn Thành", false, enableAlarm = true),
                VaccineRecord(8, 1, "Lịch nhắc", "Sởi - Quai bị - Rubella", "Priorix", "0,5 ml", "Mũi 3", "23/03/2028", "PKĐK Hạnh Phúc", false, enableAlarm = true),
                VaccineRecord(9, 1, "Lịch nhắc", "Bạch hầu - Ho gà - Uốn ván - Bại liệt", "Hexaxim", "0,5 ml", "Nhắc mốc 4 tuổi", "06/07/2028", "PKĐK Hạnh Phúc", false, enableAlarm = true)
            )
            saveRecords(initVaccines)
            return initVaccines
        }
        val type = object : TypeToken<MutableList<VaccineRecord>>() {}.type
        return gson.fromJson(json, type) ?: mutableListOf()
    }

    fun saveRecords(list: List<VaccineRecord>) {
        prefs.edit().putString("records_list", gson.toJson(list)).apply()
    }
}
