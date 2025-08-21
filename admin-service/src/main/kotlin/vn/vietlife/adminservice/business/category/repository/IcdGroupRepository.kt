package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.request.SearchIcdGroupRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.IcdGroupDTO
import vn.vietlife.adminservice.business.category.entity.IcdGroup

interface IcdGroupRepository : ICategoryHasCodeRepository<IcdGroup> {

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.IcdGroupDTO(c,ic)
        FROM IcdGroup c
            LEFT JOIN IcdChapter ic ON c.icdChapterId = ic.id AND ic.isActive = true AND ic.isDeleted = false
        WHERE (COALESCE(:#{#searchModel.name}, NULL) IS NULL OR CAST(FUNCTION('unaccent', c.name) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#searchModel.name}, '%')))
        AND (COALESCE(:#{#searchModel.code}, NULL) IS NULL OR CAST(FUNCTION('unaccent', c.code) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#searchModel.code}, '%')))
        AND c.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<IcdGroupDTO>

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.IcdGroupDTO(c,ic)
        FROM IcdGroup c
            LEFT JOIN IcdChapter ic ON c.icdChapterId = ic.id AND ic.isActive = true AND ic.isDeleted = false
        WHERE (COALESCE(:#{#search.name}, NULL) IS NULL OR LOWER(c.name) ILIKE LOWER(CONCAT('%', :#{#search.name}, '%')))
        AND (COALESCE(:#{#search.code}, NULL) IS NULL OR c.code = :#{#search.code})
        AND c.isDeleted = false AND c.isActive = true
    """
    )
    fun search(search: SearchIcdGroupRequestDTO, pageable: Pageable): Page<IcdGroupDTO>

}