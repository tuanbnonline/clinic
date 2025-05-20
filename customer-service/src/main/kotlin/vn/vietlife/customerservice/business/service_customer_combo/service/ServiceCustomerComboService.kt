package vn.vietlife.customerservice.business.service_customer_combo.service

import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.customerservice.business.service_customer_combo.dto.request.SearchServiceCustomerComboRequestDTO
import vn.vietlife.customerservice.business.service_customer_combo.dto.request.ServiceCustomerComboRequestDTO
import vn.vietlife.customerservice.business.service_customer_combo.dto.request.ServiceCustomerComboStatus
import vn.vietlife.customerservice.business.service_customer_combo.dto.response.ServiceCustomerComboDTO
import vn.vietlife.customerservice.business.service_customer_combo.dto.response.projection.ServiceCustomerComboProjection
import vn.vietlife.customerservice.business.service_customer_combo.entity.ServiceCustomerCombo
import vn.vietlife.customerservice.business.service_customer_combo.exception.ServiceCustomerComboNotFoundException
import vn.vietlife.customerservice.business.service_customer_combo.repository.ServiceCustomerComboRepository
import vn.vietlife.utils.feign.OutpatientClient
import vn.vietlife.utils.feign.dto.request.CreatePatientDTO
import vn.vietlife.utils.feign.dto.request.PatientResponseDTO

@Service
class ServiceCustomerComboService(
    private val repository: ServiceCustomerComboRepository,
    private val outpatientClient: OutpatientClient,
    private val modelMapper: ModelMapper
) {

    fun search(search: SearchServiceCustomerComboRequestDTO, pageable: Pageable): Page<ServiceCustomerComboProjection> {
        when (search.status) {
            ServiceCustomerComboStatus.NEW -> {
                //Lay nhung ban ghi chua den ngay hieu luc
                search.isActive = false
            }

            ServiceCustomerComboStatus.EFFECTIVE -> {
                //Lay nhung ban ghi chua dang trong ngay hieu luc
                search.isActive = true
            }

            ServiceCustomerComboStatus.EXPIRED -> {
                //Lay nhung ban ghi chua qua ngay hieu luc <=> isActive = false
                search.isActive = false
            }

            null -> {}
        }


        return repository.search(search, pageable)

    }

    fun getById(id: Long): ServiceCustomerCombo {
        return repository.findFirstByIdAndIsActiveAndIsDeleted(id)
            ?: throw ServiceCustomerComboNotFoundException("notFound", "ServiceCustomerCombo not found")
    }

    fun getByIdDetail(id: Long): ServiceCustomerComboDTO {
        return getById(id).run {
            val rs = modelMapper.map(this, ServiceCustomerComboDTO::class.java)
            rs.serviceComboDetails = emptyList()
            rs
        }
    }

    fun createServiceCustomerCombo(request: ServiceCustomerComboRequestDTO): ServiceCustomerCombo {
        return if (request.customerId == null) {
            //Tao moi khac hang
            val patient = createPatient(request)
            ServiceCustomerCombo().apply {
                this.customerId = patient?.id!!
            }
        } else {
            repository.save(modelMapper.map(request, ServiceCustomerCombo::class.java))
        }

    }

    fun updateServiceCustomerCombo(id: Long, request: ServiceCustomerComboRequestDTO): ServiceCustomerCombo {
        return getById(id).run {
            val entity = modelMapper.map(request, ServiceCustomerCombo::class.java)
            repository.save(entity)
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
                fullAddress = request.fullAddress,
                email = request.email,
                nationalId = request.nationalId,
            )
        ).data
    }

}