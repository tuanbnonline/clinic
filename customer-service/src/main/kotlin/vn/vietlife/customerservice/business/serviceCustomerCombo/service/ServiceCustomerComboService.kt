package vn.vietlife.customerservice.business.servicecustomercombo.service

import org.modelmapper.ModelMapper
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.constant.customer.CustomerPaymentStatus
import vn.vietlife.customerservice.business.servicecustomercombo.dto.request.SearchServiceCustomerComboRequestDTO
import vn.vietlife.customerservice.business.servicecustomercombo.dto.request.ServiceComboCustomerMemberRequestDTO
import vn.vietlife.customerservice.business.servicecustomercombo.dto.request.ServiceCustomerComboRequestDTO
import vn.vietlife.customerservice.business.servicecustomercombo.dto.request.ServiceCustomerComboStatus
import vn.vietlife.customerservice.business.servicecustomercombo.dto.response.PatientServiceComboDetails
import vn.vietlife.customerservice.business.servicecustomercombo.dto.response.ServiceComboCustomerAmount
import vn.vietlife.customerservice.business.servicecustomercombo.dto.response.ServiceComboCustomerResponse
import vn.vietlife.customerservice.business.servicecustomercombo.dto.response.ServiceCustomerComboDTO
import vn.vietlife.customerservice.business.servicecustomercombo.dto.response.projection.ServiceComboProjection
import vn.vietlife.customerservice.business.servicecustomercombo.dto.response.projection.ServiceCustomerComboProjection
import vn.vietlife.customerservice.business.servicecustomercombo.entity.ServiceComboCustomer
import vn.vietlife.customerservice.business.servicecustomercombo.entity.ServiceComboCustomerDetail
import vn.vietlife.customerservice.business.servicecustomercombo.exception.ServiceCustomerComboInUsedException
import vn.vietlife.customerservice.business.servicecustomercombo.exception.ServiceCustomerComboNotFoundException
import vn.vietlife.customerservice.business.servicecustomercombo.repository.ServiceCustomerComboRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.feign.common.AdminClient
import vn.vietlife.utils.feign.common.OutpatientClient
import vn.vietlife.utils.feign.dto.request.CreatePatientDTO
import vn.vietlife.utils.feign.dto.response.PatientResponseDTO
import java.time.LocalDateTime
import java.util.*

@Service
@Transactional
class ServiceCustomerComboService(
    private val repository: ServiceCustomerComboRepository,
    private val outpatientClient: OutpatientClient,
    private val adminClient: AdminClient,
    private val modelMapper: ModelMapper,
    private val serviceCustomerComboDetailService: ServiceCustomerComboDetailService,
    private val serviceCustomerComboHistoryService: ServiceCustomerComboHistoryService,
    private val requestUtils: RequestUtils,
    private val serviceComboCustomerMemberService: ServiceComboCustomerMemberService,
) {
    val logger = LoggerFactory.getLogger(this::class.java)

    fun search(
        search: SearchServiceCustomerComboRequestDTO,
        pageable: Pageable,
        withMembers: Boolean = false,
    ): Page<ServiceCustomerComboProjection> {
        when (search.status) {
            ServiceCustomerComboStatus.NEW -> {
                //Lay nhung ban ghi chua den ngay hieu luc hay ngay hom nay nho hon ngay hieu luc
                search.isActive = false
            }

            ServiceCustomerComboStatus.EFFECTIVE -> {
                //Lay nhung ban ghi chua dang trong ngay hieu luc hay hom nay lon hon ngay hieu luc va nho hon ngay het han
                search.isActive = true
            }

            ServiceCustomerComboStatus.EXPIRED -> {
                //Lay nhung ban ghi da qua ngay hieu luc hay ngay hom nay da qua ngay het hieu luc
                search.isActive = false
            }

            null -> {}
        }


        return when (withMembers) {
            true -> repository.searchWithMember(search, pageable)
            false -> repository.search(search, pageable)
        }

    }


    fun searchDetails(
        search: SearchServiceCustomerComboRequestDTO,
        pageable: Pageable,
    ): Page<PatientServiceComboDetails> {
        val rs: MutableList<PatientServiceComboDetails> = mutableListOf()
        val serviceCombos = search(search, pageable)
        val serviceComboIds = serviceCombos.mapNotNull { it.getId() }
        val details = serviceCustomerComboDetailService.getByServiceCustomerComboIds(serviceComboIds)
            .groupBy { it.getServiceComboCustomerId() }
        serviceCombos.forEach {
            val newItem = PatientServiceComboDetails(
                id = it.getId().toString(),
                serviceCombo = it,
                details = details[it.getId()] ?: emptyList()
            )
            rs.add(newItem)
        }


        return PageImpl(rs, serviceCombos.pageable, serviceCombos.totalElements)

    }

    fun searchDetailsWithMember(
        search: SearchServiceCustomerComboRequestDTO,
        pageable: Pageable,
    ): Page<PatientServiceComboDetails> {
        val rs: MutableList<PatientServiceComboDetails> = mutableListOf()
        val serviceCombos = search(search, pageable, withMembers = true)
        val serviceComboIds = serviceCombos.mapNotNull { it.getId() }
        val details = serviceCustomerComboDetailService.getByServiceCustomerComboIds(serviceComboIds)
            .groupBy { it.getServiceComboCustomerId() }
        serviceCombos.forEach {
            val newItem = PatientServiceComboDetails(
                id = it.getId().toString(),
                serviceCombo = it,
                details = details[it.getId()] ?: emptyList()
            )
            rs.add(newItem)
        }


        return PageImpl(rs, serviceCombos.pageable, serviceCombos.totalElements)

    }

    fun getById(id: UUID): ServiceComboCustomer {
        return repository.findFirstByIdAndIsDeleted(id)
            ?: throw ServiceCustomerComboNotFoundException("notFound", "ServiceComboCustomer not found")
    }

    fun getByIdDetail(id: UUID): ServiceCustomerComboDTO {
        return getById(id).run {
            val rs = modelMapper.map(this, ServiceCustomerComboDTO::class.java)
            rs.serviceComboDetails = emptyList()
            rs
        }
    }

    fun createServiceCustomerCombo(request: ServiceCustomerComboRequestDTO): ServiceComboCustomer {
        val now = LocalDateTime.now()
        val isActive =
            (request.activeTime == null || request.activeTime!! <= now) && (request.expireTime == null || now <= request.expireTime)
        return if (request.customerId == null) {
            //Tao moi khach hang
            val patient = createPatient(request)
            val customerServiceCombo =
                repository.save(modelMapper.map(request, ServiceComboCustomer::class.java).apply {
                    this.customerId = patient?.id!!
                    this.isActive = isActive
                    this.paymentStatus = CustomerPaymentStatus.UNPAID
                    siteId = requestUtils.getSiteId()
                })
            if (request.comboId != null) {
                saveComboServiceDetails(customerServiceCombo.id!!, request.comboId!!)
            }
            val dto = serviceComboCustomerToDto(customerServiceCombo)
            serviceComboCustomerMemberService.create(dto)
            customerServiceCombo
        } else {
            val customerServiceCombo =
                repository.save(modelMapper.map(request, ServiceComboCustomer::class.java).apply {
                    this.isActive = isActive
                    this.paymentStatus = CustomerPaymentStatus.UNPAID
                    siteId = requestUtils.getSiteId()
                })
            if (request.comboId != null) {
                saveComboServiceDetails(customerServiceCombo.id!!, request.comboId!!)
            }
            val dto = serviceComboCustomerToDto(customerServiceCombo)
            serviceComboCustomerMemberService.create(dto)
            customerServiceCombo
        }

    }

    fun updateServiceCustomerCombo(id: UUID, request: ServiceCustomerComboRequestDTO): ServiceComboCustomer {
        if (serviceCustomerComboHistoryService.isComboUsed(id)) {
            throw ServiceCustomerComboInUsedException("comboInUsed", "Gói đang được sử dụng không được sửa")
        }
        val now = LocalDateTime.now()
        return getById(id).let {
            val isActive =
                (request.activeTime == null || request.activeTime!! <= now) && (request.expireTime == null || now <= request.expireTime)
            val entity = modelMapper.map(request, ServiceComboCustomer::class.java).apply {
                this.id = id
                this.isActive = isActive
                this.paymentStatus = it.paymentStatus
            }
            repository.save(entity)
            if (request.comboId != null) {
                saveComboServiceDetails(id, request.comboId!!)
            }
            entity
        }
    }

    private fun createPatient(request: ServiceCustomerComboRequestDTO): PatientResponseDTO? {
        return outpatientClient.createPatient(
            CreatePatientDTO(
                fullName = request.fullName,
                dateOfBirth = request.dateOfBirth,
                gender = request.gender,
                phoneNumber = request.phoneNumber,
                address = request.addressDetail,
                addressId = request.addressId,
                fullAddress = request.fullAddress,
                email = request.email,
                nationalId = request.nationalId,
            )
        ).data
    }

    fun deleteById(id: UUID): ServiceComboCustomer {
        return getById(id).apply {
            isDeleted = true
            repository.save(this)
        }
    }

    fun saveComboServiceDetails(customerServiceComboId: UUID, comboId: UUID) {
        val response = adminClient.getServiceComboDetailByComboId(comboId)
        if (response.status == HttpStatus.OK.value()) {
            val details = response.data?.map {
                ServiceComboCustomerDetail(
                    serviceId = it.serviceId,
                    quantity = it.quantity,
                    serviceComboCustomerId = customerServiceComboId,
                    quantityLeft = it.quantity,
                    quantityUsed = 0,
                )
            } ?: emptyList()
            serviceCustomerComboDetailService.deleteAllByServiceCustomerComboId(customerServiceComboId)
            serviceCustomerComboDetailService.saveCustomerServiceCombo(details)
        }
    }

    fun updatePaymentStatus(serviceComboCustomerId: UUID) {
        try {
            val combo = getById(serviceComboCustomerId)
            combo.paymentStatus = CustomerPaymentStatus.PAID
            repository.save(combo)
        } catch (ex: Exception) {
            logger.error("Lỗi khi cập nhật trạng thái thanh toán cho combo có id $serviceComboCustomerId: ${ex.message}")
            throw ex
        }
    }

    fun getByPatientId(patientId: UUID): List<ServiceComboCustomerResponse> {
        val siteId = requestUtils.getSiteId()
        return repository.findByPatientId(patientId, siteId)
    }

    fun getAllServiceComboByServiceCustomerComboIds(ids: List<UUID>): List<ServiceComboProjection> {
        return repository.getAllServiceComboByServiceCustomerComboIds(ids)
    }

    fun getTotalAmountByServiceComboCustomerId(serviceComboCustomerId: UUID): ServiceComboCustomerAmount? {
        return repository.getTotalAmountByServiceComboCustomerId(serviceComboCustomerId)
    }

    fun getServiceComboCustomerForMember(serviceComboCustomerId: UUID): ServiceComboProjection {
        return repository.getServiceComboCustomerForMember(serviceComboCustomerId)
    }

    fun serviceComboCustomerToDto(serviceComboCustomer: ServiceComboCustomer): ServiceComboCustomerMemberRequestDTO {
        return ServiceComboCustomerMemberRequestDTO(
            serviceComboCustomerId = serviceComboCustomer.id,
            comboId = serviceComboCustomer.comboId,
            customerId = serviceComboCustomer.customerId,
        )
    }

}