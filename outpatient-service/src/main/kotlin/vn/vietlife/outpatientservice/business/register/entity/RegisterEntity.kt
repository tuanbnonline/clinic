package vn.vietlife.outpatientservice.business.register.entity

import jakarta.persistence.*
import vn.vietlife.outpatientservice.business.register.constants.ExaminationStatus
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
    var insNum: Long? = null,
    var insGuarantee: Long? = null,
    var insNote: Long? = null,
    var vnInsNum: Long? = null,
    var vnInsReg: Long? = null,
    var vnInsCode: Long? = null,
    var vnInsFrom: Long? = null,
    var vnInsTo: Long? = null,
    var vnInsYear5: Long? = null,
    var vnInsAddress: Long? = null,
    var reason: String? = null,
    var noFees: Long? = null,
    var isExam: Long? = null,
    var prioritize: Boolean? = null,
    var registerNote: String? = null,
    var priorityType: Long? = null,
    var isAppointment: Long? = null,
    var appointmentId: Long? = null,
    var status: ExaminationStatus = ExaminationStatus.NEW,
    var createAt: LocalDateTime? = null,
    var createBy: Long? = null,
    var lastUpdatedAt: LocalDateTime? = null,
    var lastUpdateBy: Long? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
//    var statusId: Long? = null,
) {
}
