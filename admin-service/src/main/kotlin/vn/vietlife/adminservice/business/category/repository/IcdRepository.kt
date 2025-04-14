package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.IcdDTO
import vn.vietlife.adminservice.business.category.entity.Icd

interface IcdRepository : ICategoryRepository<Icd> {

    @Query(
        """
        select c from Icd c
    """
    )
    override fun search(searchModel: SearchModel, pageable: Pageable): Page<IcdDTO>

}