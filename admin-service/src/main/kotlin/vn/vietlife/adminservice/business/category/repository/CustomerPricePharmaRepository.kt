package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.adminservice.business.category.entity.CustomerPricePharma

interface CustomerPricePharmaRepository : JpaRepository<CustomerPricePharma, Long> {
    fun findByCustomerTypeAndIsDefault(customerType: Long, isDefault: Boolean): CustomerPricePharma?
    fun findByCustomerType(customerType: Long): List<CustomerPricePharma>
}