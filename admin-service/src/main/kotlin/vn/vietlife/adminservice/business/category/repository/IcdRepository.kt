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
        select new vn.vietlife.adminservice.business.category.dto.response.IcdDTO(c,ig.name,ig.code)
        from Icd c
            left join IcdGroup ig on c.icdGroupId = ig.id and ig.isDeleted = false and ig.isActive = true
        where (coalesce(:#{#searchModel.name},null) is null or lower(function('unaccent', c.name)) like concat('%',lower(function('unaccent', :#{#searchModel.name})),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(function('unaccent', c.code)) like concat('%',lower(function('unaccent', :#{#searchModel.code})),'%'))
        and c.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<IcdDTO>

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.IcdDTO(c,ig.name,ig.code)
        from Icd c
            join IcdGroup ig on c.icdGroupId = ig.id and ig.isDeleted = false and ig.isActive = true   
                and ( coalesce(:#{#search.groupIcd},null) is null or ig.id = :#{#search.groupIcd})
        where (coalesce(:#{#search.keyword},null) is null or lower(function('unaccent', c.name)) like concat('%',lower(function('unaccent', :#{#search.keyword})),'%'))
        and (coalesce(:#{#search.code},null) is null or c.code =:#{#search.code})
        and (coalesce(:#{#search.name},null) is null or lower(function('unaccent', c.name)) like concat('%',lower(function('unaccent', :#{#search.name})),'%'))
        and c.isDeleted = false and c.isActive = true
    """
    )
    fun search(search: SearchIcdRequestDTO, pageable: Pageable): Page<IcdDTO>

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.IcdCategoryDTO(c) 
        FROM Icd c
        WHERE (lower(function('unaccent', c.code)) LIKE lower(function('unaccent', :keyword)) OR lower(function('unaccent', c.name)) LIKE lower(function('unaccent', :keyword)) OR lower(function('unaccent', c.nameEn)) LIKE lower(function('unaccent', :keyword))) 
            AND c.isDeleted = false AND c.isActive = true 
        ORDER BY c.orderNum
    """
    )
    fun findActive(keyword: String): List<IcdCategoryDTO>

}