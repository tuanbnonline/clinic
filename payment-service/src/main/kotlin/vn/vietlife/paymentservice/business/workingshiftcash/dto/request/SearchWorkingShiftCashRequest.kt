package vn.vietlife.paymentservice.business.workingshiftcash.dto.request

import java.time.LocalDate

data class SearchWorkingShiftCashRequest(
    var shiftCode: String? = null, //Nhập số chứng từ để tìm kiếm phiếu thu fee_cashother.code
    var staffOpenShift: String? = null, //Tên nhân viên thực hiện thu khác fee_cashother.employee → join sys_employee.fullname
    var staffCloseShiftFrom: LocalDate? = null, //Chọn ngày bắt đầu để lọc phiếu thu theo khoảng thời gian fee_cashother.date
    var staffCloseShiftTo: LocalDate? = null, //Chọn ngày kết thúc để lọc phiếu thu theo khoảng thời gian fee_cashother.date
) {
    fun normalize(): SearchWorkingShiftCashRequest = apply {
        if (shiftCode?.isBlank() == true) shiftCode = null
        if (staffOpenShift?.isBlank() == true) staffOpenShift = null
    }
}