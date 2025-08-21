package vn.vietlife.outpatientservice.business.register.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.outpatientservice.business.register.constants.ExaminationStatus
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterRequest
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

@Entity
@Table(name = "register")
class RegisterEntity(

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    var id: UUID? = null,
    var siteId: UUID? = null,
    var index: Long? = null,
    var code: String? = null,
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
    var reason: String? = null,
    var noFees: Boolean? = null,
    var isExam: Boolean? = null,
    var prioritize: Boolean? = null,
    var registerNote: String? = null,
    var priorityType: UUID? = null,
    var isAppointment: Boolean? = null,
    var appointmentId: UUID? = null,
    var status: ExaminationStatus = ExaminationStatus.NEW,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
//    var statusId: UUID? = null,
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
