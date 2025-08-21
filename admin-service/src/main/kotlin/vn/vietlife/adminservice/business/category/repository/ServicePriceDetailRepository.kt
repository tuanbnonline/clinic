package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.request.SearchPricePresRequestDTO
import vn.vietlife.adminservice.business.category.dto.request.SearchServicePriceDetailRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.ServicePriceDetailDTO
import vn.vietlife.adminservice.business.category.dto.response.ServicePriceDetailFullDTO
import vn.vietlife.adminservice.business.category.entity.PharmaPriceDetail
import vn.vietlife.adminservice.business.category.entity.ServicePriceDetail
import java.util.*

@Repository
interface ServicePriceDetailRepository : JpaRepository<ServicePriceDetail, UUID> {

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
           spd.price AS price
        FROM system.sys_service sv
        JOIN system.sys_service_group sg 
            ON sv.service_group_id = sg.id 
            AND sg.is_deleted = false 
            AND sg.is_active = true 
            AND (COALESCE(:#{#searchModel.serviceGroupId}, NULL) IS NULL OR sg.id = :#{#searchModel.serviceGroupId})
        JOIN system.sys_category priceType ON true
        JOIN system.sys_group_category gc ON priceType.group_id = gc.id AND gc.code = 'PRICE_TYPE'
        JOIN system.sys_service_price_detail spd 
            ON spd.service_id = sv.id 
            AND spd.type_price_id = priceType.id 
        LEFT JOIN system.sys_category unit ON sv.unit = unit.id AND unit.is_active = true AND unit.is_deleted = false
        """, nativeQuery = true
    )
    fun searchFull(searchModel: SearchServicePriceDetailRequestDTO, pageable: Pageable): Page<ServicePriceDetailFullDTO>

    @Modifying
    @Query(
        """
        INSERT INTO system.sys_service_price_history (id,csp_id, service_id, version, site_id, price, type_price_id)
        SELECT gen_random_uuid(),csp_id, service_id, version, site_id, price, type_price_id FROM sys_service_price_detail
        """,
        nativeQuery = true,
    )
    fun saveHistoryServicePriceDetail()

    fun findFirstByCspId(cspId: UUID): ServicePriceDetail?

    @Query(
        """
        SELECT ppd
        FROM PharmaPriceDetail ppd 
            JOIN Category c ON ppd.typePriceId = c.id AND c.isDeleted = false AND c.isActive = true AND c.code = 'GBL'
        WHERE (COALESCE(:#{#search.siteId}, NULL) IS NULL OR ppd.siteId = :#{#search.siteId})
    """
    )
    fun searchPricePresRetail(search: SearchPricePresRequestDTO): List<PharmaPriceDetail>
    fun deleteAllBySiteIdAndTypePriceId(siteId: UUID, typePriceId: UUID)

    fun findFirstByServiceIdAndTypePriceId(serviceId: UUID, typePriceId: UUID): ServicePriceDetail?
    fun findFirstByServiceIdAndTypePriceIdAndSiteId(
        serviceId: UUID,
        typePriceId: UUID,
        siteId: UUID
    ): ServicePriceDetail?


}