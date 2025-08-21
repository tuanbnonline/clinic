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
        SELECT new vn.vietlife.adminservice.business.category.dto.response.ServicePriceHistoryDTO(
            c,sp.name,s.name,c1.name,si.fullName
        ) 
        FROM ServicePriceHistory c
            LEFT JOIN Service s ON c.serviceId = s.id AND s.isActive = true AND s.isDeleted = false
            LEFT JOIN Site si ON si.id = c.siteId AND si.isActive = true AND si.isDeleted = false
            LEFT JOIN ServicePrice sp ON c.cspId = sp.id AND sp.isActive = true AND sp.isDeleted = false
            LEFT JOIN Category c1 ON c1.id = c.typePriceId AND c1.isActive = true AND c1.isDeleted = false
    """
    )
    fun search(searchModel: SearchModel, pageable: Pageable): Page<ServicePriceHistoryDTO>

    //TODO: Thịnh chuyển gc.code = 'PRICE_TYPE' => lấy theo param truyền vào
    @Query(
        """
        SELECT sph.id AS id,
           sph.csp_id AS cspId,
           'cspName' AS cspName,
           sv.id AS serviceId,
           sv.code AS serviceCode,
           sv.name AS serviceName,
           unit.name AS unitName,
           priceType.id AS typePriceId,
           priceType.name AS typePriceName,
           sph.price AS price
        FROM system.sys_service sv
        JOIN system.sys_service_group sg 
            ON sv.service_group_id = sg.id 
            AND sg.is_deleted = false 
            AND sg.is_active = true 
            AND (COALESCE(:#{#searchModel.serviceGroupId}, NULL) IS NULL OR sg.id = :#{#searchModel.serviceGroupId})
        JOIN system.sys_category priceType ON true
        JOIN system.sys_group_category gc ON priceType.group_id = gc.id AND gc.code = 'PRICE_TYPE'
        LEFT JOIN sys_service_price_history sph 
            ON sph.service_id = sv.id 
            AND sph.type_price_id = priceType.id
            AND (COALESCE(:#{#searchModel.cspId}, NULL) IS NULL OR sph.csp_id = :#{#searchModel.cspId})
        LEFT JOIN system.sys_category unit ON sv.unit = unit.id AND unit.is_active = true AND unit.is_deleted = false
    """, nativeQuery = true
    )
    fun searchFull(
        searchModel: SearchServicePriceDetailRequestDTO,
        pageable: Pageable
    ): Page<ServicePriceHistoryFullDTO>

    @Query(
        """
        SELECT sph.id         as id,
       ssp.id         as cspId,
       'cspName'      as cspName,
       sv.id          as serviceId,
       sv.code        as serviceCode,
       sv.name        as serviceName,
       unit.name      as unitName,
       priceType.id   as typePriceId,
       priceType.name AS typePriceName,
       sph.price      as price,
       sspd.price      as currPrice
        FROM system.sys_service sv
             LEFT JOIN system.sys_service_group sg
                       ON sv.service_group_id = sg.id
                           AND sg.is_deleted = false
                           AND sg.is_active = true
             JOIN system.sys_category priceType ON true
             JOIN system.sys_service_price ssp ON ssp.price_type = priceType.id AND ssp.id = :#{#searchModel.cspId}
             LEFT JOIN system.sys_service_price_history sph
                       ON sph.service_id = sv.id
                       AND sph.type_price_id = priceType.id
                       AND sph.csp_id = ssp.id
             LEFT JOIN system.sys_service_price_detail sspd
                       ON sspd.service_id = sv.id AND sspd.type_price_id = priceType.id AND sspd.site_id = ssp.site_id
             LEFT JOIN system.sys_category unit ON sv.unit = unit.id AND unit.is_active = true AND unit.is_deleted = false
        WHERE (COALESCE(:#{#searchModel.serviceGroupId}, NULL) IS NULL OR sg.id = :#{#searchModel.serviceGroupId})
    """, nativeQuery = true
    )
    fun searchFullV2(
        searchModel: SearchServicePriceDetailRequestDTO,
        pageable: Pageable
    ): Page<ServicePriceHistoryProjection>


}