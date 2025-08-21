package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.PharmaGroupResponse
import vn.vietlife.adminservice.business.category.entity.PharmaGroup

interface PharmaGroupRepository : ICategoryHasCodeRepository<PharmaGroup> {

    @Query(
        """
        SELECT c FROM PharmaGroup c
        WHERE (COALESCE(:#{#searchModel.code}, NULL) IS NULL OR CAST(FUNCTION('unaccent', c.name) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#searchModel.name}, '%')))
        AND (COALESCE(:#{#searchModel.code}, NULL) IS NULL OR CAST(FUNCTION('unaccent', c.code) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#searchModel.code}, '%')))
        AND c.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<PharmaGroup>

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.PharmaGroupResponse(
            c,pt)
        FROM PharmaGroup c
            LEFT JOIN PharmaType pt ON c.pharmaTypeId = pt.id AND pt.isDeleted = false AND c.isActive = true
        WHERE c.isDeleted = false AND c.isActive = true
    """
    )
    fun findAllDetails(): List<PharmaGroupResponse>

    @Query(
        """
        SELECT pg 
        FROM PharmaGroup pg
        WHERE pg.isDeleted = false 
        AND (COALESCE(:#{#searchModel.isActive}, NULL) IS NULL OR pg.isActive = :#{#searchModel.isActive})
        AND (COALESCE(:#{#searchModel.code}, NULL) IS NULL OR CAST(FUNCTION('unaccent', pg.code) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#searchModel.code}, '%')))
        AND (COALESCE(:#{#searchModel.name}, NULL) IS NULL OR CAST(FUNCTION('unaccent', pg.name) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#searchModel.name}, '%')))
    """
    )
    fun search(
        searchModel: SearchModel,
        pageable: Pageable
    ): Page<PharmaGroup>

}