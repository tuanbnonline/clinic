package vn.vietlife.pharmaservice.business.pharma.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.PharmaTransactionLogTypeEnumType
import vn.vietlife.core.constant.pharma.PharmaTransactionLogType
import vn.vietlife.utils.exception.ErrorCode
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

@Entity
@Table(name = "pharma_transaction_log")
@ErrorCode("PTL")
class PharmaTransactionLog(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var pharmaId: Long? = null,
    var batchNumber: String? = null,
    var expireDate: LocalDateTime? = null,
    var receiptId: Long? = null,
    var receiptCode: String? = null,
    var receiptDate: LocalDate? = null,
    var pricePurchase: BigDecimal? = null,
    var priceCost: BigDecimal? = null,
    @Type(PharmaTransactionLogTypeEnumType::class)
    @Column(columnDefinition = "pharma_transaction_log_type")
    var type: PharmaTransactionLogType? = null,
    var purposeId: Long? = null,
    var stockDocumentId: Long? = null,
    var stockDocumentCode: String? = null,
    var storageId: Long? = null,
    var quantityBefore: Double? = null,
    var quantityTransaction: Double? = null,
    var quantityAfter: Double? = null,
    var note: String? = null,
) {

}