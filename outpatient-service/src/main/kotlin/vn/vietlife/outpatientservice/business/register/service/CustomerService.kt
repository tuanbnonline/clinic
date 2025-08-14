package vn.vietlife.outpatientservice.business.register.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.core.config.I18n
import vn.vietlife.outpatientservice.business.register.dto.request.CustomerRequest
import vn.vietlife.outpatientservice.business.register.dto.request.PatientSearchRequestDTO
import vn.vietlife.outpatientservice.business.register.dto.response.CustomerProjection
import vn.vietlife.outpatientservice.business.register.dto.response.CustomerResponse
import vn.vietlife.outpatientservice.business.register.entity.PatientEntity
import vn.vietlife.outpatientservice.business.register.entity.PatientRelativesEntity
import vn.vietlife.outpatientservice.business.register.exception.PatientNotFoundException
import vn.vietlife.outpatientservice.business.register.repository.PatientRepository
import vn.vietlife.utils.feign.AdminClient
import java.time.LocalDate
import java.util.*

@Service
@Transactional
class CustomerService(
    private val patientRepository: PatientRepository,
    private val modelMapper: ModelMapper,
    private val i18n: I18n,
    private val seqGenerateTableService: SeqGenerateTableService,
    private val adminClient: AdminClient,
    private val patientService: PatientService,
    private val patientRelativesService: PatientRelativesService
) {
    fun createCustomer(request: CustomerRequest): PatientEntity {
        val patient = modelMapper.map(request, PatientEntity::class.java)
        patient.apply {
            patientService.assignDivisionByDivisionId(this)
            code = patientService.generateCode()
            id = null
            yearOfBirth = request.dateOfBirth?.year
        }
        patientRepository.save(patient)
        savePatientRelative(patient, request)
        return patient
    }

    fun findByIdDetail(id: UUID): CustomerResponse {
        return patientRepository.findCustomerByIdDetail(id) ?: throw PatientNotFoundException(
            "notFound",
            i18n.getMessage("patient.notFound")
        )
    }

    fun search(search: PatientSearchRequestDTO, pageable: Pageable): Page<CustomerProjection> {
        return patientRepository.searchCustomer(search, pageable)
    }

    fun updateCustomer(id: UUID, request: CustomerRequest): PatientEntity? {
        findByIdDetail(id)
        val patient = modelMapper.map(request, PatientEntity::class.java)
        patient.apply {
            patientService.assignDivisionByDivisionId(this)
            code = patientService.generateCode()
            this.id = id
            yearOfBirth = request.dateOfBirth?.year
        }
        patientRepository.save(patient)
        savePatientRelative(patient, request)
        return patient
    }

    private fun savePatientRelative(patient: PatientEntity, request: CustomerRequest) {
        patientRelativesService.savePatientRelatives(
            PatientRelativesEntity(
                siteId = request.site,
                patientId = patient.id!!,
                relation = request.relRelation,
                fullName = request.relFullName,
                dateOfBirth = request.relDateOfBirth,
                yearOfBirth = request.relDateOfBirth?.year?.toLong(),
                gender = request.relGender,
                age = if (request.relDateOfBirth?.year != null) LocalDate.now().year - request.relDateOfBirth?.year?.toLong()!! else null,
                phoneNumber = request.relPhoneNumber,
                fullAddress = request.relFullAddress,
                workPlace = request.relWorkPlace,
                workPlaceAddress = request.relWorkPlaceAddress,
            )
        )
    }

    fun findByIdGeneral(id: UUID): CustomerProjection {
        return patientRepository.findByIdGeneral(id)
    }
}