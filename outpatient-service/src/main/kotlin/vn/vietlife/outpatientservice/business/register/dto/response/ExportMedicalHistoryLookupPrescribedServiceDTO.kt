package vn.vietlife.outpatientservice.business.register.dto.response

import vn.vietlife.core.constant.outpatient.RegisterOrderType
import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import vn.vietlife.core.constant.paraclinical.ClsServiceResultHeaderStatus
import vn.vietlife.core.constant.payment.FeeStatus
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

data class ExportMedicalHistoryLookupPrescribedServiceDTO(

    var index: Int? = 0,
    var id: UUID? = null,
    var siteId: UUID? = null,
    var regNum: String? = null,
    var registerCode: String? = null,
    var registerDate: LocalDate? = null,

    var patientId: UUID? = null,
    var patientCode: String? = null,
    var patientName: String? = null,
    var patientAddressId: UUID? = null,
    var patientAddressName: String? = null,
    var registerId: UUID? = null,
    var examId: UUID? = null,
    var registerOrderNumber: String? = null,
    var registerOrderId: UUID? = null,
    var orderType: RegisterOrderType? = null,
    var serviceTypeId: UUID? = null,
    var serviceTypeCode: String? = null,
    var serviceTypeName: String? = null,
    var serviceGroupId: UUID? = null,
    var serviceGroupCode: String? = null,
    var serviceGroupName: String? = null,
    var serviceId: UUID? = null,
    var typePriceId: UUID? = null,
    var priceTypeName: String? = null,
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
    var deptType: UUID? = null,
    var deptTypeName: String? = null,
    var userService: UUID? = null,
    var userServiceName: String? = null,
    var additionalFee: BigDecimal? = null,
    var feeId: UUID? = null,

    var status: RegisterServiceStatus? = null,
    var feeStatus: FeeStatus? = null,
    var feeStatusString: String? = null,
    var isActive: Boolean? = null,
    var isDeleted: Boolean? = null,

    var genderName: String? = null,
    var dateOfBirth: LocalDate? = null,
    var serviceName: String? = null,
    var deptName: String? = null,
    var deptServiceName: String? = null,
    var createdAt: LocalDateTime? = null,
    var createdAtString: String? = null,
    var typeProcedureSurgeryName: String? = null,
    var unitName: String? = null,
    var isPrimaryExamination: Boolean? = null,
    var isFilm: Boolean? = null,

    var primaryDoctorName: String? = null,
    var primaryNurseName: String? = null,
    var userOrderName: String? = null,
    var unregisteredConsumable: Boolean? = null,

    var serviceResultId: UUID? = null,
    var serviceResultStatus: ClsServiceResultHeaderStatus? = null,
    var serviceResultStatusString: String? = null,
    var serviceResultSignedAt: LocalDateTime? = null,
    var serviceResultSignedAtString: String? = null,
    var serviceResultSignedByName: String? = null,
    var examNumber: String? = null,

    var allowCancel: Boolean? = null,
    var requestCancel: Boolean? = null
)
