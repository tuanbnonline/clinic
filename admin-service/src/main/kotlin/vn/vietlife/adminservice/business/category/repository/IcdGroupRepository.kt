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
        select new vn.vietlife.adminservice.business.category.dto.response.IcdGroupDTO(c,ic)
        from IcdGroup c
            left join IcdChapter ic on c.icdChapterId = ic.id and ic.isActive = true and ic.isDeleted = false
        where (coalesce(:#{#searchModel.name},null) is null or lower(function('unaccent', c.name)) like concat('%',lower(function('unaccent', :#{#searchModel.name})),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(function('unaccent', c.code)) like concat('%',lower(function('unaccent', :#{#searchModel.code})),'%'))
        and c.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<IcdGroupDTO>

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.IcdGroupDTO(c,ic)
        from IcdGroup c
            left join IcdChapter ic on c.icdChapterId = ic.id and ic.isActive = true and ic.isDeleted = false
        where (coalesce(:#{#search.name},null) is null or lower(c.name) like concat('%',lower(:#{#search.name}),'%') )
        and (coalesce(:#{#search.code},null) is null or c.code = :#{#search.code})
        and c.isDeleted = false and c.isActive = true
    """
    )
    fun search(search: SearchIcdGroupRequestDTO, pageable: Pageable): Page<IcdGroupDTO>

}