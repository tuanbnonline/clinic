package vn.vietlife.outpatientservice.business.register.entity

import jakarta.persistence.*
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity
@Table(name = "his_register_service")
class RegisterServiceEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var siteId: Long? = null,
    var regNum: String = "",
    var patientId: Long? = null,
    var registerId: Long? = null,
    var examId: Long? = null,
    var serviceDocNum: String? = null,
    var orderType: OrderType? = null,
    var serviceTypeId: Long = 0,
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
    var status: RegisterStatus? = null,
    var createAt: LocalDateTime = LocalDateTime.now(),
    var createBy: Long = 0,
    var lastUpdatedAt: LocalDateTime? = null,
    var lastUpdateBy: Long? = null,
    var isActive: Boolean = true,
    var isDeleted: Boolean = false,
) {
    //=1: là chỉ định dịch vụ theo register_id; =2: là chỉ định mua gói theo patient_id
    enum class OrderType {
        BY_REGISTER,
        BY_PATIENT
    }

    enum class RegisterStatus {
        CREATED,
        PENDING_PAYMENT,
        PENDING_EXECUTION,
        COMPLETED,
    }
}