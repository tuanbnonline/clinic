package vn.vietlife.registerservice.business.register.entity

import jakarta.persistence.*
import java.time.Instant

@Entity
@Table(name = "his_register")
class Register(

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    var id: Long? = null,
    var code: String? = null,
    var patientId: Long? = null,
    var registerType: RegisterType = RegisterType.DICH_VU,
    var groupPatient: Long? = null,
    var registerDate: Instant? = null,
    var requestType: Long? = null,
    var resourceVisit: Long? = null,
    var resourceUser: Long? = null,
    var isInsuarance: Long? = null,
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
    var reason: Long? = null,
    var noFees: Long? = null,
    var isExam: Long? = null,
    var prioritize: Long? = null,
    var isAppointment: Long? = null,
    var appointmentId: Long? = null,
    var createAt: Long? = null,
    var createBy: Long? = null,
    var lastUpdateAt: Long? = null,
    var lastUpdateBy: Long? = null,
    var isActive: Long? = null,
    var isDeleted: Long? = null,
) {
    enum class RegisterType {
        //Bao hiem y te
        BHYT,

        //Dich vu
        DICH_VU
    }
}
