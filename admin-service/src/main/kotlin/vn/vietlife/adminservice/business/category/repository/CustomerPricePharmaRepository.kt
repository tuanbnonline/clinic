package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.response.CustomerPricePharmaMoreInfoResponse
import vn.vietlife.adminservice.business.category.entity.CustomerPricePharma
import java.util.*

interface CustomerPricePharmaRepository : JpaRepository<CustomerPricePharma, UUID> {


    fun findByCustomerTypeAndIsDefault(customerType: UUID, isDefault: Boolean): CustomerPricePharma?

    @Query(
        """
        SELECT cpp
        FROM CustomerPricePharma cpp
        WHERE (COALESCE(:customerType,null) IS NULL OR cpp.customerType = :customerType)
    """
    )
    fun findByCustomerType(customerType: UUID?): List<CustomerPricePharma>

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.CustomerPricePharmaMoreInfoResponse(cpp,priceType.name)
        FROM CustomerPricePharma cpp
            LEFT JOIN Category priceType ON cpp.priceType = priceType.id AND priceType.isActive = true AND priceType.isDeleted = false
        WHERE (COALESCE(:customerType,null) IS NULL OR cpp.customerType = :customerType)
    """
    )
    fun findByCustomerTypeMoreInfo(customerType: UUID?): List<CustomerPricePharmaMoreInfoResponse>
}