package vn.vietlife.lisservice.business.lis.entity

import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.SoftDeletableEntity
import java.util.*

@Entity
@Table(schema = "hms", name = "lis_order")
data class Order(
    @Id
    var id: UUID? = null,

    var siteId: UUID? = null,

    var regNum: String? = null,

    var patientId: UUID? = null,

    var registerId: UUID? = null,

    var examId: UUID? = null,

    var registerOrderNumber: String? = null,

    var serviceTypeId: UUID? = null,

    var serviceGroupId: UUID? = null,

    var deptOrder: UUID? = null,

    var userOrder: UUID? = null,

    var statusPayment: Int? = null,

    var status: String? = null,
) : SoftDeletableEntity()