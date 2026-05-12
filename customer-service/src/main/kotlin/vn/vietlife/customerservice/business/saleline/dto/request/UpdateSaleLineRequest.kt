package vn.vietlife.customerservice.business.saleline.dto.request

import jakarta.validation.constraints.NotNull
import java.util.UUID

data class UpdateSaleLineRequest(

    @field:NotNull(message = "Cấp tuyến bắt buộc")
    val level: UUID?,

    @field:NotNull(message = "Họ tên nhân viên bắt buộc")
    val employeeId: UUID?,

    @field:NotNull(message = "Trạng thái bắt buộc")
    val isActive: Boolean?
)