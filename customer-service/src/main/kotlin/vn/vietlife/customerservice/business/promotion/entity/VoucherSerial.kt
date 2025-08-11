package vn.vietlife.customerservice.business.promotion.entity

import jakarta.persistence.*
import java.time.LocalDate
import java.time.LocalDateTime

@Entity
@Table(name = "voucher_serial")
class VoucherSerial(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var voucherId: Long? = null,
    var voucherPublishId: Long? = null,
    var serial: String? = null,
    var used: Boolean? = false,
    var validFrom: LocalDate? = null,
    var validTo: LocalDate? = null,
    var customerId: Long? = null,
    var refDoc: Long? = null,
    var date: LocalDateTime? = null,
    var status: VoucherSerialStatus? = null,
)

enum class VoucherSerialStatus {
    NEW,
    CANCELED
}