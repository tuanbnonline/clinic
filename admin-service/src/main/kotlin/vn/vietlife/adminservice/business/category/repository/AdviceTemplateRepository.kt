package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.*
import vn.vietlife.adminservice.business.category.entity.AdviceTemplate

@Repository
interface AdviceTemplateRepository : ICategoryRepository<AdviceTemplate> {

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.AdviceTemplateSearchResponse(
            at, c
        )
        from AdviceTemplate at
            left join Category c on c.id = at.specialityId AND c.isActive = true and c.isDeleted = false 
        where (coalesce(:#{#searchModel.specialityId},null) is null or at.specialityId = :#{#searchModel.specialityId})
        and at.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<AdviceTemplateSearchResponse>

}