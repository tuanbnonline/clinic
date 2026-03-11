package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.request.SearchBusinessPartnerRequest
import vn.vietlife.adminservice.business.category.dto.response.BusinessPartnerResponse
import vn.vietlife.adminservice.business.category.entity.BusinessPartner
import java.util.*

interface BusinessPartnerRepository : JpaRepository<BusinessPartner, UUID> {
    fun findByIdAndIsDeleted(id: UUID, isDeleted: Boolean = false): BusinessPartner?

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.BusinessPartnerResponse(b,g,e)
        from BusinessPartner b
        left join Category g on b.groupPartner = g.id and g.isActive = true and g.isDeleted = false
        left join Employee e on b.employeeId = e.id and e.isActive = true and e.isDeleted = false
        where 1 = 1
        and (coalesce(:#{#search.name}) is null or lower(function('unaccent', b.name)) like concat('%',lower(function('unaccent',:#{#search.name})),'%'))  
        and (coalesce(:#{#search.code}) is null or lower(function('unaccent', b.code)) like concat('%',lower(function('unaccent',:#{#search.code})),'%'))
        and b.isDeleted = false 
    """
    )
    fun search(search: SearchBusinessPartnerRequest, pageable: Pageable): Page<BusinessPartnerResponse>

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.BusinessPartnerResponse(b,g,e)
        from BusinessPartner b
        left join Category g on b.groupPartner = g.id and g.isActive = true and g.isDeleted = false
        left join Employee e on b.employeeId = e.id and e.isActive = true and e.isDeleted = false
        where b.id = :id
    """,
    )
    fun getByIdDetail(id: UUID): BusinessPartnerResponse
}