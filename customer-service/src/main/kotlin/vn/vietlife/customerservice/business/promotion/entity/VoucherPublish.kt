package vn.vietlife.customerservice.business.promotion.entity

import jakarta.persistence.*
import vn.vietlife.utils.exception.ErrorCode
import java.time.LocalDate

@Entity
@Table(name = "voucher_publish")
@ErrorCode("VP")
class VoucherPublish(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var voucherId: Long? = null,
    var version: Long? = null,
    var quantity: Long? = null,
    var docNum: String? = null,
    var issuedDate: LocalDate? = null,
    var issuedEmp: Long? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) {
}