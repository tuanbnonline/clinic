package vn.vietlife.pharmaservice.business.pharma.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchPharmaResource
import vn.vietlife.pharmaservice.business.pharma.dto.response.PharmaResourceDTO
import vn.vietlife.pharmaservice.business.pharma.entity.PharmaResource
import java.util.*

interface PharmaResourceRepository : JpaRepository<PharmaResource, UUID> {


    @Query(
        """
        select new vn.vietlife.pharmaservice.business.pharma.dto.response.PharmaResourceDTO(sdd)
        from PharmaResource sdd
        where (coalesce(:#{#search.keyword},null) is null or function('unaccent', sdd.name) ilike concat('%',lower(function('unaccent', :#{#search.keyword})),'%' )  )
        and sdd.isActive = true and sdd.isDeleted = false
    """
    )
    fun search(search: SearchPharmaResource, pageable: Pageable): Page<PharmaResourceDTO>

}