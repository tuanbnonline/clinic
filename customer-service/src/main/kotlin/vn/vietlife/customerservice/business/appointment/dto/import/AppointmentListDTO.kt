package vn.vietlife.customerservice.business.appointment.dto.import

import com.alibaba.excel.annotation.ExcelProperty

data class AppointmentListDTO(
    @ExcelProperty("STT")
    var index: Int? = null,

    @ExcelProperty("Trạng thái")
    var status: String? = null,

    @ExcelProperty("Nguồn")
    var resourceName: String? = null,

    @ExcelProperty("Họ tên")
    var customerName: String? = null,

    @ExcelProperty("Ngày sinh")
    var dateOfBirth: String? = null,

    @ExcelProperty("Giới tính")
    var genderName: String? = null,

    @ExcelProperty("Số điện thoại")
    var customerPhone: String? = null,

    @ExcelProperty("Dịch vụ hẹn - BS hẹn")
    var pricePurchase: String? = null,

    @ExcelProperty("Thời gian đặt")
    var timeBooking: String? = null,

    @ExcelProperty("Thời gian hẹn")
    var timeAppointment: String? = null,

    @ExcelProperty("Thời gian xác nhận")
    var timeAccept: String? = null,

    @ExcelProperty("Ghi chú")
    var note: String? = null,

    @ExcelProperty("Nhân viên nhận lịch")
    var empReceivedName: String? = null,
) {

    fun updateTotals() {
    }
}
