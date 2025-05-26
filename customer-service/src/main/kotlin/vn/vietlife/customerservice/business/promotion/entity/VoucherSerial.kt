package vn.vietlife.customerservice.business.promotion.entity

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "voucher_serial")
class VoucherSerial(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var voucherId: Long? = null,
    var serial: String? = null,
    var used: Boolean? = false,
    var customerId: Long? = null,
    var refDoc: Long? = null,
    var date: LocalDateTime? = null,
    var docNum: String? = null,
    var issuedDate: LocalDateTime? = null,
)