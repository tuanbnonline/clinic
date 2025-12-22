package vn.vietlife.customerservice.business.promotion.entity

import jakarta.persistence.*
import java.math.BigDecimal
import java.util.*

@Entity
@Table(schema = "hms", name = "voucher_services")
class VoucherServices(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var voucherId: UUID? = null,
    var serviceId: UUID? = null,
    var discountAmount: BigDecimal? = null,
    var discountPercent: BigDecimal? = null,
)