package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.ServicePriceHistoryDTO
import vn.vietlife.adminservice.business.category.entity.ServicePriceHistory

@Repository
interface ServicePriceHistoryRepository : ICategoryRepository<ServicePriceHistory> {

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.ServicePriceHistoryDTO(
            c,'csp',s.name,'typePriceName',si.fullName
        ) 
        from ServicePriceHistory c
            left join Service s on c.serviceId = s.id and s.isActive = true and s.isDeleted = false
            left join Site si on si.id = c.siteId and si.isActive = true and si.isDeleted = false
    """
    )
    override fun search(searchModel: SearchModel, pageable: Pageable): Page<ServicePriceHistoryDTO>
}