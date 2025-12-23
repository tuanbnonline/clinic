package vn.vietlife.customerservice.business.promotion.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.VoucherSerialStatusEnumType
import vn.vietlife.core.constant.customer.VoucherSerialStatus
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

@Entity
@Table(schema = "hms", name = "voucher_serial")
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
    @Type(VoucherSerialStatusEnumType::class)
    @Column(columnDefinition = "hms.voucher_serial_status")
    var status: VoucherSerialStatus? = null,
)

