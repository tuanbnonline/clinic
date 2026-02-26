package vn.vietlife.outpatientservice.business.import

import com.alibaba.excel.annotation.ExcelProperty
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import java.time.LocalDateTime

data class ImportTestDTO(
    @field:ExcelProperty("stt")
    @field:NotNull(message = "Số thứ tự không được để trống")
    var stt: Int? = null,
    @field:ExcelProperty("Họ và tên")
    @field:Size(min = 3, message = "Tên quá ngắn")
    @field:Size(max = 20, message = "Tên quá dài")
    var name: String? = null,
    @field:ExcelProperty("Ngày giờ")
    var date: LocalDateTime? = null,
)
