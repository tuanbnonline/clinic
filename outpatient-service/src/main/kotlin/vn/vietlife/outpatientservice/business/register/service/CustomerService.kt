package vn.vietlife.outpatientservice.business.register.service

import org.modelmapper.ModelMapper
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.config.I18n
import vn.vietlife.core.constant.file.ObjectType
import vn.vietlife.outpatientservice.business.register.dto.request.CustomerRequest
import vn.vietlife.outpatientservice.business.register.dto.request.PatientSearchRequestDTO
import vn.vietlife.outpatientservice.business.register.dto.response.CustomerProjection
import vn.vietlife.outpatientservice.business.register.dto.response.CustomerResponse
import vn.vietlife.outpatientservice.business.register.dto.response.CustomerResponseDTO
import vn.vietlife.outpatientservice.business.register.entity.PatientEntity
import vn.vietlife.outpatientservice.business.register.exception.PatientNotFoundException
import vn.vietlife.outpatientservice.business.register.repository.PatientRepository
import vn.vietlife.utils.feign.common.FileClient
import java.util.*

@Service
@Transactional
class CustomerService(
    private val patientRepository: PatientRepository,
    private val modelMapper: ModelMapper,
    private val i18n: I18n,
    private val fileClient: FileClient,
    private val patientService: PatientService,
    private val patientRelativesService: PatientRelativesService,
) {

    val logger = LoggerFactory.getLogger(this::class.java)

    fun createCustomer(request: CustomerRequest): PatientEntity {
        val patient = if (request.administrativeInfo?.id == null) {
            patientService.createPatient(request.administrativeInfo, request.additionalInfo)
        } else {
            patientService.updatePatient(
                request.administrativeInfo.id!!,
                request.administrativeInfo,
                request.additionalInfo
            )
        }
        patientRepository.save(patient)
        patientRelativesService.savePatientRelatives(request.relativeInfo, patient.id!!)
        return patient
    }

    fun findByIdDetail(id: UUID): PatientEntity {
        return patientRepository.findCustomerByIdDetail(id) ?: throw PatientNotFoundException(
            "notFound",
            i18n.getMessage("patient.notFound")
        )
    }

    fun getByIdDetail(id: UUID): CustomerResponse {
        val rs = CustomerResponse()
//        val register = findById(id)
        val patient = patientService.findById(id)
        //Khong co nguoi than vi load theo loai
        val avatar = try {
            fileClient.getByObjectIdAndObjectType(patient.id!!, ObjectType.PATIENT).run {
                if (this.status == HttpStatus.OK.value()) {
                    this.data?.firstOrNull()
                } else {
                    null
                }
            }
        } catch (e: Exception) {
            null
        }
        modelMapper.map(patient, rs.administrativeInfo)

        modelMapper.map(patient, rs.additionalInfo)
        rs.administrativeInfo.avatarAttachment = avatar
        return rs
    }

    fun search(search: PatientSearchRequestDTO, pageable: Pageable): Page<CustomerProjection> {
        return patientRepository.searchCustomer(search, pageable)
    }

    fun searchCustom(search: PatientSearchRequestDTO, pageable: Pageable): Page<CustomerResponseDTO> {
        return patientRepository.searchCustomerCustom(search, pageable)
    }

    fun updateCustomer(id: UUID, request: CustomerRequest): PatientEntity? {
        findByIdDetail(id)
        return createCustomer(request)
    }


    fun findByIdGeneral(id: UUID): CustomerProjection {
        return patientRepository.findByIdGeneral(id)
    }

    fun delete(id: UUID): UUID {
        val patient = getById(id)
        patient.isDeleted = true
        patientRepository.save(patient)
        logger.info("Delete patient successful, id={}", id)
        return id
    }

    fun getById(id: UUID): PatientEntity {
        return patientRepository.findCustomerByIdDetail(id)
            ?: throw PatientNotFoundException(
                "notFound",
                i18n.getMessage("patient.notFound")
            )
    }

}