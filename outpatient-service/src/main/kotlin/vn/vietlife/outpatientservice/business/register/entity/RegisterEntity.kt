package vn.vietlife.outpatientservice.business.register.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.RegisterStatusEnumType
import vn.vietlife.core.constant.outpatient.RegisterStatus
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterRequest
import vn.vietlife.outpatientservice.business.register.dto.response.projection.RegisterEntityProjection
import vn.vietlife.utils.abac.AbacAttribute
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.audit.HasSiteIdEntity
import vn.vietlife.utils.audit.HasSiteIdEntityListener
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

@ResourceDef(code = "REGISTER", name = "Hồ sơ tiếp nhận")
@Entity
@Table(schema = "hms", name = "register")
@EntityListeners(HasSiteIdEntityListener::class)
class RegisterEntity(

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    var id: UUID? = null,
    @AbacAttribute(name = "siteId", description = "Cơ sở")
    override var siteId: UUID? = null,
    var index: Long? = null,
    @AbacAttribute("Mã hồ sơ")
    var code: String? = null,
    @AbacAttribute(description = "Bệnh nhân")
    var patientId: UUID? = null,
    var age: Long? = null,
    var monthOld: Long? = null,
    var addressId: UUID? = null,
    var addressDetail: String? = null,
    var fullAddress: String? = null,
    var registerType: UUID? = null,
    var customerType: UUID? = null,
    var groupPatient: UUID? = null,
    var registerDate: LocalDateTime? = null,
    var requestType: UUID? = null,
    var resourceVisit: UUID? = null,
    var resourceUser: UUID? = null,
    var resourceSocialNetwork: UUID? = null,
    var isInsurance: Boolean? = null,
    var insId: UUID? = null,
    var insNum: String? = null,
    var insGuarantee: Boolean? = null,
    var insNote: String? = null,
    var vnInsNum: String? = null,
    var vnInsReg: String? = null,
    var vnInsCode: String? = null,
    var vnInsFrom: LocalDate? = null,
    var vnInsTo: LocalDate? = null,
    var vnInsYear5: LocalDate? = null,
    var vnInsAddress: String? = null,
    var reason: UUID? = null,
    var noFees: Boolean? = null,
    var isExam: Boolean? = null,
    var prioritize: Boolean? = null,
    var registerNote: String? = null,
    var priorityType: UUID? = null,
    var isAppointment: Boolean? = null,
    var appointmentId: UUID? = null,
    @Type(RegisterStatusEnumType::class)
    @Column(columnDefinition = "hms.register_status")
    var status: RegisterStatus? = RegisterStatus.NEW,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
    var registerEmpId: UUID? = null,
//    var statusId: UUID? = null,
    var personalDocType: UUID? = null,
    var personalDocNumber: String? = null,
    var personalDocDateStart: LocalDate? = null,
    var personalDocDateEnd: LocalDate? = null,
    var personalDocIssuedBy: String? = null,
    var relativeId: UUID? = null,

    var diagnosis: String? = null,
    var resourceCooperate: UUID? = null,
    var visitType: UUID? = null,
    //Chỉ định nội bộ
    var internalSiteId: UUID? = null,
    var internalDoctorId: UUID? = null,

    //Cấp cứu
    var emergency: Boolean? = false

) : BaseEntity(), HasSiteIdEntity {


    constructor(request: RegisterRequest) : this(

        registerType = request.registerInfo?.registerType,
        customerType = request.registerInfo?.customerType,
        groupPatient = request.registerInfo?.groupPatient,
        registerDate = request.registerInfo?.registerDate,
        requestType = request.registerInfo?.requestType,
        resourceVisit = request.registerInfo?.resourceVisit,
        resourceUser = request.registerInfo?.resourceUser,
        isInsurance = request.registerInfo?.isInsurance,
        insId = request.registerInfo?.insId,
        reason = request.registerInfo?.reason,
        noFees = request.registerInfo?.noFees ?: false,

        prioritize = request.registerInfo?.prioritize,
        registerNote = request.registerInfo?.registerNote,
        priorityType = request.registerInfo?.priorityType,

        isExam = request.registerInfo?.isExam,
        diagnosis = request.registerInfo?.diagnosis,
        resourceCooperate = request.registerInfo?.resourceCooperate,
        visitType = request.registerInfo?.visitType,
    )

    constructor(projection: RegisterEntityProjection) : this(
        id = projection.getId(),
        siteId = projection.getSiteId(),
        index = projection.getIndex(),
        code = projection.getCode(),
        patientId = projection.getPatientId(),
        age = projection.getAge(),
        monthOld = projection.getMonthOld(),
        addressId = projection.getAddressId(),
        addressDetail = projection.getAddressDetail(),
        fullAddress = projection.getFullAddress(),
        registerType = projection.getRegisterType(),
        customerType = projection.getCustomerType(),
        groupPatient = projection.getGroupPatient(),
        registerDate = projection.getRegisterDate(),
        requestType = projection.getRequestType(),
        resourceVisit = projection.getResourceVisit(),
        resourceUser = projection.getResourceUser(),
        isInsurance = projection.getIsInsurance(),
        insId = projection.getInsId(),
        insNum = projection.getInsNum(),
        insGuarantee = projection.getInsGuarantee(),
        insNote = projection.getInsNote(),
        vnInsNum = projection.getVnInsNum(),
        vnInsReg = projection.getVnInsReg(),
        vnInsCode = projection.getVnInsCode(),
        vnInsFrom = projection.getVnInsFrom(),
        vnInsTo = projection.getVnInsTo(),
        vnInsYear5 = projection.getVnInsYear5(),
        vnInsAddress = projection.getVnInsAddress(),
        reason = projection.getReason(),
        noFees = projection.getNoFees(),
        isExam = projection.getIsExam(),
        prioritize = projection.getPrioritize(),
        registerNote = projection.getRegisterNote(),
        priorityType = projection.getPriorityType(),
        isAppointment = projection.getIsAppointment(),
        appointmentId = projection.getAppointmentId(),
        status = projection.getStatus(),
        isActive = projection.getIsActive(),
        isDeleted = projection.getIsDeleted(),
        registerEmpId = projection.getRegisterEmpId(),
        personalDocType = projection.getPersonalDocType(),
        personalDocNumber = projection.getPersonalDocNumber(),
        personalDocDateStart = projection.getPersonalDocDateStart(),
        personalDocDateEnd = projection.getPersonalDocDateEnd(),
        personalDocIssuedBy = projection.getPersonalDocIssuedBy(),
        relativeId = projection.getRelativeId(),
        diagnosis = projection.getDiagnosis()
    )

}
