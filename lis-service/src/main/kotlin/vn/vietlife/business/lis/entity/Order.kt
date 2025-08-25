package vn.vietlife.business.lis.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.SoftDeletableEntity
import java.util.*

@Entity
@Table(name = "lis_order")
data class Order(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,

    var siteId: UUID? = null,

    var regNum: String? = null,

    var patientId: UUID? = null,

    var registerId: UUID? = null,

    var examId: UUID? = null,

    var registerOrderNumber: String? = null,

    var serviceTypeId: UUID? = null,

    var serviceGroupId: UUID? = null,

    var deptOrder: Long? = null,

    var userOrder: Long? = null,

    var statusPayment: Int? = null,

    var status: String? = null,
) : SoftDeletableEntity()