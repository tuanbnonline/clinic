package vn.vietlife.outpatientservice.business.register.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.RegisterServiceStatusEnumType
import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import vn.vietlife.outpatientservice.business.register.constants.FeeStatus
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.audit.HasSiteIdEntity
import vn.vietlife.utils.audit.HasSiteIdEntityListener
import vn.vietlife.utils.exception.ErrorCode
import java.math.BigDecimal
import java.util.*

@Entity
@Table(name = "register_service")
@ErrorCode("HRS")
@EntityListeners(value = [HasSiteIdEntityListener::class])
class RegisterServiceEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    override var siteId: UUID? = null,
    var regNum: String? = null,
    var patientId: UUID? = null,
    var registerId: UUID? = null,
    var examId: UUID? = null,
    var registerOrderNumber: String? = null,
    var registerOrderId: UUID? = null,
    var orderType: OrderType? = null,
    var serviceTypeId: UUID? = null,
    var serviceGroupId: UUID? = null,
    var serviceId: UUID? = null,
    var priceTypeId: UUID? = null,
    var priceId: UUID? = null,
    var price: BigDecimal? = null,
    var quantity: Int? = null,
    var cost: BigDecimal? = null,
    var isPayBefore: Boolean? = null,
    var isCombo: Boolean? = null,
    var comboId: UUID? = null,
    var comboPrice: BigDecimal? = null,
    var isCancel: Boolean? = null,
    var isVnIns: Boolean? = null,
    var vnInsRate: Double? = null,
    var vnInsPay: BigDecimal? = null,
    var pay: BigDecimal? = null,
    var deptOrder: UUID? = null,
    var userOrder: UUID? = null,
    var areaId: UUID? = null,
    var deptService: UUID? = null,
    var userService: UUID? = null,
    var feeId: UUID? = null,
    var status: RegisterServiceStatus? = null,
    @Type(RegisterServiceStatusEnumType::class)
    @Column(columnDefinition = "register_service_status")
    var status2: RegisterServiceStatus? = null,
    var feeStatus: FeeStatus? = FeeStatus.UNPAID,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity(), HasSiteIdEntity {
    //=1: là chỉ định dịch vụ theo register_id; =2: là chỉ định mua gói theo patient_id
    enum class OrderType {
        BY_REGISTER,
        BY_PATIENT
    }

    enum class RegisterServiceStatus {
        CREATED,
        PENDING_PAYMENT,
        PENDING_EXECUTION,
        CANCELLED,
        EXECUTED
    }
}