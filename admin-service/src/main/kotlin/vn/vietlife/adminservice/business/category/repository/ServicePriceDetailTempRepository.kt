package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.request.SearchServicePriceDetailRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.ServicePriceDetailDTO
import vn.vietlife.adminservice.business.category.dto.response.ServicePriceDetailTempFullDTO
import vn.vietlife.adminservice.business.category.dto.response.ServicePriceDetailTempFullProjection
import vn.vietlife.adminservice.business.category.entity.ServicePriceDetailTemp
import java.util.*

@Repository
interface ServicePriceDetailTempRepository : JpaRepository<ServicePriceDetailTemp, UUID> {

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.ServicePriceDetailDTO(
            c,'csp',s.name,'typePriceName',si.fullName
        )
        FROM ServicePriceDetail c
            LEFT JOIN Service s ON c.serviceId = s.id AND s.isActive = true AND s.isDeleted = false
            LEFT JOIN Site si ON si.id = c.siteId AND si.isActive = true AND si.isDeleted = false
    """
    )
    fun search(searchModel: SearchServicePriceDetailRequestDTO, pageable: Pageable): Page<ServicePriceDetailDTO>

    //TODO: Thịnh chuyển gc.code = 'PRICE_TYPE' => lấy theo param truyền vào
    @Query(
        """
        SELECT spd.id AS id,
           spd.csp_id AS cspId,
           'cspName' AS cspName,
           sv.id AS serviceId,
           sv.code AS serviceCode,
           sv.name AS serviceName,
           unit.name AS unitName,
           priceType.id AS typePriceId,
           priceType.name AS typePriceName,
           spd.price AS price,
           spdt.price AS newPrice
        FROM system.sys_service sv
        JOIN system.sys_service_group sg 
            ON sv.service_group_id = sg.id 
            AND sg.is_deleted = false 
            AND sg.is_active = true 
            AND (COALESCE(:#{#searchModel.serviceGroupId}, NULL) IS NULL OR sg.id = :#{#searchModel.serviceGroupId})
        JOIN system.sys_category priceType ON true
        JOIN system.sys_group_category gc ON priceType.group_id = gc.id AND gc.code = 'PRICE_TYPE'
        LEFT JOIN system.sys_service_price_detail spd 
            ON spd.service_id = sv.id 
            AND spd.type_price_id = priceType.id 
        LEFT JOIN system.sys_service_price_detail_temp spdt
            ON spdt.service_id = sv.id 
            AND spdt.type_price_id = priceType.id 
            AND (COALESCE(:#{#searchModel.cspId}, NULL) IS NULL OR spdt.csp_id = :#{#searchModel.cspId})
        LEFT JOIN system.sys_category unit ON sv.unit = unit.id AND unit.is_active = true AND unit.is_deleted = false
        """, nativeQuery = true
    )
    fun searchFull(
        searchModel: SearchServicePriceDetailRequestDTO,
        pageable: Pageable
    ): Page<ServicePriceDetailTempFullDTO>

    @Query(
        """
        SELECT sspd.id AS id,
           ssp.id AS cspId,
           'cspName' AS cspName,
           sv.id AS serviceId,
           sv.code AS serviceCode,
           sv.name AS serviceName,
           unit.name AS unitName,
           priceType.id AS typePriceId,
           priceType.name AS typePriceName,
           sspd.price AS price,
           sspdt.price AS newPrice
        FROM system.sys_service sv
                 LEFT JOIN system.sys_service_group sg
                           ON sv.service_group_id = sg.id
                               AND sg.is_deleted = false
                               AND sg.is_active = true
                 JOIN system.sys_category priceType ON true
                 JOIN system.sys_service_price ssp ON ssp.price_type = priceType.id AND ssp.id = :#{#searchModel.cspId}
                 LEFT JOIN system.sys_service_price_detail_temp sspdt
                           ON sspdt.csp_id = ssp.id AND sspdt.service_id = sv.id AND
                              sspdt.type_price_id = priceType.id
                 LEFT JOIN system.sys_service_price_detail sspd
                           ON sspd.service_id = sv.id AND sspd.type_price_id = priceType.id AND sspd.site_id = ssp.site_id
               LEFT JOIN system.sys_category unit ON sv.unit = unit.id AND unit.is_active = true AND unit.is_deleted = false
        WHERE (COALESCE(:#{#searchModel.serviceGroupId}, NULL) IS NULL OR sv.service_group_id = :#{#searchModel.serviceGroupId})
        AND (COALESCE(:#{#searchModel.serviceTypeId}, NULL) IS NULL OR sg.type_id = :#{#searchModel.serviceTypeId})
    """, nativeQuery = true
    )
    fun searchFullV2(
        searchModel: SearchServicePriceDetailRequestDTO,
        pageable: Pageable
    ): Page<ServicePriceDetailTempFullProjection>


    @Query("SELECT s FROM ServicePriceDetailTemp s WHERE s.cspId = ?1")
    fun findByCspId(cspId: UUID): List<ServicePriceDetailTemp>

    fun deleteAllByCspId(cspId: UUID)
    fun findByCspIdAndServiceId(cspId: UUID, serviceId: UUID): ServicePriceDetailTemp?
}