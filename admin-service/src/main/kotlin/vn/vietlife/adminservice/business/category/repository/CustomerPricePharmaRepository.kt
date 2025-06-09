package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.response.CustomerPricePharmaMoreInfoResponse
import vn.vietlife.adminservice.business.category.entity.CustomerPricePharma

interface CustomerPricePharmaRepository : JpaRepository<CustomerPricePharma, Long> {


    fun findByCustomerTypeAndIsDefault(customerType: Long, isDefault: Boolean): CustomerPricePharma?

    @Query(
        """
        select cpp
        from CustomerPricePharma cpp
        where (coalesce(:customerType,null) is null or cpp.customerType = :customerType)
    """
    )
    fun findByCustomerType(customerType: Long?): List<CustomerPricePharma>

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.CustomerPricePharmaMoreInfoResponse(cpp,priceType.name)
        from CustomerPricePharma cpp
            left join Category priceType on cpp.priceType = priceType.id and priceType.isActive = true and priceType.isDeleted = false
        where (coalesce(:customerType,null) is null or cpp.customerType = :customerType)
    """
    )
    fun findByCustomerTypeMoreInfo(customerType: Long?): List<CustomerPricePharmaMoreInfoResponse>
}