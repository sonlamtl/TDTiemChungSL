package com.td.tiemchung.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

data class ChildProfile(
    val id: Int, val fullName: String, val dob: String, val gender: String,
    val recordCode: String, val nationalImmunizationId: String,
    val address: String, val phoneNumber: String, val avatarUri: String? = null,
    val weight: String = "12,5 kg", val height: String = "86 cm"
)

data class VaccineRecord(
    val id: Int, val childId: Int, val groupName: String, val diseaseName: String,
    val vaccineName: String, val dosage: String, val doseNumber: String,
    val dateAdministered: String, val facility: String,
    val isCompleted: Boolean, val enableAlarm: Boolean = true, val note: String = "",
    val cost: Long = 0L
)

object AppStorage {
    private val gson = Gson()

    fun loadChildren(ctx: Context): MutableList<ChildProfile> {
        val prefs = ctx.getSharedPreferences("td_vaccine", Context.MODE_PRIVATE)
        val json = prefs.getString("children", null)
        if (json == null) {
            val defaultChild = ChildProfile(
                1,
                "NGUYỄN HƯNG LONG",
                "20/02/2024",
                "Nam",
                "PA-0303240015",
                "707080120240028",
                "Tổ 9, KP. Trung Lợi, P. Chơn Thành, TP. Đồng Nai",
                "0866.493.193"
            )
            saveChildren(ctx, listOf(defaultChild))
            return mutableListOf(defaultChild)
        }
        val type = object : TypeToken<MutableList<ChildProfile>>() {}.type
        return gson.fromJson(json, type)
    }

    fun saveChildren(ctx: Context, list: List<ChildProfile>) {
        ctx.getSharedPreferences("td_vaccine", Context.MODE_PRIVATE)
            .edit().putString("children", gson.toJson(list)).apply()
    }

    fun loadRecords(ctx: Context): MutableList<VaccineRecord> {
        val prefs = ctx.getSharedPreferences("td_vaccine", Context.MODE_PRIVATE)
        val json = prefs.getString("records", null)
        if (json == null) {
            val init = mutableListOf(
                VaccineRecord(1, 1, "TCMR", "Lao", "BCG", "-", "Sơ sinh", "21/02/2024", "Bệnh viện Từ Dũ", true),
                VaccineRecord(2, 1, "TCMR", "Viêm gan B", "VGB (Sơ sinh)", "-", "Sơ sinh", "21/02/2024", "Bệnh viện Từ Dũ", true),
                VaccineRecord(3, 1, "6 trong 1", "Bệnh 6 trong 1", "Hexaxim", "0,5 ml", "Mũi 1", "22/04/2024", "VNVC Chơn Thành", true),
                VaccineRecord(4, 1, "Rota", "Tiêu chảy Rota", "Rotarix", "1,5 ml", "Mũi 1", "22/04/2024", "VNVC Chơn Thành", true),
                VaccineRecord(5, 1, "Phế cầu", "Bệnh do Phế cầu", "Synflorix", "0,5 ml", "Mũi 1", "22/04/2024", "VNVC Chơn Thành", true),
                VaccineRecord(6, 1, "6 trong 1", "Bệnh 6 trong 1", "Hexaxim", "0,5 ml", "Mũi 2", "27/05/2024", "VNVC Chơn Thành", true),
                VaccineRecord(7, 1, "Rota", "Tiêu chảy Rota", "Rotarix", "1,5 ml", "Mũi 2", "27/05/2024", "VNVC Chơn Thành", true),
                VaccineRecord(8, 1, "Phế cầu", "Bệnh do Phế cầu", "Synflorix", "0,5 ml", "Mũi 2", "27/05/2024", "VNVC Chơn Thành", true),
                VaccineRecord(9, 1, "6 trong 1", "Bệnh 6 trong 1", "Hexaxim", "0,5 ml", "Mũi 3", "01/07/2024", "VNVC Chơn Thành", true),
                VaccineRecord(10, 1, "Phế cầu", "Bệnh do Phế cầu", "Synflorix", "0,5 ml", "Mũi 3", "01/07/2024", "VNVC Chơn Thành", true),
                VaccineRecord(11, 1, "Não mô cầu", "Viêm màng não B", "Bexsero", "0,5 ml", "Mũi 1", "07/08/2024", "VNVC Chơn Thành", true),
                VaccineRecord(12, 1, "Cúm mùa", "Cúm mùa", "Vaxigrip Tetra", "0,5 ml", "Mũi 1", "07/09/2024", "VNVC Chơn Thành", true),
                VaccineRecord(13, 1, "Não mô cầu", "Viêm màng não B", "Bexsero", "0,5 ml", "Mũi 2", "07/10/2024", "VNVC Chơn Thành", true),
                VaccineRecord(14, 1, "Cúm mùa", "Cúm mùa", "Vaxigrip Tetra", "0,5 ml", "Mũi 2", "07/10/2024", "VNVC Chơn Thành", true),
                VaccineRecord(15, 1, "Sởi", "Sởi đơn", "MVVAC", "0,5 ml", "Mũi 1", "23/11/2024", "TYT Chơn Thành", true),
                VaccineRecord(16, 1, "Viêm não NB", "Viêm não Nhật Bản", "Imojev", "0,5 ml", "Mũi 1", "22/02/2025", "PKĐK Hạnh Phúc", true),
                VaccineRecord(17, 1, "Thủy đậu", "Thủy đậu", "Varilix", "0,5 ml", "Mũi 1", "22/02/2025", "PKĐK Hạnh Phúc", true),
                VaccineRecord(18, 1, "SMR", "Sởi - Quai bị - Rubella", "Priorix", "0,5 ml", "Mũi 1", "23/03/2025", "PKĐK Hạnh Phúc", true),
                VaccineRecord(19, 1, "Phế cầu", "Bệnh do Phế cầu", "Synflorix", "0,5 ml", "Mũi 4 (Nhắc)", "29/04/2025", "VNVC Chơn Thành", true),
                VaccineRecord(20, 1, "6 trong 1", "Bệnh 6 trong 1", "Hexaxim", "0,5 ml", "Mũi 4 (Nhắc)", "06/07/2025", "PKĐK Hạnh Phúc", true),
                VaccineRecord(21, 1, "Viêm gan A", "Viêm gan A", "Avaxim 80U", "0,5 ml", "Mũi 1", "09/08/2025", "PKĐK Hạnh Phúc", true),
                VaccineRecord(22, 1, "Cúm mùa", "Cúm mùa", "Influvac Tetra", "0,5 ml", "Mũi nhắc", "02/08/2026", "VNVC Chơn Thành", true),
                VaccineRecord(23, 1, "Viêm gan A", "Viêm gan A", "Avaxim 80U", "0,5 ml", "Mũi 2", "02/08/2026", "VNVC Chơn Thành", true),
                VaccineRecord(24, 1, "Phế cầu", "Bệnh do Phế cầu", "Prevenar 20", "0,5 ml", "Mũi bổ sung", "25/10/2026", "VNVC Chơn Thành", true),
                VaccineRecord(25, 1, "Tay chân miệng", "Tay chân miệng (EV71)", "Envacgen (EV71)", "0,5 ml", "Mũi 1", "08/11/2026", "VNVC Chơn Thành", true),
                VaccineRecord(26, 1, "Tay chân miệng", "Tay chân miệng (EV71)", "Envacgen (EV71)", "0,5 ml", "Mũi 2", "13/12/2026", "VNVC Chơn Thành", true),
                VaccineRecord(27, 1, "Lịch nhắc", "Cúm mùa", "Influvac Tetra", "0,5 ml", "Mũi nhắc hằng năm", "02/08/2027", "VNVC Chơn Thành", false),
                VaccineRecord(28, 1, "Lịch nhắc", "Viêm não Nhật Bản B", "Imojev", "0,5 ml", "Nhắc theo chỉ định", "01/08/2027", "VNVC Chơn Thành", false),
                VaccineRecord(29, 1, "Lịch nhắc", "Sởi - Quai bị - Rubella", "Priorix", "0,5 ml", "Mũi 3", "23/03/2028", "PKĐK Hạnh Phúc", false),
                VaccineRecord(30, 1, "Lịch nhắc", "Bạch hầu - Ho gà - Uốn ván - Bại liệt", "Hexaxim", "0,5 ml", "Nhắc mốc 4 tuổi", "06/07/2028", "PKĐK Hạnh Phúc", false),
                VaccineRecord(31, 1, "Lịch nhắc", "Thủy đậu", "Varilix", "0,5 ml", "Mũi 2 (Nhắc)", "22/02/2029", "PKĐK Hạnh Phúc", false)
            )
            saveRecords(ctx, init)
            return init
        }
        val type = object : TypeToken<MutableList<VaccineRecord>>() {}.type
        return gson.fromJson(json, type)
    }

    fun saveRecords(ctx: Context, list: List<VaccineRecord>) {
        ctx.getSharedPreferences("td_vaccine", Context.MODE_PRIVATE)
            .edit().putString("records", gson.toJson(list)).apply()
    }
}
