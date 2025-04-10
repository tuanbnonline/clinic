package vn.vietlife.registerservice.business.register.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.stereotype.Service
import vn.vietlife.core.config.I18n
import vn.vietlife.registerservice.business.register.dto.RegisterDTO
import vn.vietlife.registerservice.business.register.entity.Patient
import vn.vietlife.registerservice.business.register.exception.PatientNotFoundException
import vn.vietlife.registerservice.business.register.repository.PatientRepository

@Service
@Transactional
class PatientService(
    private val patientRepository: PatientRepository,
    private val modelMapper: ModelMapper,
    private val i18n: I18n
) {
    fun createPatient(dto: RegisterDTO): Patient {
        val patient = modelMapper.map(dto.primary, Patient::class.java)
        return patientRepository.save(patient)
    }

    fun findById(id: Long): Patient {
        return patientRepository.findById(id)
            .orElseThrow { PatientNotFoundException("notFound", i18n.getMessage("patient.notFound")) }
    }

}