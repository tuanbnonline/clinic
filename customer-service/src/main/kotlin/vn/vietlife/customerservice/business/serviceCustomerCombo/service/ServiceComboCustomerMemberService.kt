package vn.vietlife.customerservice.business.serviceCustomerCombo.service

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.customerservice.business.category.exception.ServiceComboCustomerMemberExceptionNotFoundException
import vn.vietlife.customerservice.business.serviceCustomerCombo.dto.request.ServiceComboCustomerMemberRequestDTO
import vn.vietlife.customerservice.business.serviceCustomerCombo.dto.response.projection.ServiceComboCustomerMemberProjection
import vn.vietlife.customerservice.business.serviceCustomerCombo.entity.ServiceComboCustomerMember
import vn.vietlife.customerservice.business.serviceCustomerCombo.repository.ServiceComboCustomerMemberRepository

import java.util.UUID

@Service
@Transactional
class ServiceComboCustomerMemberService(
    private val serviceComboCustomerMemberRepository: ServiceComboCustomerMemberRepository,
) {

    fun list(serviceComboCustomerId: UUID, pageable: Pageable): Page<ServiceComboCustomerMemberProjection> {
        return serviceComboCustomerMemberRepository.list(serviceComboCustomerId, pageable)
    }

    fun create(request: ServiceComboCustomerMemberRequestDTO) {
        val serviceComboCustomerId = request.serviceComboCustomerId
            ?: throw ServiceComboCustomerMemberExceptionNotFoundException(
                "invalidField",
                "Chưa có khách hàng mua gói",
                null
            )
        val comboId = request.comboId
            ?: throw ServiceComboCustomerMemberExceptionNotFoundException(
                "invalidField",
                "Chưa mua gói",
                null
            )
        val checkDuplicate = checkDuplicate(request.customerId, request.serviceComboCustomerId)
        if(checkDuplicate) throw ServiceComboCustomerMemberExceptionNotFoundException(
            "invalidField",
            "Người thụ hưởng đã tồn tại",
            null
        )
        val checkHasMainCustomer = serviceComboCustomerMemberRepository.checkHasMainCustomer(request.serviceComboCustomerId)
        val serviceComboCustomerMember = ServiceComboCustomerMember(
            serviceComboCustomerId = serviceComboCustomerId,
            comboId = comboId,
            customerId = request.customerId,
            isMainCustomer = !checkHasMainCustomer,
            isActive = true,
            isDeleted= false
        )
        serviceComboCustomerMemberRepository.save(serviceComboCustomerMember)
    }

    fun update(id: UUID, request: ServiceComboCustomerMemberRequestDTO) {
        serviceComboCustomerMemberRepository.findById(id).ifPresent { serviceComboCustomerMember ->
           serviceComboCustomerMember.customerId = request.customerId
            serviceComboCustomerMemberRepository.save(serviceComboCustomerMember)
        }
    }

    fun delete(id: UUID) {
        serviceComboCustomerMemberRepository.findById(id).ifPresent { serviceComboCustomerMember ->
            serviceComboCustomerMember.isDeleted = true
            serviceComboCustomerMemberRepository.save(serviceComboCustomerMember)
        }
    }

    fun detail(id: UUID): ServiceComboCustomerMemberProjection {
        return serviceComboCustomerMemberRepository.detail(id)
    }

    fun checkDuplicate(customerId: UUID?, serviceComboCustomerId: UUID?): Boolean {
        return serviceComboCustomerMemberRepository.checkDuplicate(customerId, serviceComboCustomerId)
    }
    
}