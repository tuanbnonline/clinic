package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.IcdGroupDTO
import vn.vietlife.adminservice.business.category.entity.IcdGroup

interface IcdGroupRepository : ICategoryRepository<IcdGroup> {

    @Query(
        """
        select c from IcdGroup c
    """
    )
    override fun search(searchModel: SearchModel, pageable: Pageable): Page<IcdGroupDTO>

}