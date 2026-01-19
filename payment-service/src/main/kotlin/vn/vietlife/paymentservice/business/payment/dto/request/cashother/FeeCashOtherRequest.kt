import jakarta.validation.constraints.DecimalMin
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

data class FeeCashOtherRequest(
    val type: String?,
    val reasonId: UUID?,
    @field:DecimalMin("0", message = "Tổng tiền không được âm")
    val total: BigDecimal?,
    val payerId: UUID?,
    val payerName: String?,
    val employee: String?,
    val date: LocalDate?,
    val feeMethod: UUID?,
    val note: String?,
)