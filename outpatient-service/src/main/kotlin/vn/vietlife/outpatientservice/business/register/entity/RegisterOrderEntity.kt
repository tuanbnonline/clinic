package vn.vietlife.outpatientservice.business.register.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.PostgreSQLEnumType
import vn.vietlife.utils.audit.BaseEntity

@Entity
@Table(name = "hms_register_order")
class RegisterOrderEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    var id: Long? = null,
    var siteId: Long? = null,
    var regNum: String? = null,
    var patientId: Long? = null,
    var registerId: Long? = null,
    var examId: Long? = null,
    var registerOrderNumber: String? = null,
    var isOutService: Boolean? = false,
    var deptSendOut: Long? = null,
    var userSendOut: Long? = null,
    var serviceTypeId: Long? = null,
    var serviceGroupId: Long? = null,
    var deptOrder: Long? = null,
    var userOrder: Long? = null,

    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "register_order_status")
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