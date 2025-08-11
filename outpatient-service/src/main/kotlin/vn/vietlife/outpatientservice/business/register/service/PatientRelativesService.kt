package vn.vietlife.outpatientservice.business.register.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterRequest
import vn.vietlife.outpatientservice.business.register.dto.response.projection.PatientRelativeProjection
import vn.vietlife.outpatientservice.business.register.entity.PatientRelativesEntity
import vn.vietlife.outpatientservice.business.register.exception.PatientRelativesConflictException
import vn.vietlife.outpatientservice.business.register.exception.PatientRelativesNotFoundException
import vn.vietlife.outpatientservice.business.register.repository.PatientRelativesRepository
import java.util.*

@Service
@Transactional
class PatientRelativesService(
    private val patientRelativesRepository: PatientRelativesRepository,
    private val modelMapper: ModelMapper,
) {
    fun getById(relativeId: UUID): PatientRelativesEntity {
        return patientRelativesRepository.findByIdAndIsActiveAndIsDeleted(relativeId)
            ?: throw PatientRelativesNotFoundException(
                "notFound", "patient relatives not found",
            )
    }

    fun createPatientRelatives(dto: RegisterRequest, patientId: UUID): PatientRelativesEntity? {
        if (dto.moreInfo?.relFullName.isNullOrBlank()) {
            return null
        }
        val moreInfo = dto.moreInfo!!
        val entity = if (moreInfo.relId != null) {
            getById(moreInfo.relId!!).apply {
                this.phoneNumber = moreInfo.relPhoneNumber
                this.dateOfBirth = moreInfo.relDateOfBirth
                this.fullAddress = moreInfo.relFullAddress
                this.fullName = moreInfo.relFullName
                this.gender = moreInfo.relGender
                this.yearOfBirth = moreInfo.relDateOfBirth?.year?.toLong()
                this.workPlaceAddress = moreInfo.relWorkPlaceAddress
                this.relation = moreInfo.relRelation
            }
        } else {
            PatientRelativesEntity(
                patientId = patientId,
                phoneNumber = moreInfo.relPhoneNumber,
                dateOfBirth = moreInfo.relDateOfBirth,
                fullAddress = moreInfo.relFullAddress,
                fullName = moreInfo.relFullName,
                gender = moreInfo.relGender,
                yearOfBirth = moreInfo.relDateOfBirth?.year?.toLong(),
                workPlaceAddress = moreInfo.relWorkPlaceAddress,
                relation = moreInfo.relRelation,
            )
        }

        return patientRelativesRepository.save(entity)
    }

    fun savePatientRelatives(entity: PatientRelativesEntity): PatientRelativesEntity {
        return patientRelativesRepository.save(entity)
    }

    fun updatePatientRelatives(dto: RegisterRequest, patientId: UUID): PatientRelativesEntity? {
        if (dto.moreInfo?.relFullName.isNullOrBlank()) {
            return null
        }
        val oldEntity = findByPatientId(patientId)
        val moreInfo = dto.moreInfo!!
        val patientRelativesEntity = PatientRelativesEntity(
            id = oldEntity?.id,
            patientId = patientId,
            phoneNumber = moreInfo.relPhoneNumber,
            dateOfBirth = moreInfo.relDateOfBirth,
            fullAddress = moreInfo.relFullAddress,
            fullName = moreInfo.relFullName,
            gender = moreInfo.relGender,
            yearOfBirth = moreInfo.relDateOfBirth?.year?.toLong(),
            workPlaceAddress = moreInfo.relWorkPlaceAddress,
            relation = moreInfo.relRelation,
            isActive = oldEntity?.isActive ?: true,
            siteId = oldEntity?.siteId,
            isDeleted = oldEntity?.isDeleted ?: false,
        )
        return patientRelativesRepository.save(patientRelativesEntity)
    }

//    fun updatePatientRelatives(dto: RegisterRequest, patientId: UUID): PatientRelativesEntity {
//        if (dto.moreInfo?.relFullName.isNullOrBlank()) {
//            return null
//        }
//
//        val patientRelativesEntity = PatientRelativesEntity(patientId = patientId).apply {
//            modelMapper.map(dto.moreInfo, this)
//        }
//        return patientRelativesRepository.save(patientRelativesEntity)
//    }

    fun findByPatientId(patientId: UUID): PatientRelativesEntity? {
        return patientRelativesRepository.findFirstByPatientId(patientId)
    }

    fun findAllByPatientId(patientId: UUID): List<PatientRelativeProjection> {
        return patientRelativesRepository.findAllByPatientId(patientId)
    }

    fun findByRelationIdAndPatientId(patientId: UUID, relationId: UUID): PatientRelativesEntity? {
        return patientRelativesRepository.findByPatientIdAndRelationAndIsActiveTrueAndIsDeletedFalse(
            patientId,
            relationId
        ).run {
            if (this.size > 1) {
                throw PatientRelativesConflictException("twoRelation", "Patient has two more relation ")
            }
            this.firstOrNull()
        }
    }
}