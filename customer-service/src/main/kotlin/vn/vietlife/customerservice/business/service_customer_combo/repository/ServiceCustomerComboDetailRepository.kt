package vn.vietlife.customerservice.business.service_customer_combo.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.customerservice.business.service_customer_combo.entity.ServiceCustomerComboDetail

interface ServiceCustomerComboDetailRepository : JpaRepository<ServiceCustomerComboDetail, Long> {
}