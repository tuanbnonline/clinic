package vn.vietlife.outpatientservice.business.register.service

import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.register.entity.VitalSignEntity
import vn.vietlife.outpatientservice.business.register.exception.VitalSignNotFoundException
import vn.vietlife.outpatientservice.business.register.repository.VitalSignRepository

@Service
class VitalSignService(
    private val vitalSignRepository: VitalSignRepository,
) {
    fun saveVitalSign(vitalSign: VitalSignEntity): VitalSignEntity {
        var latestVersion =
            vitalSignRepository.findLatestVersionByRegisterAndPatient(vitalSign.registerId, vitalSign.patientId)
        if (latestVersion == null) {
            latestVersion = 1
        } else {
            latestVersion++
        }

        vitalSign.version = latestVersion

        return vitalSignRepository.save(vitalSign)
    }

    fun getById(id: Long): VitalSignEntity {
        return vitalSignRepository.findById(id)
            .orElseThrow { VitalSignNotFoundException("vitalSignNotFound", "Vital sign not found") }
    }

    fun getLatestVitalSign(registerId: Long, patientId: Long) =
        vitalSignRepository.findLatestVitalSignByRegisterAndPatient(registerId, patientId)

    fun getByPatient(patientId: Long) = vitalSignRepository.findByPatient(patientId)

    fun deleteVitalSign(vitalSignId: Long): VitalSignEntity {
        val vitalSign = getById(vitalSignId)
        vitalSign.isDeleted = true
        return vitalSignRepository.save(vitalSign)
    }
}