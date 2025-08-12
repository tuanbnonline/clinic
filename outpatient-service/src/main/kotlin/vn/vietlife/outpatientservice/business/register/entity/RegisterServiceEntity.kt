package vn.vietlife.outpatientservice.business.register.entity

import jakarta.persistence.*
import vn.vietlife.outpatientservice.business.register.constants.FeeStatus
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.audit.HasSiteIdEntity
import vn.vietlife.utils.audit.HasSiteIdEntityListener
import vn.vietlife.utils.exception.ErrorCode
import java.math.BigDecimal

@Entity
@Table(name = "his_register_service")
@ErrorCode("HRS")
@EntityListeners(value = [HasSiteIdEntityListener::class])
class RegisterServiceEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    override var siteId: Long? = null,
    var regNum: String? = null,
    var patientId: Long? = null,
    var registerId: Long? = null,
    var examId: Long? = null,
    var registerOrderNumber: String? = null,
    var registerOrderId: Long? = null,
    var orderType: OrderType? = null,
    var serviceTypeId: Long? = null,
    var serviceGroupId: Long? = null,
    var serviceId: Long? = null,
    var typePriceId: Long? = null,
    var priceId: Long? = null,
    var price: BigDecimal? = null,
    var quantity: Int? = null,
    var cost: BigDecimal? = null,
    var isPayBefore: Boolean? = null,
    var isCombo: Boolean? = null,
    var comboId: Long? = null,
    var comboPrice: BigDecimal? = null,
    var isCancel: Boolean? = null,
    var isVnIns: Boolean? = null,
    var vnInsRate: Double? = null,
    var vnInsPay: BigDecimal? = null,
    var pay: BigDecimal? = null,
    var deptOrder: Long? = null,
    var userOrder: Long? = null,
    var areaId: Long? = null,
    var deptService: Long? = null,
    var userService: Long? = null,
    var feeId: Long? = null,
    var status: RegisterServiceStatus? = null,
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
        CANCELLED
    }
}