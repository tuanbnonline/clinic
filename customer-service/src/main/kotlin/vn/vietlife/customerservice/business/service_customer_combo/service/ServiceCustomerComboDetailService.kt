package vn.vietlife.customerservice.business.service_customer_combo.service

import org.springframework.stereotype.Service
import vn.vietlife.customerservice.business.service_customer_combo.repository.ServiceCustomerComboDetailRepository

@Service
class ServiceCustomerComboDetailService(
    private val repository: ServiceCustomerComboDetailRepository
) {
}