package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.adminservice.business.category.entity.CustomerPriceService

interface CustomerPriceServiceRepository : JpaRepository<CustomerPriceService, Long> {
    fun findByCustomerTypeAndIsDefault(customerType: Long, isDefault: Boolean): CustomerPriceService?
    fun findByCustomerType(customerType: Long): List<CustomerPriceService>
}