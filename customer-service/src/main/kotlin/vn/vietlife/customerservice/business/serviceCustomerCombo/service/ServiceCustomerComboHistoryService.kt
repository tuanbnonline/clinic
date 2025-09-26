package vn.vietlife.customerservice.business.serviceCustomerCombo.service

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.customerservice.business.serviceCustomerCombo.dto.response.projection.ServiceCustomerComboHistoryProjection
import vn.vietlife.customerservice.business.serviceCustomerCombo.repository.ServiceCustomerComboHistoryRepository
import java.util.*

@Service
class ServiceCustomerComboHistoryService(
    private val repository: ServiceCustomerComboHistoryRepository
) {

    fun getByServiceCustomerComboIdAndServiceId(
        serviceComboCustomerId: UUID,
        serviceId: UUID,
        pageable: Pageable
    ): Page<ServiceCustomerComboHistoryProjection> {
        return repository.findAllByServiceComboCustomerId(serviceComboCustomerId, serviceId, pageable)

    }
    fun isComboUsed(serviceCustomerComboId: UUID): Boolean {
        return repository.existsByServiceComboCustomerId(serviceCustomerComboId)
    }
}