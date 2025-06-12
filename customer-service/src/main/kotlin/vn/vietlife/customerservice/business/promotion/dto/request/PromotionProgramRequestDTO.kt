package vn.vietlife.customerservice.business.promotion.dto.request

import jakarta.validation.constraints.NotBlank
import org.jetbrains.annotations.NotNull
import vn.vietlife.utils.validator.commons.dateTimeRange.DateFromBeforeDateToConstraint
import vn.vietlife.utils.validator.commons.dateTimeRange.IDateFromDateToConstraint
import java.math.BigDecimal
import java.time.LocalDateTime

@DateFromBeforeDateToConstraint
data class PromotionProgramRequestDTO(
    //Để kiểm tra xem đây là tạo mới hay chỉnh sửa để validate ngày cho đúng
    var id: Long? = null,
    var typeId: Long? = null,
    @field:NotBlank
    var code: String,
    var name: String? = null,
    @field:NotNull
    var siteId: Long? = null,
    var effectiveDate: LocalDateTime? = null,
    var expireDate: LocalDateTime? = null,
    var maxUsage: Long? = null,
    var onlyVoucher: Boolean? = null,
    var onlyMembershipcard: Boolean? = null,
    var employeeId: Long? = null,
    var budget: BigDecimal? = null,
    var description: String? = null,
    @field:NotNull
    var isActive: Boolean? = null,
) : IDateFromDateToConstraint {
    override val isCreate: Boolean
        get() = id == null
    override val dateFrom: LocalDateTime?
        get() = effectiveDate
    override val dateTo: LocalDateTime?
        get() = expireDate
}
