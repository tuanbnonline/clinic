package vn.vietlife.pharmaservice.business.nationalprescription.payload.request

import com.fasterxml.jackson.databind.PropertyNamingStrategies
import com.fasterxml.jackson.databind.annotation.JsonNaming

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy::class)
class NPUpdateRequest(
    val maDonThuoc: String,

    val thongTinThuoc: List<ThuocBan>,

    val maDinhDanhCoSoCungUngThuoc: String,
    val tenCoSoCungUngThuoc: String,
    val soDienThoaiCoSoCungUngThuoc: String,
    val diaChiCoSoCungUngThuoc: String,

    val maHoaDon: String
)

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy::class)
data class ThuocBan(
    val maThuocDaKeDon: String,   // mã thuốc từ đơn bác sĩ
    val maThuoc: String,          // mã thuốc thực tế bán (có thể thay thế)
    val bietDuoc: String,
    val tenThuoc: String,
    val donViTinh: String,

    val soLuong: Double,          // số lượng kê
    val soLuongBan: Double,       // số lượng thực bán

    val cachDung: String
)