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
        SELECT cps
        FROM CustomerPriceService cps
        WHERE (COALESCE(:customerType,null) IS NULL OR cps.customerType = :customerType)
    """
    )
    fun findByCustomerType(customerType: UUID?): List<CustomerPriceService>

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.CustomerPriceServiceMoreInfoResponse(cps,priceType.name)
        FROM CustomerPriceService cps
            LEFT JOIN Category priceType ON cps.priceType = priceType.id AND priceType.isActive = true AND priceType.isDeleted = false
        WHERE (COALESCE(:customerType,null) IS NULL OR cps.customerType = :customerType)
    """
    )
    fun findByCustomerTypeMoreInfo(customerType: UUID?): List<CustomerPriceServiceMoreInfoResponse>

}