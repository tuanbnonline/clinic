package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.response.CustomerPriceServiceMoreInfoResponse
import vn.vietlife.adminservice.business.category.entity.CustomerPriceService

interface CustomerPriceServiceRepository : JpaRepository<CustomerPriceService, Long> {
    fun findByCustomerTypeAndIsDefault(customerType: Long, isDefault: Boolean): CustomerPriceService?

    @Query(
        """
        select cps
        from CustomerPriceService cps
        where (coalesce(:customerType,null) is null or cps.customerType = :customerType)
    """
    )
    fun findByCustomerType(customerType: Long?): List<CustomerPriceService>

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.CustomerPriceServiceMoreInfoResponse(cps,priceType.name)
        from CustomerPriceService cps
            left join Category priceType on cps.priceType = priceType.id and priceType.isActive = true and priceType.isDeleted = false
        where (coalesce(:customerType,null) is null or cps.customerType = :customerType)
    """
    )
    fun findByCustomerTypeMoreInfo(customerType: Long?): List<CustomerPriceServiceMoreInfoResponse>

}