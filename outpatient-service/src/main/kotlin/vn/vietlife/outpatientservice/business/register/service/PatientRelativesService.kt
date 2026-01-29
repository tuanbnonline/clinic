package vn.vietlife.outpatientservice.business.register.service

import org.modelmapper.ModelMapper
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterRequest
import vn.vietlife.outpatientservice.business.register.dto.request.RelativeInformation
import vn.vietlife.outpatientservice.business.register.dto.response.projection.PatientRelativeProjection
import vn.vietlife.outpatientservice.business.register.entity.PatientRelativesEntity
import vn.vietlife.outpatientservice.business.register.exception.PatientRelativesConflictException
import vn.vietlife.outpatientservice.business.register.exception.PatientRelativesNotFoundException
import vn.vietlife.outpatientservice.business.register.exception.PatientRelativesNotValidException
import vn.vietlife.outpatientservice.business.register.repository.PatientRelativesRepository
import vn.vietlife.utils.RequestUtils
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.*

@Service
@Transactional
class PatientRelativesService(
    private val patientRelativesRepository: PatientRelativesRepository,
    private val modelMapper: ModelMapper,
    private val requestUtils: RequestUtils,
) {
    fun getById(relativeId: UUID): PatientRelativesEntity {
        return patientRelativesRepository.findByIdAndIsActiveAndIsDeleted(relativeId)
            ?: throw PatientRelativesNotFoundException(
                "notFound", "Không tìm thấy người thân bệnh nhân",
            )
    }

    fun savePatientRelatives(dto: RegisterRequest, patientId: UUID): PatientRelativesEntity? {
        if (dto.relativeInfo == null || dto.relativeInfo?.fullName == null) {
            return null
        }
        val relativeInfo = dto.relativeInfo
        return savePatientRelatives(relativeInfo, patientId)
    }

    fun savePatientRelatives(info: RelativeInformation?, patientId: UUID): PatientRelativesEntity? {
        if (info?.fullName == null) {
            return null
        }
        if (info.fullName.isNullOrBlank()) {
            throw PatientRelativesNotValidException("fullNameNullOrBlank", "Tên người thân không được để trống")
        }
        if (info.relation == null) {
            throw PatientRelativesNotValidException("relationNull", "Quan hệ không được để trống")
        }
        val relativeEntity = if (info.id != null) {
            updatePatientRelatives(info, patientId)
        } else {
            createPatientRelatives(info, patientId)

        }

        return patientRelativesRepository.save(relativeEntity)
    }

    fun savePatientRelatives(entity: PatientRelativesEntity): PatientRelativesEntity {
        return patientRelativesRepository.save(entity)
    }

    private fun updatePatientRelatives(relative: RelativeInformation, patientId: UUID): PatientRelativesEntity {
        return getById(relative.id!!).apply {
            this.patientId = patientId
            this.relation = relative.relation
            this.fullName = relative.fullName
            this.dateOfBirth = relative.dateOfBirth
            this.yearOfBirth = relative.dateOfBirth?.year
            this.gender = relative.gender
            this.phoneNumber = relative.phoneNumber
            this.fullAddress = relative.fullAddress
            this.workPlaceAddress = relative.workPlaceAddress
            patientRelativesRepository.save(this)
        }
    }

    private fun createPatientRelatives(relative: RelativeInformation, patientId: UUID): PatientRelativesEntity {
        return PatientRelativesEntity(
            id = relative.id,
            siteId = requestUtils.getSiteId(),
            patientId = patientId,
            relation = relative.relation,
            fullName = relative.fullName,
            dateOfBirth = relative.dateOfBirth,
            yearOfBirth = relative.dateOfBirth?.year,
            gender = relative.gender,
            age = if (relative.dateOfBirth != null) ChronoUnit.YEARS.between(
                relative.dateOfBirth,
                LocalDate.now()
            ) else null,
            phoneNumber = relative.phoneNumber,
            fullAddress = relative.fullAddress,
            workPlaceAddress = relative.workPlaceAddress,
        ).apply {
            patientRelativesRepository.save(this)
        }
    }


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
                throw PatientRelativesConflictException("twoRelation", "Bệnh nhân đã có hơn hai quan hệ")
            }
            this.firstOrNull()
        }
    }
}