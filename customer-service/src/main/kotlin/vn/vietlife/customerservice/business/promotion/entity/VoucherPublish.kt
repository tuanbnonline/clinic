package vn.vietlife.customerservice.business.promotion.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.exception.ErrorCode
import java.time.LocalDate
import java.util.*

@Entity
@Table(name = "voucher_publish")
@ErrorCode("VP")
class VoucherPublish(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var voucherId: UUID? = null,
    var version: Long? = null,
    var quantity: Long? = null,
    var docNum: String? = null,
    var issuedDate: LocalDate? = null,
    var issuedEmp: Long? = null,
) {
}