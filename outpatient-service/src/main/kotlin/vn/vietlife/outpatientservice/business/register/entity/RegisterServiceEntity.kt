package vn.vietlife.outpatientservice.business.register.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.FeeStatusEnumType
import vn.vietlife.core.config.enum.RegisterOrderTypeEnumType
import vn.vietlife.core.config.enum.RegisterServiceSourceEnumType
import vn.vietlife.core.config.enum.RegisterServiceStatusEnumType
import vn.vietlife.core.constant.outpatient.RegisterOrderType
import vn.vietlife.core.constant.outpatient.RegisterServiceSource
import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import vn.vietlife.core.constant.payment.FeeStatus
import vn.vietlife.outpatientservice.business.register.dto.request.PrescribedService
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.audit.HasSiteIdEntity
import vn.vietlife.utils.audit.HasSiteIdEntityListener
import vn.vietlife.utils.exception.ErrorCode
import java.math.BigDecimal
import java.time.LocalDateTime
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
    @Type(RegisterOrderTypeEnumType::class)
    @Column(columnDefinition = "hms.register_order_type")
    var orderType: RegisterOrderType? = null,
    var serviceTypeId: UUID? = null,
    var serviceGroupId: UUID? = null,
    var serviceId: UUID? = null,
    var typePriceId: UUID? = null,
    var priceId: UUID? = null,
    var price: BigDecimal? = null,
    var quantity: Int? = null,
    var additionalFee: BigDecimal? = null,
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
    @Type(RegisterServiceStatusEnumType::class)
    @Column(columnDefinition = "hms.register_service_status")
    var status: RegisterServiceStatus? = null,

    @Type(FeeStatusEnumType::class)
    @Column(columnDefinition = "hms.fee_status")
    var feeStatus: FeeStatus? = FeeStatus.UNPAID,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
    var isFilm: Boolean? = false,
    var startTime: LocalDateTime? = null,
    var confirmAt: LocalDateTime? = null,
    var userConfirm: UUID? = null,
    @Type(RegisterServiceSourceEnumType::class)
    @Column(columnDefinition = "hms.register_service_source")
    var source: RegisterServiceSource? = null,
) : BaseEntity(), HasSiteIdEntity {
    constructor(
        register: RegisterEntity,
        prescribedService: PrescribedService,
        examId: UUID?,
        siteId: UUID?,
        serviceTypeId: UUID?,
    ) : this(
        id = prescribedService.registerServiceId,
        siteId = siteId,
        regNum = register.code,
        patientId = register.patientId,
        registerId = register.id,
        examId = examId,
        registerOrderNumber = prescribedService.registerOrderNumber,
        registerOrderId = prescribedService.registerOrderId,
        orderType = RegisterOrderType.BY_REGISTER,
        serviceTypeId = serviceTypeId,
        serviceGroupId = prescribedService.serviceGroupId,
        serviceId = prescribedService.serviceId,
        typePriceId = prescribedService.typePriceId,
        priceId = prescribedService.priceId,
        price = prescribedService.price,
        quantity = prescribedService.quantity,
        additionalFee = prescribedService.additionalFee,
        cost = ((prescribedService.price ?: BigDecimal.ZERO).plus(
            prescribedService.additionalFee ?: BigDecimal.ZERO
        )).multiply(BigDecimal(prescribedService.quantity ?: 0)),
        isPayBefore = true,
        isCombo = prescribedService.isCombo,
        comboId = prescribedService.comboId,
        comboPrice = prescribedService.price,
        isCancel = false,
        deptOrder = prescribedService.deptOrder,
        userOrder = prescribedService.userOrder,
        areaId = prescribedService.areaId,
        deptService = prescribedService.deptService,
        userService = prescribedService.userService,
        status = RegisterServiceStatus.CREATED,
        isActive = true,
        isDeleted = false,
    )
}