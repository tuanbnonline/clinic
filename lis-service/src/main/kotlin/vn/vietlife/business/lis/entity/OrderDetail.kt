package vn.vietlife.business.lis.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.SoftDeletableEntity
import java.math.BigDecimal
import java.util.*

@Entity
@Table(name = "lis_order_detail")
data class OrderDetail(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID? = null,

    val siteId: UUID? = null,

    val regNum: String? = null,

    val patientId: UUID? = null,

    val registerId: UUID? = null,

    val examId: UUID? = null,

    val orderId: UUID? = null,

    val serviceTypeId: UUID? = null,

    val serviceGroupId: UUID? = null,

    val serviceId: UUID? = null,

    val quantity: BigDecimal? = null,

    val deptOrder: Int? = null,

    val userOrder: Int? = null,

    val areaId: UUID? = null,

    val deptService: Long? = null,

    val userService: Long? = null,

    val feeId: UUID? = null,

    val feeStatus: String? = null,

    val status: String? = null,
) : SoftDeletableEntity()
