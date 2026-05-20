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
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.audit.HasSiteIdEntity
import vn.vietlife.utils.audit.HasSiteIdEntityListener
import vn.vietlife.utils.exception.ErrorCode
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

@ResourceDef(code = "REGISTER_SERVICE", name = "Dịch vụ chỉ định")
@Entity
@Table(schema = "hms", name = "register_service")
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
    var extraRegisterOrderId: UUID? = null,//Tach phieu gui ngoai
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
    var isCancel: Boolean? = false,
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
    var deptType: UUID? = null,
    var pacsCode: String? = null,
    var requestCancel: Boolean? = false,
    var isContract: Boolean? = false,
    var cancelReasonId: UUID? = null,
    var cancelDescription: String? = null,
    var cancelAttachmentId: UUID? = null,
    var cancelUserId: UUID? = null,
    var cancelAt: LocalDateTime? = null,
) : BaseEntity(), HasSiteIdEntity {
    constructor(
        register: RegisterEntity,
        prescribedService: PrescribedService,
        examId: UUID?,
        siteId: UUID?,
        serviceTypeId: UUID?,
        pacsCode: String? = null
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
        isPayBefore = register.noFees != true,
        isCombo = prescribedService.isCombo,
        comboId = prescribedService.comboId,
        comboPrice = prescribedService.price,
        isCancel = false,
        deptOrder = prescribedService.deptOrder,
        userOrder = prescribedService.userOrder,
        areaId = prescribedService.areaId,
        deptService = prescribedService.deptService,
        userService = prescribedService.userService,
        status = if (register.isInsurance == true || register.noFees == true) RegisterServiceStatus.PENDING_EXECUTION else RegisterServiceStatus
            .CREATED,
        source = prescribedService.source,
        isActive = true,
        isDeleted = false,
        pacsCode = pacsCode,
        requestCancel = false,
        isContract = false,
    )

    fun patchValue(value: Map<String, Any?>) {
        value.forEach { (key, value) ->
            val v = convert(key, value)

            when (key) {
                "siteId" -> this.siteId = v as UUID?
                "regNum" -> this.regNum = v as String?
                "patientId" -> this.patientId = v as UUID?
                "registerId" -> this.registerId = v as UUID?
                "examId" -> this.examId = v as UUID?
                "registerOrderNumber" -> this.registerOrderNumber = v as String?
                "registerOrderId" -> this.registerOrderId = v as UUID?
                "orderType" -> this.orderType = v as? RegisterOrderType
                "serviceTypeId" -> this.serviceTypeId = v as UUID?
                "serviceGroupId" -> this.serviceGroupId = v as UUID?
                "serviceId" -> this.serviceId = v as UUID?
                "typePriceId" -> this.typePriceId = v as UUID?
                "priceId" -> this.priceId = v as UUID?
                "price" -> this.price = v as? BigDecimal
                "quantity" -> this.quantity = v as? Int
                "additionalFee" -> this.additionalFee = v as? BigDecimal
                "cost" -> this.cost = v as? BigDecimal
                "isPayBefore" -> this.isPayBefore = v as? Boolean
                "isCombo" -> this.isCombo = v as? Boolean
                "comboId" -> this.comboId = v as UUID?
                "comboPrice" -> this.comboPrice = v as? BigDecimal
                "isCancel" -> this.isCancel = v as? Boolean
                "isVnIns" -> this.isVnIns = v as? Boolean
                "vnInsRate" -> this.vnInsRate = v as? Double
                "vnInsPay" -> this.vnInsPay = v as? BigDecimal
                "pay" -> this.pay = v as? BigDecimal
                "deptOrder" -> this.deptOrder = v as UUID?
                "userOrder" -> this.userOrder = v as UUID?
                "areaId" -> this.areaId = v as UUID?
                "deptService" -> this.deptService = v as UUID?
                "userService" -> this.userService = v as UUID?
                "feeId" -> this.feeId = v as UUID?
                "status" -> this.status = v as? RegisterServiceStatus
                "feeStatus" -> this.feeStatus = v as? FeeStatus
                "isActive" -> this.isActive = v as? Boolean
                "isDeleted" -> this.isDeleted = v as? Boolean
                "isFilm" -> this.isFilm = v as? Boolean
                "startTime" -> this.startTime = v as? LocalDateTime
                "confirmAt" -> this.confirmAt = v as? LocalDateTime
                "userConfirm" -> this.userConfirm = v as UUID?
                "source" -> this.source = v as? RegisterServiceSource
                "pacsCode" -> this.pacsCode = v as? String
                "requestCancel" -> this.requestCancel = v as? Boolean
                "isContract" -> this.isContract = v as? Boolean
            }
        }
    }

    private fun convert(key: String, value: Any?): Any? {
        if (value == null) return null

        return when (key) {
            "siteId",
            "patientId",
            "registerId",
            "examId",
            "registerOrderId",
            "serviceTypeId",
            "serviceGroupId",
            "serviceId",
            "typePriceId",
            "priceId",
            "comboId",
            "deptOrder",
            "userOrder",
            "areaId",
            "deptService",
            "userService",
            "feeId",
            "userConfirm",
                -> UUID.fromString(value.toString())

            "price", "comboPrice", "additionalFee", "cost", "vnInsPay", "pay" ->
                BigDecimal(value.toString())

            "vnInsRate" -> value.toString().toDouble()

            "quantity" -> value.toString().toInt()

            "status" -> RegisterServiceStatus.valueOf(value.toString())
            "feeStatus" -> FeeStatus.valueOf(value.toString())
            "orderType" -> RegisterOrderType.valueOf(value.toString())
            "source" -> RegisterServiceSource.valueOf(value.toString())

            "startTime", "confirmAt" ->
                LocalDateTime.parse(value.toString())

            // String, Boolean giữ nguyên
            else -> value
        }
    }
}