package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.request.SearchSupplierRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.SupplierDTO
import vn.vietlife.adminservice.business.category.entity.Supplier
import java.util.*

interface SupplierRepository : JpaRepository<Supplier, UUID> {

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.SupplierDTO(s)
        FROM Supplier s
        WHERE (COALESCE(:#{#searchModel.keyword}, NULL) IS NULL 
            OR CAST(FUNCTION('unaccent', s.name) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#searchModel.keyword}, '%'))) 
            OR CAST(FUNCTION('unaccent', s.code) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#searchModel.keyword}, '%')))
            )
        AND (COALESCE(:#{#searchModel.orgName}, NULL) IS NULL OR CAST(FUNCTION('unaccent', s.orgFullAddress) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#searchModel.orgName}, '%')))
        AND s.isDeleted = false
    """
    )
    fun search(searchModel: SearchSupplierRequestDTO, pageable: Pageable): Page<SupplierDTO>


}