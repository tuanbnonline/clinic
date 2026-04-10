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
        select new vn.vietlife.adminservice.business.category.dto.response.ServicePriceDetailDTO(
            c,'csp',s.name,'typePriceName',si.fullName
        )
        from ServicePriceDetail c
            left join Service s on c.serviceId = s.id and s.isActive = true and s.isDeleted = false
            left join Site si on si.id = c.siteId and si.isActive = true and si.isDeleted = false
    """
    )
    fun search(searchModel: SearchServicePriceDetailRequestDTO, pageable: Pageable): Page<ServicePriceDetailDTO>


    @Query(
        """
        select spd.id as id,
           spd.csp_id as cspId,
           'cspName' as cspName,
           sv.id as serviceId,
           sv.code as serviceCode,
           sv.name as serviceName,
           unit.name as unitName,
           priceType.id as typePriceId,
           priceType.name as typePriceName,
           spd.price as price,
           spdt.price as newPrice
        from system.sys_service sv
        join system.sys_service_group sg 
            on sv.service_group_id = sg.id 
            and sg.is_deleted = false 
            and sg.is_active = true 
            and (coalesce(:#{#searchModel.serviceGroupId},null) is null or sg.id = :#{#searchModel.serviceGroupId})
        join system.sys_category priceType on true
        join system.sys_group_category gc on priceType.group_id = gc.id and gc.code = 'PRICE_TYPE'
        left join system.sys_service_price_detail spd 
            on spd.service_id = sv.id 
            and spd.type_price_id = priceType.id 
        left join system.sys_service_price_detail_temp spdt
            on spdt.service_id = sv.id 
            and spdt.type_price_id = priceType.id 
            and (coalesce(:#{#searchModel.cspId},null) is null or spdt.csp_id = :#{#searchModel.cspId})
        left join system.sys_category unit on sv.unit = unit.id and unit.is_active = true and unit.is_deleted = false
        """, nativeQuery = true
    )
    fun searchFull(
        searchModel: SearchServicePriceDetailRequestDTO,
        pageable: Pageable,
    ): Page<ServicePriceDetailTempFullDTO>

    @Query(
        """
        select sspd.id as id,
           ssp.id as cspId,
           ssp.name as cspName,
           sv.id as serviceId,
           sv.code as serviceCode,
           sv.name as serviceName,
           unit.name as unitName,
           priceType.id as typePriceId,
           priceType.name as typePriceName,
           sg.id as serviceGroupId,
           sg.name as serviceGroupName,
           sg.type_id as serviceTypeId,
           serviceType.name as serviceTypeName,
           sspd.price as price,
           sspdt.price as newPrice
        from system.sys_service sv
                 left join system.sys_service_group sg
                           on sv.service_group_id = sg.id
                               and sg.is_deleted = false
                               and sg.is_active = true
                 join system.sys_category priceType on true
                 join system.sys_service_price ssp on ssp.price_type = priceType.id and ssp.id = :#{#searchModel.cspId}
                 left join system.sys_service_price_detail_temp sspdt
                           on sspdt.csp_id = ssp.id and sspdt.service_id = sv.id and
                              sspdt.type_price_id = priceType.id
                 left join system.sys_service_price_detail sspd
                           on sspd.service_id = sv.id and sspd.type_price_id = priceType.id and sspd.site_id = ssp.site_id
               left join system.sys_category unit on sv.unit = unit.id and unit.is_active = true and unit.is_deleted = false
               left join system.sys_category serviceType on serviceType.id = sg.id 
        where (coalesce(:#{#searchModel.serviceGroupId},null) is null or sv.service_group_id = :#{#searchModel.serviceGroupId})
        and (coalesce(:#{#searchModel.serviceTypeId},null) is null or sg.type_id = :#{#searchModel.serviceTypeId})
        and sv.is_deleted = false and sv.is_active = true
    """, nativeQuery = true
    )
    fun searchFullV2(
        searchModel: SearchServicePriceDetailRequestDTO,
        pageable: Pageable,
    ): Page<ServicePriceDetailTempFullProjection>


    @Query("select s from ServicePriceDetailTemp s where s.cspId = ?1")
    fun findByCspId(cspId: UUID): List<ServicePriceDetailTemp>

    fun existsByCspId(cspId: UUID): Boolean

    fun deleteAllByCspId(cspId: UUID)
    fun findByCspIdAndServiceId(cspId: UUID, serviceId: UUID): ServicePriceDetailTemp?

    @Query(
        """
        select t.service_id
        from system.sys_service_price_detail_temp t
        where t.csp_id = :cspId
    """, nativeQuery = true
    )
    fun findAllServiceIdsByCspId(cspId: UUID): List<UUID>

    @Query(
        """
        select sspd.id as id,
           sv.id as serviceId,
           sv.code as serviceCode,
           sv.name as serviceName,
           sg.id as serviceGroupId,
           sg.type_id as serviceTypeId,
           sg.name as serviceGroupName,
           serviceType.name as serviceTypeName,
           unit.name as unitName,
           sspd.price as price,
           sspdt.price as newPrice
        from system.sys_service_price ssp 
         join system.sys_service_price_detail_temp sspdt
                           on sspdt.csp_id = ssp.id 
         join system.sys_service sv on sspdt.service_id = sv.id and sv.is_deleted = false and sv.is_active = true
         join system.sys_service_group sg on sv.service_group_id = sg.id and sg.is_deleted = false and sg.is_active = true
         join system.sys_category priceType on ssp.price_type = priceType.id and priceType.is_active =true and priceType.is_deleted = false
         left join system.sys_service_price_detail sspd
                           on sspd.service_id = sv.id and sspd.type_price_id = ssp.price_type and sspd.site_id = ssp.site_id
        left join system.sys_category unit on sv.unit = unit.id and unit.is_active = true and unit.is_deleted = false
        left join system.sys_category serviceType on sg.type_id = serviceType.id
        where (coalesce(:#{#searchModel.serviceGroupId},null) is null or sv.service_group_id = :#{#searchModel.serviceGroupId})
        and (coalesce(:#{#searchModel.serviceTypeId},null) is null or sg.type_id = :#{#searchModel.serviceTypeId})
        and (coalesce(:#{#searchModel.cspId},null) is null or ssp.id = :#{#searchModel.cspId})
    """, nativeQuery = true
    )
    fun searchFullV3(
        searchModel: SearchServicePriceDetailRequestDTO,
        pageable: Pageable,
    ): Page<ServicePriceDetailTempFullProjection>

    fun deleteAllByCspIdAndServiceIdIn(cspId: UUID, serviceIds: Collection<UUID>)

    fun findAllByCspIdAndServiceIdIn(
        cspId: UUID,
        serviceIds: List<UUID>,
    ): List<ServicePriceDetailTemp>
}