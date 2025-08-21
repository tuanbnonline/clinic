package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.EmployeePartnerSaleDTO
import vn.vietlife.adminservice.business.category.entity.EmployeePartnerSale
import java.util.*

@Repository
interface EmployeePartnerSaleRepository : ICategoryRepository<EmployeePartnerSale> {

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.EmployeePartnerSaleDTO(
            c,'partnerName',e.name,f.name
        ) 
        FROM EmployeePartnerSale c
            LEFT JOIN Employee e ON e.id = c.employeeId AND e.isActive = true AND e.isDeleted = false
            LEFT JOIN Facility f ON c.facilityId = f.id AND f.isActive = true AND f.isDeleted = false
        WHERE c.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<EmployeePartnerSaleDTO>

    fun findByPartnerIdAndIsDeletedFalseOrderByStartDate(partnerId: UUID, pageable: Pageable): Page<EmployeePartnerSale>
}