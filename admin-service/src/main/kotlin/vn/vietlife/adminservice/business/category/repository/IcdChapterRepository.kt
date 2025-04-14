package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.IcdChapterDTO
import vn.vietlife.adminservice.business.category.entity.IcdChapter

interface IcdChapterRepository : ICategoryRepository<IcdChapter> {

    @Query(
        """
        select c from IcdChapter c
    """
    )
    override fun search(searchModel: SearchModel, pageable: Pageable): Page<IcdChapterDTO>

}