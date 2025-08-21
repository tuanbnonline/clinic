package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.request.SearchIcdRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.IcdCategoryDTO
import vn.vietlife.adminservice.business.category.dto.response.IcdDTO
import vn.vietlife.adminservice.business.category.entity.Icd

interface IcdRepository : ICategoryHasCodeRepository<Icd> {

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.IcdDTO(c,ig.name,ig.code)
        FROM Icd c
            LEFT JOIN IcdGroup ig ON c.icdGroupId = ig.id AND ig.isDeleted = false AND ig.isActive = true
        WHERE (COALESCE(:#{#searchModel.name}, NULL) IS NULL OR CAST(FUNCTION('unaccent', c.name) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#searchModel.name}, '%')))
        AND (COALESCE(:#{#searchModel.code}, NULL) IS NULL OR CAST(FUNCTION('unaccent', c.code) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#searchModel.code}, '%')))
        AND c.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<IcdDTO>

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.IcdDTO(c,ig.name,ig.code)
        FROM Icd c
            JOIN IcdGroup ig ON c.icdGroupId = ig.id AND ig.isDeleted = false AND ig.isActive = true   
                AND ( coalesce(:#{#search.groupIcd}, NULL) IS NULL OR ig.id = :#{#search.groupIcd})
        WHERE (COALESCE(:#{#search.keyword}, NULL) IS NULL OR CAST(FUNCTION('unaccent', c.name) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#search.keyword}, '%')))
        AND (COALESCE(:#{#search.code}, NULL) IS NULL OR c.code = :#{#search.code})
        AND (COALESCE(:#{#search.name}, NULL) IS NULL OR CAST(FUNCTION('unaccent', c.name) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#search.name}, '%')))
        AND c.isDeleted = false AND c.isActive = true
    """
    )
    fun search(search: SearchIcdRequestDTO, pageable: Pageable): Page<IcdDTO>

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.IcdCategoryDTO(c) 
        FROM Icd c
        WHERE (FUNCTION('unaccent', c.code) ILIKE FUNCTION('unaccent', :keyword)) OR CAST(FUNCTION('unaccent', c.name) AS STRING) ILIKE FUNCTION('unaccent', :keyword)) OR CAST(FUNCTION('unaccent', c.nameEn) AS STRING) ILIKE FUNCTION('unaccent', :keyword))) 
            AND c.isDeleted = false AND c.isActive = true 
        ORDER BY c.orderNum
    """
    )
    fun findActive(keyword: String): List<IcdCategoryDTO>

}