package vn.vietlife.customerservice.business.serviceCustomerCombo.service

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.customerservice.business.serviceCustomerCombo.dto.response.projection.ServiceCustomerComboDetailProjection
import vn.vietlife.customerservice.business.serviceCustomerCombo.entity.ServiceComboCustomerDetail
import vn.vietlife.customerservice.business.serviceCustomerCombo.repository.ServiceCustomerComboDetailRepository
import java.util.*

@Service
class ServiceCustomerComboDetailService(
    private val repository: ServiceCustomerComboDetailRepository
) {
    fun saveCustomerServiceCombo(list: List<ServiceComboCustomerDetail>): MutableList<ServiceComboCustomerDetail> {
        return repository.saveAll(list)
    }

    fun getByServiceCustomerComboId(
        serviceCustomerComboId: UUID,
        pageable: Pageable
    ): Page<ServiceCustomerComboDetailProjection> {
        return repository.findAllByServiceComboCustomerId(serviceCustomerComboId, pageable)
    }
}