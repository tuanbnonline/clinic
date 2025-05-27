package vn.vietlife.customerservice.business.serviceCustomerCombo.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.customerservice.business.serviceCustomerCombo.entity.ServiceCustomerComboDetail

interface ServiceCustomerComboDetailRepository : JpaRepository<ServiceCustomerComboDetail, Long> {
}