package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.EmployeePartnerSaleDTO
import vn.vietlife.adminservice.business.category.dto.response.EmployeePartnerSaleProjection
import vn.vietlife.adminservice.business.category.entity.EmployeePartnerSale
import java.util.*

@Repository
interface EmployeePartnerSaleRepository : ICategoryRepository<EmployeePartnerSale> {

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.EmployeePartnerSaleDTO(
            c,'partnerName',e.name,f.name
        ) 
        from EmployeePartnerSale c
            left join Employee e on e.id = c.employeeId and e.isActive = true and e.isDeleted = false
            left join Facility f on c.facilityId = f.id and f.isActive = true and f.isDeleted = false
        where c.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<EmployeePartnerSaleDTO>

    fun findByPartnerIdAndIsDeletedFalseOrderByStartDate(partnerId: UUID, pageable: Pageable): Page<EmployeePartnerSale>

    @Query(
        value = """
                SELECT DISTINCT ON (eps.partner_id)
                       eps.partner_id as partnerId,
                       eps.employee_id as employeeId,
                       eps.start_date as startDate,
                       eps.end_date as endDate,
                       eps.facility_id as facilityId,
                       eps.status,
                       eps.description,
                       eps.is_active as isActive,
                       eps.id
                FROM system.sys_employee_partner_sale eps
                WHERE eps.is_deleted = false
                  AND eps.is_active = true
                  AND eps.end_date is not null
                  AND eps.partner_id = :partnerId
                ORDER BY eps.partner_id, eps.end_date DESC
    """, nativeQuery = true
    )
    fun getEmployeePartnerSaleByEmployeeId(
        partnerId: UUID,
        pageable: Pageable
    ): Page<EmployeePartnerSaleProjection>
}