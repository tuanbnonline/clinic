package vn.vietlife.registerservice.business.register.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.stereotype.Service
import vn.vietlife.registerservice.business.register.dto.RegisterDTO
import vn.vietlife.registerservice.business.register.entity.PatientRelatives
import vn.vietlife.registerservice.business.register.repository.PatientRelativesRepository

@Service
@Transactional
class PatientRelativesService(
    private val patientRelativesRepository: PatientRelativesRepository,
    private val modelMapper: ModelMapper,
) {
    fun createPatientRelatives(dto: RegisterDTO, patientId: Long): PatientRelatives? {
        if (dto.moreInfo?.relFullName.isNullOrBlank()) {
            return null
        }

        val patientRelatives = PatientRelatives(patientId = patientId).apply {
            modelMapper.map(dto.moreInfo, this)
        }
        return patientRelativesRepository.save(patientRelatives)
    }
}