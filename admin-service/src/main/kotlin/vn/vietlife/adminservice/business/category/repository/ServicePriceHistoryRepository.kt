package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.request.SearchServicePriceDetailRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.ServicePriceHistoryDTO
import vn.vietlife.adminservice.business.category.dto.response.ServicePriceHistoryFullDTO
import vn.vietlife.adminservice.business.category.dto.response.ServicePriceHistoryProjection
import vn.vietlife.adminservice.business.category.entity.ServicePriceHistory
import java.util.*

@Repository
interface ServicePriceHistoryRepository : JpaRepository<ServicePriceHistory, UUID> {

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

    //TODO: Thịnh chuyển gc.code = 'PRICE_TYPE' => lấy theo param truyền vào
    @Query(
        """
        select sph.id as id,
           sph.csp_id as cspId,
           'cspName' as cspName,
           sv.id as serviceId,
           sv.code as serviceCode,
           sv.name as serviceName,
           unit.name as unitName,
           priceType.id as typePriceId,
           priceType.name as typePriceName,
           sph.price as price
        from system.sys_service sv
        join system.sys_service_group sg 
            on sv.service_group_id = sg.id 
            and sg.is_deleted = false 
            and sg.is_active = true 
            and (coalesce(:#{#searchModel.serviceGroupId},null) is null or sg.id = :#{#searchModel.serviceGroupId})
        join system.sys_category priceType on true
        join system.sys_group_category gc on priceType.group_id = gc.id and gc.code = 'PRICE_TYPE'
        left join sys_service_price_history sph 
            on sph.service_id = sv.id 
            and sph.type_price_id = priceType.id
            and (coalesce(:#{#searchModel.cspId},null) is null or sph.csp_id = :#{#searchModel.cspId})
        left join system.sys_category unit on sv.unit = unit.id and unit.is_active = true and unit.is_deleted = false
    """, nativeQuery = true
    )
    fun searchFull(
        searchModel: SearchServicePriceDetailRequestDTO,
        pageable: Pageable
    ): Page<ServicePriceHistoryFullDTO>

    @Query(
        """
        select sph.id         as id,
       ssp.id         as cspId,
       'cspName'      as cspName,
       sv.id          as serviceId,
       sv.code        as serviceCode,
       sv.name        as serviceName,
       unit.name      as unitName,
       priceType.id   as typePriceId,
       priceType.name as typePriceName,
       sph.price      as price,
       sspd.price      as currPrice
        from system.sys_service sv
             left join system.sys_service_group sg
                       on sv.service_group_id = sg.id
                           and sg.is_deleted = false
                           and sg.is_active = true
             join system.sys_category priceType on true
             join system.sys_service_price ssp on ssp.price_type = priceType.id and ssp.id = :#{#searchModel.cspId}
             left join system.sys_service_price_history sph
                       on sph.service_id = sv.id
                       and sph.type_price_id = priceType.id
                       and sph.csp_id = ssp.id
             left join system.sys_service_price_detail sspd
                       on sspd.service_id = sv.id and sspd.type_price_id = priceType.id and sspd.site_id = ssp.site_id
             left join system.sys_category unit on sv.unit = unit.id and unit.is_active = true and unit.is_deleted = false
        where (coalesce(:#{#searchModel.serviceGroupId}, null) is null or sg.id = :#{#searchModel.serviceGroupId})
    """, nativeQuery = true
    )
    fun searchFullV2(
        searchModel: SearchServicePriceDetailRequestDTO,
        pageable: Pageable
    ): Page<ServicePriceHistoryProjection>


}