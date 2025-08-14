package vn.vietlife.pharmaservice.business.pharma.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.PharmaTransactionLogTypeEnumType
import vn.vietlife.core.constant.pharma.PharmaTransactionLogType
import vn.vietlife.utils.exception.ErrorCode
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

@Entity
@Table(name = "pharma_transaction_log")
@ErrorCode("PTL")
class PharmaTransactionLog(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var pharmaId: UUID? = null,
    var batchNumber: String? = null,
    var expireDate: LocalDate? = null,
    var receiptId: UUID? = null,
    var receiptCode: String? = null,
    var receiptDate: LocalDate? = null,
    var pricePurchase: BigDecimal? = null,
    var priceCost: BigDecimal? = null,
    @Type(PharmaTransactionLogTypeEnumType::class)
    @Column(columnDefinition = "hms.pharma_transaction_log_type")
    var type: PharmaTransactionLogType? = null,
    var purposeId: UUID? = null,
    var stockDocumentId: UUID? = null,
    var stockDocumentCode: String? = null,
    var storageId: UUID? = null,
    var quantityBefore: Double? = null,
    var quantityTransaction: Double? = null,
    var quantityAfter: Double? = null,
    var note: String? = null,
) {

}