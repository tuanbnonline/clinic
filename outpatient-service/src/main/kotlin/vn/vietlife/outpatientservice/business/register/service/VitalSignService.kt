package vn.vietlife.outpatientservice.business.register.service

import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.register.entity.VitalSignEntity
import vn.vietlife.outpatientservice.business.register.exception.VitalSignNotFoundException
import vn.vietlife.outpatientservice.business.register.repository.VitalSignRepository
import java.util.*

@Service
class VitalSignService(
    private val vitalSignRepository: VitalSignRepository,
    private val registerService: RegisterService
) {
    fun saveVitalSign(vitalSign: VitalSignEntity): VitalSignEntity {
        val register = registerService.findById(vitalSign.registerId)

        var latestVersion = vitalSignRepository.findLatestVersionByRegister(vitalSign.registerId)
        if (latestVersion == null) {
            latestVersion = 1
        } else {
            latestVersion++
        }

        vitalSign.version = latestVersion
        vitalSign.regNum = register.code
        vitalSign.patientId = register.patientId

        return vitalSignRepository.save(vitalSign)
    }

    fun getById(id: UUID): VitalSignEntity {
        return vitalSignRepository.findById(id)
            .orElseThrow { VitalSignNotFoundException("vitalSignNotFound", "Không tìm thấy dấu hiệu sinh tồn") }
    }

    fun getLatestVitalSign(registerId: UUID) =
        vitalSignRepository.findLatestVitalSignByRegister(registerId)

    fun getByPatient(patientId: UUID) = vitalSignRepository.findByPatient(patientId)
    fun findByRegister(patientId: UUID) = vitalSignRepository.findByRegister(patientId)

    fun deleteVitalSign(vitalSignId: UUID): VitalSignEntity {
        val vitalSign = getById(vitalSignId)
        vitalSign.isDeleted = true
        return vitalSignRepository.save(vitalSign)
    }
}