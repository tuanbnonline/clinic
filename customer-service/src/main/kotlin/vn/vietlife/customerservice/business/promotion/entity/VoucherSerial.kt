package vn.vietlife.customerservice.business.promotion.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

@Entity
@Table(name = "voucher_serial")
class VoucherSerial(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var voucherId: UUID? = null,
    var voucherPublishId: UUID? = null,
    var serial: String? = null,
    var used: Boolean? = false,
    var validFrom: LocalDate? = null,
    var validTo: LocalDate? = null,
    var customerId: UUID? = null,
    var refDoc: UUID? = null,
    var date: LocalDateTime? = null,
    var status: VoucherSerialStatus? = null,
)

enum class VoucherSerialStatus {
    NEW,
    CANCELED
}