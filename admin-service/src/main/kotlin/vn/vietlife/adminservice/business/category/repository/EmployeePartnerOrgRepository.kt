package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.request.PartnerOrgSearchRequest
import vn.vietlife.adminservice.business.category.dto.response.EmployeePartnerOrgDTO
import vn.vietlife.adminservice.business.category.dto.response.EmployeePartnerOrgProjection
import vn.vietlife.adminservice.business.category.entity.EmployeePartnerOrg
import java.util.*

@Repository
interface EmployeePartnerOrgRepository : ICategoryRepository<EmployeePartnerOrg> {

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.EmployeePartnerOrgDTO(
            c,'partnerName','orgName','specName'
        )
        from EmployeePartnerOrg c
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<EmployeePartnerOrgDTO>

    fun findByPartnerIdAndIsDeletedFalseOrderByStartDate(partnerId: UUID, pageable: Pageable): Page<EmployeePartnerOrg>

    @Query(
        """
            select employee_org.id, 
                    employee_org.partner_id partnerId,
                    sys_facility.name hospitalName, 
                    category_province.name provinceName
                from system.sys_employee_partner_org employee_org
                     left join system.sys_facility on sys_facility.id = employee_org.org_id
                               and sys_facility.is_deleted = false and sys_facility.is_active = true
                     left join system.sys_category category_province on category_province.id = sys_facility.province_id
                               and category_province.is_deleted = false and category_province.is_active = true
                where employee_org.is_deleted = false and employee_org.is_active = true
               and employee_org.partner_id in (:#{#request.partnerIds})
              and (
                    nullif(trim(:#{#request.hospitalName}), '') is null
                    or unaccent(sys_facility.name)
                        ilike concat('%', unaccent(trim(:#{#request.hospitalName})), '%')
                  )
        """,
            nativeQuery = true
    )
    fun getEmployeePartnerOrgList(
        request: PartnerOrgSearchRequest,
        pageable: Pageable
    ): Page<EmployeePartnerOrgProjection>
}