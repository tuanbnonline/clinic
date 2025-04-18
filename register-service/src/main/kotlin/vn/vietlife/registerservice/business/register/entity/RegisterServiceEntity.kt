package vn.vietlife.registerservice.business.register.entity

import jakarta.persistence.*
import lombok.Builder
import java.time.LocalDateTime

@Entity
@Table(name = "his_register_service")
class RegisterServiceEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var regNum: String = "",
    var patientId: Long = 0,
    var registerId: Long = 0,
    var servicesTypeId: Long = 0,
    var servicesId: Long = 0,
    var typePriceId: Long = 0,
    var price: Double? = null,
    var quantity: Int? = null,
    var cost: Double? = null,
    var isPayBefore: Boolean? = null,
    var isCombo: Boolean? = null,
    var comboId: Long? = null,
    var comboPrice: Double? = null,
    var isCancel: Boolean? = null,
    var isVnIns: Boolean? = null,
    var vnInsRate: Float? = null,
    var vnInsPay: Double? = null,
    var pay: Double? = null,
    var deptOrder: Long? = null,
    var userOrder: Long? = null,
    var areaId: Long? = null,
    var deptService: Long? = null,
    var userService: Long? = null,
    var feeId: Long? = null,
    var createAt: LocalDateTime = LocalDateTime.now(),
    var createBy: Long = 0,
    var lastUpdateAt: LocalDateTime? = null,
    var lastUpdateBy: Long? = null,
    var isActive: Boolean = true,
    var isDeleted: Boolean = false,
) {
}