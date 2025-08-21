package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.response.CustomerPriceServiceMoreInfoResponse
import vn.vietlife.adminservice.business.category.entity.CustomerPriceService
import java.util.*

interface CustomerPriceServiceRepository : JpaRepository<CustomerPriceService, UUID> {
    fun findByCustomerTypeAndIsDefault(customerType: UUID, isDefault: Boolean): CustomerPriceService?

    @Query(
        """
        select cps
        from CustomerPriceService cps
        where (coalesce(:customerType,null) is null or cps.customerType = :customerType)
    """
    )
    fun findByCustomerType(customerType: UUID?): List<CustomerPriceService>

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.CustomerPriceServiceMoreInfoResponse(cps,priceType.name)
        from CustomerPriceService cps
            left join Category priceType on cps.priceType = priceType.id and priceType.isActive = true and priceType.isDeleted = false
        where (coalesce(:customerType,null) is null or cps.customerType = :customerType)
    """
    )
    fun findByCustomerTypeMoreInfo(customerType: UUID?): List<CustomerPriceServiceMoreInfoResponse>

}