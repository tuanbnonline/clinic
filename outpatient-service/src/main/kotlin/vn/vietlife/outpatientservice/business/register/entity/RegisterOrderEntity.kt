package vn.vietlife.outpatientservice.business.register.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.RegisterOrderPaymentStatusEnumType
import vn.vietlife.core.config.enum.RegisterOrderStatusEnumType
import vn.vietlife.core.constant.outpatient.RegisterOrderPaymentStatus
import vn.vietlife.core.constant.outpatient.RegisterOrderStatus
import vn.vietlife.sercurity.resource.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.audit.HasSiteIdEntity
import vn.vietlife.utils.audit.HasSiteIdEntityListener
import java.util.*

@ResourceDef(code = "REGISTER_ORDER", name = "Phiếu chỉ định cận lâm sàng")
@Entity
@Table(schema = "hms", name = "register_order")
@EntityListeners(HasSiteIdEntityListener::class)
class RegisterOrderEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    var id: UUID? = null,
    override var siteId: UUID? = null,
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

    @Column(columnDefinition = "hms.register_order_status")
    @Type(RegisterOrderStatusEnumType::class)
    var status: RegisterOrderStatus? = null,

    @Column(columnDefinition = "hms.register_order_payment_status")
    @Type(RegisterOrderPaymentStatusEnumType::class)
    var paymentStatus: RegisterOrderPaymentStatus? = null,

    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
    var userAdditional: UUID? = null, // sys_employee_specialty -> employeeId, sys_employee.id
    var specialityAdditional: UUID? = null, //sys_employee_specialty -> specialty_id, sys_category.id, group_code = SPECIALITY
) : BaseEntity(), HasSiteIdEntity {

}
