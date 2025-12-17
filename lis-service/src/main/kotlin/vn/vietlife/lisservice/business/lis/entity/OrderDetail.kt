package vn.vietlife.lisservice.business.lis.entity

import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.SoftDeletableEntity
import java.math.BigDecimal
import java.util.*

@Entity
@Table(schema = "hms", name = "lis_order_detail")
data class OrderDetail(
    @Id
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

    val deptOrder: UUID? = null,

    val userOrder: UUID? = null,

    val areaId: UUID? = null,

    val deptService: UUID? = null,

    val userService: UUID? = null,

    val feeId: UUID? = null,

    val feeStatus: String? = null,

    val status: String? = null,
) : SoftDeletableEntity()
