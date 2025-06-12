package vn.vietlife.outpatientservice.business.register.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterRequest
import vn.vietlife.outpatientservice.business.register.entity.PatientRelativesEntity
import vn.vietlife.outpatientservice.business.register.repository.PatientRelativesRepository

@Service
@Transactional
class PatientRelativesService(
    private val patientRelativesRepository: PatientRelativesRepository,
    private val modelMapper: ModelMapper,
) {
    fun createPatientRelatives(dto: RegisterRequest, patientId: Long): PatientRelativesEntity? {
        if (dto.moreInfo?.relFullName.isNullOrBlank()) {
            return null
        }

        val patientRelativesEntity = PatientRelativesEntity(patientId = patientId).apply {
            modelMapper.map(dto.moreInfo, this)
        }
        return patientRelativesRepository.save(patientRelativesEntity)
    }

    fun savePatientRelatives(entity: PatientRelativesEntity): PatientRelativesEntity {
        return patientRelativesRepository.save(entity)
    }

    fun updatePatientRelatives(dto: RegisterRequest, id: Long) {

    }

//    fun updatePatientRelatives(dto: RegisterRequest, patientId: Long): PatientRelativesEntity {
//        if (dto.moreInfo?.relFullName.isNullOrBlank()) {
//            return null
//        }
//
//        val patientRelativesEntity = PatientRelativesEntity(patientId = patientId).apply {
//            modelMapper.map(dto.moreInfo, this)
//        }
//        return patientRelativesRepository.save(patientRelativesEntity)
//    }

    fun findByPatientId(patientId: Long): PatientRelativesEntity? {
        return patientRelativesRepository.findFirstByPatientId(patientId)
    }
}