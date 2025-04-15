package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.ServicePriceHistoryDTO
import vn.vietlife.adminservice.business.category.entity.ServicePriceHistory

@Repository
interface ServicePriceHistoryRepository : JpaRepository<ServicePriceHistory, String> {

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.ServicePriceHistoryDTO(
            c,sp.name,s.name,c1.name,si.fullName
        ) 
        from ServicePriceHistory c
            left join Service s on c.serviceId = s.id and s.isActive = true and s.isDeleted = false
            left join Site si on si.id = c.siteId and si.isActive = true and si.isDeleted = false
            left join ServicePrice sp on c.cspId = sp.id and sp.isActive = true and sp.isDeleted = false
            left join Category c1 on c1.id = c.typePriceId and c1.isActive = true and c1.isDeleted = false
    """
    )
    fun search(searchModel: SearchModel, pageable: Pageable): Page<ServicePriceHistoryDTO>
}