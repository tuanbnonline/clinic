package vn.vietlife.customerservice.business.serviceCustomerCombo.service

import org.springframework.stereotype.Service
import vn.vietlife.customerservice.business.serviceCustomerCombo.entity.ServiceCustomerComboDetail
import vn.vietlife.customerservice.business.serviceCustomerCombo.repository.ServiceCustomerComboDetailRepository

@Service
class ServiceCustomerComboDetailService(
    private val repository: ServiceCustomerComboDetailRepository
) {
    fun saveCustomerServiceCombo(list: List<ServiceCustomerComboDetail>): MutableList<ServiceCustomerComboDetail> {
        return repository.saveAll(list)
    }
}