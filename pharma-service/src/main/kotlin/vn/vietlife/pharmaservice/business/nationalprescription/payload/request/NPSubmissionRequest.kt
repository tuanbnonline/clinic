package vn.vietlife.pharmaservice.business.nationalprescription.payload.request

import com.fasterxml.jackson.databind.PropertyNamingStrategies
import com.fasterxml.jackson.databind.annotation.JsonNaming
import java.math.BigInteger

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy::class)
class NPSubmissionRequest(
    val loaiDonThuoc: LoaiDonThuoc,                 // c,h,n,y
    val maDonThuoc: String,                   // 14 ký tự unique
    val hoTenBenhNhan: String,
    val maDinhDanhYTe: String?,             // optional
    val maDinhDanhCongDan: String?,         // optional (12 số)
    val ngaySinhBenhNhan: String,            // dd/MM/yyyy
    val canNang: Double?,                      // optional
    val gioiTinh: GioiTinh,                         // 1,2,3
    val maSoTheBaoHiemYTe: String?,       // optional
    val thongTinNguoiGiamHo: String?,       // bắt buộc nếu <72 tháng
    val diaChi: String,

    val chanDoan: List<ChanDoan>,

    val luuY: String?,
    val hinhThucDieuTri: Int?,               // bắt buộc nếu loại c
    val dotDungThuoc: List<DotDungThuoc>?,    // bắt buộc nếu h,n,y

    val thongTinDonThuoc: List<Thuoc>,

    val loiDan: String?,
    val soDienThoaiNguoiKhamBenh: String?,
    val ngayTaiKham: Int?,                    // số ngày
    val ngayGioKeDon: String?,                // yyyy-MM-dd HH:mm:ss

    val signature: String?               // chữ ký số
) {
    constructor(
        prescriptionType: String, prescriptionCode: String,
        submissionRequest: INPSubmissionRequest, diagnostics: List<INPDiagnosis>, medicationPeriods: List<INPMedicationPeriod>,
        prescriptionDetails: List<INPPrescriptionDetail>
    ) : this(
        loaiDonThuoc = LoaiDonThuoc.getType(prescriptionType) ?: LoaiDonThuoc.CO_BAN,
        maDonThuoc = prescriptionCode,
        hoTenBenhNhan = submissionRequest.patientName,
        maDinhDanhYTe = submissionRequest.patientMedicalIdentificationCode,
        maDinhDanhCongDan = submissionRequest.patientCitizenIdentificationCode,
        ngaySinhBenhNhan = submissionRequest.patientBirthDate ?: "",
        canNang = submissionRequest.patientWeight,
        gioiTinh = when (submissionRequest.patientGender) {
            "Nam" -> GioiTinh.NAM
            "Nữ" -> GioiTinh.NU
            else -> GioiTinh.CHUA_CO
        },
        maSoTheBaoHiemYTe = submissionRequest.patientHealthInsuranceCode,
        thongTinNguoiGiamHo = submissionRequest.patientGuardian,
        diaChi = submissionRequest.patientAddress ?: "",
        chanDoan = diagnostics.map { ChanDoan(it) },
        luuY = submissionRequest.note,
        hinhThucDieuTri = 1,
        dotDungThuoc = medicationPeriods.map { DotDungThuoc(it) },
        thongTinDonThuoc = prescriptionDetails.map { Thuoc(it) },
        loiDan = submissionRequest.instructions,
        soDienThoaiNguoiKhamBenh = submissionRequest.patientPhoneNumber,
        ngayTaiKham = submissionRequest.followUpDays,
        ngayGioKeDon = submissionRequest.prescriptionDate,
        signature = null,
    )
}

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy::class)
data class ChanDoan(
    val maBenh: String,
    val tenBenh: String,
    val ketLuan: String
) {
    constructor(diagnostic: INPDiagnosis) : this(
        diagnostic.icdCode ?: "",
        diagnostic.icdName ?: "",
        diagnostic.conclusion ?: ""
    )
}

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy::class)
data class DotDungThuoc(
    val dot: Int,                   // đợt số
    val tuNgay: String,            // dd/MM/yyyy
    val denNgay: String,           // dd/MM/yyyy
    val soThangThuoc: Int?        // chỉ bắt buộc với y học cổ truyền
) {
    constructor(medicationPeriod: INPMedicationPeriod) : this(
        medicationPeriod.period ?: 1,
        medicationPeriod.fromDate,
        medicationPeriod.toDate,
        medicationPeriod.dosesNumber
    )
}

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy::class)
data class Thuoc(
    val maThuoc: String,
    val bietDuoc: String,
    val tenThuoc: String,
    val donViTinh: String,
    val soLuong: BigInteger,
    val cachDung: String
) {
    constructor(prescriptionDetail: INPPrescriptionDetail) : this(
        prescriptionDetail.medicineCode ?: "",
        prescriptionDetail.brandName ?: "",
        prescriptionDetail.medicineName ?: "",
        prescriptionDetail.unit ?: "",
        prescriptionDetail.quantity ?: BigInteger.ZERO,
        prescriptionDetail.usage ?: ""
    )
}

enum class LoaiDonThuoc(val type: String) {
    CO_BAN("c"),
    HUONG_THAN("h"),
    GAY_NGHIEN("n"),
    Y_HOC_CO_TRUYEN("y");

    companion object {
        fun getType(name: String) = LoaiDonThuoc.entries.find { it.name == name }
    }
}

enum class GioiTinh(val value: Int) {
    CHUA_CO(1),
    NAM(2),
    NU(3)
}