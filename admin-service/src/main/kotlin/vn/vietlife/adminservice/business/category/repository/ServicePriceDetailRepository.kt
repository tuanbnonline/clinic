package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.request.SearchServicePriceDetailRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.ServicePriceDetailFullDTO
import vn.vietlife.adminservice.business.category.entity.ServicePriceDetail

@Repository
interface ServicePriceDetailRepository : JpaRepository<ServicePriceDetail, String> {

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.ServicePriceDetailFullDTO(
            c,'csp',s.name,'typePriceName',si.fullName
        )
        from ServicePriceDetail c
            left join Service s on c.serviceId = s.id and s.isActive = true and s.isDeleted = false
            left join Site si on si.id = c.siteId and si.isActive = true and si.isDeleted = false
    """
    )
    fun search(searchModel: SearchServicePriceDetailRequestDTO, pageable: Pageable): Page<ServicePriceDetailFullDTO>
}