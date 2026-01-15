package vn.vietlife.reportservice.customerservice.speciality.dto.response

import com.alibaba.excel.annotation.ExcelIgnore
import com.alibaba.excel.annotation.ExcelProperty
import java.time.LocalDate

data class SpecialityListDTO(

    @ExcelProperty("STT")
    var index: Int? = null,

    @ExcelProperty("Exam ID")
    var examId: String? = null,

    @ExcelProperty("Ngày tạo")
    var dayCreatedAt: String? = null,

    @ExcelProperty("Tháng tạo")
    var monthCreatedAt: String? = null,

    @ExcelProperty("Năm tạo")
    var yearCreatedAt: String? = null,

    @ExcelProperty("Cơ sở")
    var siteName: String? = null,

    @ExcelProperty("Số phiếu")
    var feeNumber: String? = null,

    @ExcelProperty("Họ tên")
    var patientFullName: String? = null,

    @ExcelProperty("Ngày sinh")
    var patientDateOfBirth: LocalDate? = null,

    @ExcelProperty("Giới tính")
    var genderCategoryName: String? = null,

    @ExcelProperty("Số điện thoại")
    var patientPhoneNumber: String? = null,

    @ExcelProperty("Địa chỉ")
    var patientFullAddress: String? = null,

    @ExcelProperty("Dịch vụ")
    var serviceName: String? = null,

    @ExcelProperty("Chuyên khoa")
    var specialityServiceName: String? = null,

    @ExcelProperty("Gói dịch vụ")
    var serviceComboName: String? = null,

    @ExcelProperty("Khoa")
    var departmentName: String? = null,

    @ExcelProperty("Bác sĩ")
    var doctorEmployeeName: String? = null,

    @ExcelProperty("Điều dưỡng")
    var nurseEmployeeName: String? = null,

    @ExcelProperty("Nguồn tiếp đón")
    var resourceVisitName: String? = null,

    @ExcelProperty("Chẩn đoán")
    var definitiveDiagnosis: String? = null,

    @ExcelProperty("Nhóm ICD")
    var icdGroupName: String? = null,

    @ExcelProperty("Nano")
    var nano: String? = null,

    @ExcelProperty("Lần chăm sóc")
    var careCount: Int? = null,

    @ExcelProperty("Lần chi tiết")
    var detailCount: Int? = null,

    @ExcelProperty("Cấp độ điều dưỡng")
    var nurseLevelName: String? = null,

    @ExcelProperty("Ngày hẹn")
    var dayAppointmentDate: String? = null,

    @ExcelProperty("Tháng hẹn")
    var monthAppointmentDate: String? = null,

    @ExcelProperty("Năm hẹn")
    var yearAppointmentDate: String? = null,

    @ExcelIgnore
    var detailList: List<NursingDetailDTO> = emptyList()

)
