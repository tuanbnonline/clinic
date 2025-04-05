package vn.vietlife.registerservice.business.register.dto

import org.springframework.web.multipart.MultipartFile
import vn.vietlife.registerservice.business.register.entity.Register
import java.io.Serializable
import java.time.Instant

/**
 * DTO for {@link vn.vietlife.registerservice.business.register.entity.Register}
 */
data class RegisterDTO(
    val id: Long? = null,
    val code: String? = null,
    val patientId: Long? = null,
    val registerType: Register.Type = Register.Type.DICH_VU,
    val groupPatient: Long? = null,
    val registerDate: Instant? = null,
    val requestType: Long? = null,
    val resourceVisit: Long? = null,
    val resourceUser: Long? = null,
    val isInsuarance: Long? = null,
    val insId: Long? = null,
    val insNum: Long? = null,
    val insGuarantee: Long? = null,
    val insNote: Long? = null,
    val vnInsNum: Long? = null,
    val vnInsReg: Long? = null,
    val vnInsCode: Long? = null,
    val vnInsFrom: Long? = null,
    val vnInsTo: Long? = null,
    val vnInsYear5: Long? = null,
    val vnInsAddress: Long? = null,
    val reason: Long? = null,
    val noFees: Long? = null,
    val isExam: Long? = null,
    val prioritize: Long? = null,
    val isAppointment: Long? = null,
    val appointmentId: Long? = null,
    val createAt: Long? = null,
    val createBy: Long? = null,
    val lastUpdateAt: Long? = null,
    val lastUpdateBy: Long? = null,
    val isActive: Long? = null,
    val isDeleted: Long? = null,
    val file: MultipartFile? = null,
) : Serializable