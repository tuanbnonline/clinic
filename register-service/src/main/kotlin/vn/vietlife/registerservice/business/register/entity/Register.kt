package vn.vietlife.registerservice.business.register.entity

import jakarta.persistence.*
import java.time.LocalDate

@Entity
@Table(name = "his_register")
class Register(

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    var id: Long? = null,
    var code: String? = null,
    var patientId: Long? = null,
    var age: Long? = null,
    var registerType: Type? = Type.SERVICE,
    var groupPatient: Long? = null,
    var registerDate: LocalDate? = null,
    var requestType: Long? = null,
    var resourceVisit: Long? = null,
    var resourceUser: Long? = null,
    var isInsurance: Long? = null,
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
    var prioritize: Long? = null,
    var isAppointment: Long? = null,
    var appointmentId: Long? = null,
    var createAt: Long? = null,
    var createBy: Long? = null,
    var lastUpdateAt: Long? = null,
    var lastUpdateBy: Long? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
    var statusId: Long? = null,
) {
    enum class Type {
        //Bao hiem y te
        INSURANCE,

        //Dich vu
        SERVICE
    }
}
