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
    private const val STORAGE_VERSION = 2

    private fun ensureFreshStorage(ctx: Context) {
        val prefs = ctx.getSharedPreferences("td_vaccine", Context.MODE_PRIVATE)
        if (prefs.getInt("storage_ver", 1) < STORAGE_VERSION) {
            prefs.edit().clear().putInt("storage_ver", STORAGE_VERSION).apply()
        }
    }

    fun loadChildren(ctx: Context): MutableList<ChildProfile> {
        ensureFreshStorage(ctx)
        val prefs = ctx.getSharedPreferences("td_vaccine", Context.MODE_PRIVATE)
        val json = prefs.getString("children", null)
        if (json == null) {
            val defaultChild = ChildProfile(
                1,
                "NGUYỄN HƯNG LONG",
                "20/02/2024",
                "Nam",
                "PA-0303240015 / 2401167780",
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
        ensureFreshStorage(ctx)
        val prefs = ctx.getSharedPreferences("td_vaccine", Context.MODE_PRIVATE)
        val json = prefs.getString("records", null)
        if (json == null) {
            val init = mutableListOf(
                // 1. NHÓM TIÊM CHỦNG MỞ RỘNG (TẠI BỆNH VIỆN SAU SINH)
                VaccineRecord(1, 1, "TCMR", "Lao", "BCG", "-", "Sơ sinh", "21/02/2024", "Bệnh viện Từ Dũ", true, note = "Miễn phí theo TCMR (Giá tham khảo: 165.000đ)", cost = 0L),
                VaccineRecord(2, 1, "TCMR", "Viêm gan B", "VGB (Sơ sinh)", "-", "Sơ sinh", "21/02/2024", "Bệnh viện Từ Dũ", true, note = "Miễn phí theo TCMR (Giá tham khảo: 245.000đ)", cost = 0L),

                // 2. NHÓM VẮC-XIN 6 TRONG 1, TIÊU CHẢY & CÚM MÙA
                VaccineRecord(3, 1, "6 trong 1", "Bạch hầu, Ho gà, Uốn ván, Bại liệt, VGB, Hib", "Hexaxim", "0,5 ml", "Mũi 1", "18/04/2024", "PKĐK Hạnh Phúc (Chơn Thành)", true, cost = 995000L),
                VaccineRecord(4, 1, "6 trong 1", "Bạch hầu, Ho gà, Uốn ván, Bại liệt, VGB, Hib", "Hexaxim", "0,5 ml", "Mũi 2", "19/05/2024", "PKĐK Hạnh Phúc (Chơn Thành)", true, cost = 995000L),
                VaccineRecord(5, 1, "6 trong 1", "Bạch hầu, Ho gà, Uốn ván, Bại liệt, VGB, Hib", "Hexaxim", "0,5 ml", "Mũi 3", "23/06/2024", "PKĐK Hạnh Phúc (Chơn Thành)", true, cost = 995000L),
                VaccineRecord(6, 1, "6 trong 1", "Bạch hầu, Ho gà, Uốn ván, Bại liệt, VGB, Hib", "Hexaxim", "0,5 ml", "Mũi 4 (Nhắc)", "06/07/2025", "PKĐK Hạnh Phúc (Chơn Thành)", true, cost = 995000L),
                VaccineRecord(7, 1, "Rota", "Tiêu chảy do Rotavirus", "Rotarix", "1,5 ml", "Mũi 1", "18/04/2024", "PKĐK Hạnh Phúc (Chơn Thành)", true, cost = 928000L),
                VaccineRecord(8, 1, "Rota", "Tiêu chảy do Rotavirus", "Rotarix", "1,5 ml", "Mũi 2", "19/05/2024", "PKĐK Hạnh Phúc (Chơn Thành)", true, cost = 928000L),
                VaccineRecord(9, 1, "Cúm mùa", "Cúm mùa", "Influvac Tetra", "0,5 ml", "Mũi 1", "25/08/2024", "VNVC Trung Tâm Tiêm Chủng (Bàu Bàng)", true, cost = 356000L),
                VaccineRecord(10, 1, "Cúm mùa", "Cúm mùa", "Influvac Tetra", "0,5 ml", "Mũi 2", "27/10/2024", "VNVC Trung Tâm Tiêm Chủng (Bàu Bàng)", true, cost = 356000L),
                VaccineRecord(11, 1, "Cúm mùa", "Cúm mùa", "Influvac Tetra", "0,5 ml", "Mũi nhắc", "02/08/2026", "VNVC Trung Tâm Tiêm Chủng (Chơn Thành)", true, cost = 356000L),

                // 3. NHÓM PHẾ CẦU, NÃO MÔ CẦU & TAY CHÂN MIỆNG
                VaccineRecord(12, 1, "Phế cầu", "Bệnh do Phế cầu", "Synflorix", "0,5 ml", "Mũi 1", "18/04/2024", "PKĐK Hạnh Phúc (Chơn Thành)", true, cost = 1045000L),
                VaccineRecord(13, 1, "Phế cầu", "Bệnh do Phế cầu", "Synflorix", "0,5 ml", "Mũi 2", "19/05/2024", "PKĐK Hạnh Phúc (Chơn Thành)", true, cost = 1045000L),
                VaccineRecord(14, 1, "Phế cầu", "Bệnh do Phế cầu", "Synflorix", "0,5 ml", "Mũi 3", "23/06/2024", "PKĐK Hạnh Phúc (Chơn Thành)", true, cost = 1045000L),
                VaccineRecord(15, 1, "Phế cầu", "Bệnh do Phế cầu", "Synflorix", "0,5 ml", "Mũi 4 (Nhắc)", "27/04/2025", "PKĐK Hạnh Phúc (Chơn Thành)", true, cost = 1045000L),
                VaccineRecord(16, 1, "Phế cầu", "Bệnh do Phế cầu", "Prevenar 20", "0,5 ml", "Mũi bổ sung", "25/10/2026", "VNVC Trung Tâm Tiêm Chủng (Chơn Thành)", true, cost = 1750000L),
                VaccineRecord(17, 1, "Não mô cầu", "Não mô cầu nhóm B", "Bexsero", "0,5 ml", "Mũi 1", "25/08/2024", "VNVC Trung Tâm Tiêm Chủng (Bàu Bàng)", true, cost = 1820000L),
                VaccineRecord(18, 1, "Não mô cầu", "Não mô cầu nhóm B", "Bexsero", "0,5 ml", "Mũi 2", "27/10/2024", "VNVC Trung Tâm Tiêm Chủng (Bàu Bàng)", true, cost = 1820000L),
                VaccineRecord(19, 1, "Não mô cầu", "Não mô cầu nhóm B", "Bexsero", "0,5 ml", "Mũi 3 (Nhắc)", "27/05/2025", "PKĐK Hạnh Phúc (Chơn Thành)", true, cost = 1820000L),
                VaccineRecord(20, 1, "Não mô cầu", "Não mô cầu A, C, Y, W-135", "Menactra", "0,5 ml", "Mũi 1", "22/12/2024", "PKĐK Hạnh Phúc (Chơn Thành)", true, cost = 1370000L),
                VaccineRecord(21, 1, "Não mô cầu", "Não mô cầu A, C, Y, W-135", "Menactra", "0,5 ml", "Mũi 2", "27/04/2025", "PKĐK Hạnh Phúc (Chơn Thành)", true, cost = 1370000L),
                VaccineRecord(22, 1, "Tay chân miệng", "Tay chân miệng (EV71)", "Envacgen (EV71)", "0,5 ml", "Mũi 1", "11/10/2026", "VNVC Trung Tâm Tiêm Chủng (Chơn Thành)", true, cost = 1850000L),
                VaccineRecord(23, 1, "Tay chân miệng", "Tay chân miệng (EV71)", "Envacgen (EV71)", "0,5 ml", "Mũi 2", "13/12/2026", "VNVC Trung Tâm Tiêm Chủng (Chơn Thành)", true, cost = 1850000L),

                // 4. NHÓM SỞI - QUAI BỊ - RUBELLA, THỦY ĐẬU, VIÊM GAN A & VIÊM NÃO NHẬT BẢN
                VaccineRecord(24, 1, "Sởi", "Sởi", "Sởi đơn (MVVac)", "-", "Mũi 1", "25/11/2024", "Trạm Y tế P. Minh Long (Cũ)", true, note = "Miễn phí theo TCMR (Giá tham khảo: 265.000đ)", cost = 0L),
                VaccineRecord(25, 1, "SMR", "Sởi - Quai bị - Rubella", "Priorix", "0,5 ml", "Mũi 2", "23/03/2025", "PKĐK Hạnh Phúc (Chơn Thành)", true, cost = 565000L),
                VaccineRecord(26, 1, "Thủy đậu", "Thủy đậu", "Varilrix", "0,5 ml", "Mũi 1", "23/03/2025", "PKĐK Hạnh Phúc (Chơn Thành)", true, cost = 1155000L),
                VaccineRecord(27, 1, "Thủy đậu", "Thủy đậu", "Varilrix", "0,5 ml", "Mũi 2", "10/08/2025", "PKĐK Hạnh Phúc (Chơn Thành)", true, cost = 1155000L),
                VaccineRecord(28, 1, "Viêm gan A", "Viêm gan A", "Avaxim 80U", "0,5 ml", "Mũi 1", "10/08/2025", "VNVC Trung Tâm Tiêm Chủng (Bàu Bàng)", true, cost = 702000L),
                VaccineRecord(29, 1, "Viêm gan A", "Viêm gan A", "Avaxim 80U", "0,5 ml", "Mũi 2", "11/10/2026", "VNVC Trung Tâm Tiêm Chủng (Chơn Thành)", true, cost = 702000L),
                VaccineRecord(30, 1, "Viêm não NB", "Viêm não Nhật Bản B", "Imojev", "0,5 ml", "Mũi 1", "25/11/2024", "PKĐK Hạnh Phúc (Chơn Thành)", true, cost = 968000L),
                VaccineRecord(31, 1, "Viêm não NB", "Viêm não Nhật Bản B", "Imojev", "0,5 ml", "Mũi 2", "02/08/2026", "VNVC Trung Tâm Tiêm Chủng (Chơn Thành)", true, cost = 968000L),

                // 5. GHI CHÚ LỊCH HẸN TIÊM NHẮC LẠI & CHI PHÍ DỰ KIẾN
                VaccineRecord(32, 1, "Lịch nhắc", "Cúm mùa", "Influvac Tetra", "0,5 ml", "Nhắc hằng năm", "02/08/2027", "VNVC Chơn Thành", false, note = "Dự kiến tiêm nhắc lại định kỳ hằng năm.", cost = 356000L),
                VaccineRecord(33, 1, "Lịch nhắc", "Viêm não Nhật Bản B", "Imojev", "0,5 ml", "Nhắc theo chỉ định", "01/08/2027", "VNVC Chơn Thành", false, note = "Tháng 08/2027: Theo dõi / nhắc lại theo chỉ định của bác sĩ.", cost = 968000L),
                VaccineRecord(34, 1, "Lịch nhắc", "Sởi - Quai bị - Rubella", "Priorix", "0,5 ml", "Mũi 3 (Nhắc)", "23/03/2028", "PKĐK Hạnh Phúc (Chơn Thành)", false, note = "Dự kiến tiêm nhắc lại mũi 3.", cost = 565000L),
                VaccineRecord(35, 1, "Lịch nhắc", "Bạch hầu - Ho gà - Uốn ván - Bại liệt", "Hexaxim / Tetraxim", "0,5 ml", "Nhắc mốc 4 tuổi", "06/07/2028", "PKĐK Hạnh Phúc (Chơn Thành)", false, note = "Dự kiến tiêm nhắc lại mốc 4 tuổi (Giá: 458.000 - 995.000đ).", cost = 995000L),
                VaccineRecord(36, 1, "Lịch nhắc", "Não mô cầu A, C, Y, W-135", "Menactra", "0,5 ml", "Nhắc lúc 7 & 15 tuổi", "20/02/2031", "VNVC Chơn Thành", false, note = "Ghi chú mốc tiêm nhắc lúc 7 tuổi và 15 tuổi (1.370.000đ/mũi).", cost = 1370000L)
            )
            saveRecords(ctx, init)
            return init
        }
        val type = object : TypeToken<MutableList<VaccineRecord>>() {}.type
        return gson.fromJson(json, type)
    }

    fun saveRecords(ctx: Context, list: List<VaccineRecord>) {
