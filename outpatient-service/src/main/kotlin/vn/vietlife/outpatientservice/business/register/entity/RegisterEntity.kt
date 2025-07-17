package vn.vietlife.outpatientservice.business.register.entity

import jakarta.persistence.*
import vn.vietlife.outpatientservice.business.register.constants.ExaminationStatus
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterRequest
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDateTime

@Entity
@Table(name = "his_register")
class RegisterEntity(

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    var id: Long? = null,
    var siteId: Long? = null,
    var index: Long? = null,
    var code: String? = null,
    var patientId: Long? = null,
    var age: Long? = null,
    var monthOld: Long? = null,
    var addressId: Long? = null,
    var addressDetail: String? = null,
    var fullAddress: String? = null,
    var registerType: Long? = null,
    var customerType: Long? = null,
    var groupPatient: Long? = null,
    var registerDate: LocalDateTime? = null,
    var requestType: Long? = null,
    var resourceVisit: Long? = null,
    var resourceUser: Long? = null,
    var isInsurance: Boolean? = null,
    var insId: Long? = null,
    var insNum: String? = null,
    var insGuarantee: Boolean? = null,
    var insNote: String? = null,
    var vnInsNum: String? = null,
    var vnInsReg: String? = null,
    var vnInsCode: String? = null,
    var vnInsFrom: Long? = null,
    var vnInsTo: Long? = null,
    var vnInsYear5: Long? = null,
    var vnInsAddress: Long? = null,
    var reason: String? = null,
    var noFees: Boolean? = null,
    var isExam: Boolean? = null,
    var prioritize: Boolean? = null,
    var registerNote: String? = null,
    var priorityType: Long? = null,
    var isAppointment: Boolean? = null,
    var appointmentId: Long? = null,
    var status: ExaminationStatus = ExaminationStatus.NEW,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
//    var statusId: Long? = null,
) : BaseEntity() {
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
        noFees = request.registerInfo?.noFees,

        prioritize = request.registerInfo?.prioritize,
        registerNote = request.registerInfo?.registerNote,
        priorityType = request.registerInfo?.priorityType,

        isExam = request.registerInfo?.isExam


    )
}
