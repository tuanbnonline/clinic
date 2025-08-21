package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.SiteDTO
import vn.vietlife.adminservice.business.category.entity.Site
import java.util.*


@Repository
interface SiteRepository : ICategoryHasCodeRepository<Site> {

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.SiteDTO(
            c,c1.name,c2.name
        ) 
        FROM Site c
            LEFT JOIN Category c1 ON c.siteTypeId = c1.id AND c1.isDeleted = false AND c1.isActive = true
            LEFT JOIN Category c2 ON c.areaId = c2.id AND c2.isDeleted = false AND c2.isActive = true
        WHERE (COALESCE(:#{#searchModel.name}, NULL) IS NULL OR LOWER(c.name) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#searchModel.name}, '%')))
        AND (COALESCE(:#{#searchModel.code}, NULL) IS NULL OR LOWER(c.code) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#searchModel.code}, '%')))
        AND c.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<SiteDTO>

    fun findByIdAndIsDeletedFalseAndIsActiveTrue(siteId: UUID): Site?
}
