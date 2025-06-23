import java.math.BigDecimal
import java.time.LocalDate

data class FeeCashOtherRequest(
    val type: String?,
    val reasonId: Long?,
    val total: BigDecimal?,
    val payerId: Long?,
    val payerName: String?,
    val employee: String?,
    val date: LocalDate?,
    val feeMethod: Long?,
    val note: String?,
) {
}