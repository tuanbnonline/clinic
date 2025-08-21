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
        SELECT new vn.vietlife.pharmaservice.business.pharma.dto.response.PharmaResourceDTO(sdd)
        FROM PharmaResource sdd
        WHERE (COALESCE(:#{#search.keyword}, NULL) IS NULL 
            OR CAST(FUNCTION('unaccent', sdd.name) AS STRING) ILIKE CONCAT('%', CAST(FUNCTION('unaccent', :#{#search.keyword}) AS STRING), '%'))
        AND sdd.isActive = true AND sdd.isDeleted = false
    """
    )
    fun search(search: SearchPharmaResource, pageable: Pageable): Page<PharmaResourceDTO>

}