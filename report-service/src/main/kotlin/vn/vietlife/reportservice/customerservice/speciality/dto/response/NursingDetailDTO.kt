package vn.vietlife.reportservice.customerservice.speciality.dto.response

import com.alibaba.excel.annotation.ExcelProperty

data class NursingDetailDTO(

    @ExcelProperty("Ngày thực hiện")
    var dayExamNursingDetailDate: String? = null,

    @ExcelProperty("Tháng thực hiện")
    var monthExamNursingDetailDate: String? = null,

    @ExcelProperty("Năm thực hiện")
    var yearExamNursingDetailDate: String? = null,

    @ExcelProperty("Nhân viên ghi nhận")
    var examNursingDetailEmployeeName: String? = null,

    @ExcelProperty("Ghi chú lần chăm sóc")
    var careCountNote: String? = null,

    @ExcelProperty("Kết quả")
    var careCountResult: String? = null,

    @ExcelProperty("Ghi chú chi tiết")
    var careCountDetailNote: String? = null
)
