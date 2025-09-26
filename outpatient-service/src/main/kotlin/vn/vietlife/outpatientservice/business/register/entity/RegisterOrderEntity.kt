package vn.vietlife.outpatientservice.business.register.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.PostgreSQLEnumType
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@Entity
@Table(name = "register_order")
class RegisterOrderEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    var id: UUID? = null,
    var siteId: UUID? = null,
    var regNum: String? = null,
    var patientId: UUID? = null,
    var registerId: UUID? = null,
    var examId: UUID? = null,
    var registerOrderNumber: String? = null,
    var isOutService: Boolean? = false,
    var deptSendOut: UUID? = null,
    var userSendOut: UUID? = null,
    var serviceTypeId: UUID? = null,
    var serviceGroupId: UUID? = null,
    var deptOrder: UUID? = null,
    var deptService: UUID? = null,
    var userOrder: UUID? = null,

    var scope: String? = null,

    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "hms.register_order_status")
    @Type(RegisterOrderStatusEnumType::class)
    var status: RegisterOrderStatus? = null,

    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity() {
    enum class RegisterOrderStatus {
        CREATED,
        PENDING,
        EXECUTED,
        CANCELED
    }
}

class RegisterOrderStatusEnumType :
    PostgreSQLEnumType<RegisterOrderEntity.RegisterOrderStatus>(RegisterOrderEntity.RegisterOrderStatus::class)