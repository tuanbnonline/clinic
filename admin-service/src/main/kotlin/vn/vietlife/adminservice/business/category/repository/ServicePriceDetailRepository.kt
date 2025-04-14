package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.ServicePriceDetailDTO
import vn.vietlife.adminservice.business.category.entity.ServicePriceDetail

@Repository
interface ServicePriceDetailRepository : ICategoryRepository<ServicePriceDetail> {

    @Query(
        """
        select c from ServicePriceDetail c
    """
    )
    override fun search(searchModel: SearchModel, pageable: Pageable): Page<ServicePriceDetailDTO>
}