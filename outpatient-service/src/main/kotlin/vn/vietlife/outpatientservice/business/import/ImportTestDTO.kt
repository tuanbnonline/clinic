package vn.vietlife.outpatientservice.business.import

import com.alibaba.excel.annotation.ExcelProperty
import jakarta.validation.constraints.NotNull
import java.time.LocalDateTime

data class ImportTestDTO(
    @field:ExcelProperty("stt")
    @field:NotNull
    var stt: Int? = null,
    @field:ExcelProperty("Họ và tên")
    var name: String? = null,
    @field:ExcelProperty("Ngày giờ")
    var date: LocalDateTime? = null,
)
