package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.ServicePriceDTO
import vn.vietlife.adminservice.business.category.entity.ServicePrice

@Repository
interface ServicePriceRepository : ICategoryRepository<ServicePrice> {

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.ServicePriceDTO(sp, s.fullName)
        from ServicePrice sp
            left join Site s on sp.siteId = s.id and s.isActive = true and s.isDeleted = false
        where (coalesce(:#{#searchModel.name},null) is null or lower(sp.name) like concat('%',lower(:#{#searchModel.name}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(sp.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        and sp.isDeleted = false
    """
    )
    override fun search(searchModel: SearchModel, pageable: Pageable): Page<ServicePriceDTO>
}