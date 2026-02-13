package vn.vietlife.pharmaservice.business.nationalprescription.payload.response

import com.fasterxml.jackson.databind.PropertyNamingStrategies
import com.fasterxml.jackson.databind.annotation.JsonNaming
import vn.vietlife.pharmaservice.business.nationalprescription.payload.request.ChanDoan
import vn.vietlife.pharmaservice.business.nationalprescription.payload.request.DotDungThuoc
import vn.vietlife.pharmaservice.business.nationalprescription.payload.request.Thuoc

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy::class)
class NPResponse(
    val maDonThuoc: String,
    val hoTenBenhNhan: String,
    val ngaySinhBenhNhan: String,          // dd/MM/yyyy
    val maDinhDanhYTe: String?,
    val loaiDonThuoc: String,
    val hinhThucDieuTri: Int?,
    val diaChi: String,
    val gioiTinh: Int,
    val canNang: Double?,
    val maSoTheBaoHiemYTe: String?,

    val thongTinDonThuoc: List<Thuoc>,
    val dotDungThuoc: List<DotDungThuoc>?,
    val chanDoan: List<ChanDoan>?,

    val luuY: String?,
    val loiDan: String?,

    val tenBacSi: String?,
    val tenCoSoKhamChuaBenh: String?,
    val soDienThoaiCoSoKhamChuaBenh: String?,

    val ngayGioKeDon: String               // yyyy-MM-dd HH:mm:ss
) {
}