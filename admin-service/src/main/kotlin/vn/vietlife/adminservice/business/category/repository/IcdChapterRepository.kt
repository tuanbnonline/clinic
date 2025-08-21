package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.IcdChapterDTO
import vn.vietlife.adminservice.business.category.entity.IcdChapter

interface IcdChapterRepository : ICategoryHasCodeRepository<IcdChapter> {

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.IcdChapterDTO(c)
        from IcdChapter c
        where (coalesce(:#{#searchModel.name},null) is null or lower(function('unaccent', c.name)) like concat('%',lower(function('unaccent', :#{#searchModel.name})),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(function('unaccent', c.code)) like concat('%',lower(function('unaccent', :#{#searchModel.code})),'%'))
        and c.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<IcdChapterDTO>

}