package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.request.SearchPricePresRequestDTO
import vn.vietlife.adminservice.business.category.dto.request.SearchServicePriceDetailCurrentRequest
import vn.vietlife.adminservice.business.category.dto.request.SearchServicePriceDetailHistoryRequest
import vn.vietlife.adminservice.business.category.dto.request.SearchServicePriceDetailRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.ServicePriceCurrentServiceResponse
import vn.vietlife.adminservice.business.category.dto.response.ServicePriceDetailDTO
import vn.vietlife.adminservice.business.category.dto.response.ServicePriceDetailFullDTO
import vn.vietlife.adminservice.business.category.dto.response.ServicePriceServiceTypeServiceGroupResponse
import vn.vietlife.adminservice.business.category.entity.PharmaPriceDetail
import vn.vietlife.adminservice.business.category.entity.ServicePriceDetail
import java.util.*

@Repository
interface ServicePriceDetailRepository : JpaRepository<ServicePriceDetail, UUID> {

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
           spd.price as price
        from system.sys_service sv
        join system.sys_service_group sg 
            on sv.service_group_id = sg.id 
            and sg.is_deleted = false 
            and sg.is_active = true 
            and (coalesce(:#{#searchModel.serviceGroupId},null) is null or sg.id = :#{#searchModel.serviceGroupId})
        join system.sys_category priceType on true
        join system.sys_group_category gc on priceType.group_id = gc.id and gc.code = 'PRICE_TYPE'
        join system.sys_service_price_detail spd 
            on spd.service_id = sv.id 
            and spd.type_price_id = priceType.id 
        left join system.sys_category unit on sv.unit = unit.id and unit.is_active = true and unit.is_deleted = false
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
        select ppd
        from PharmaPriceDetail ppd 
            join Category c on ppd.typePriceId = c.id and c.isDeleted = false and c.isActive = true and c.code = 'GBL'
        where (coalesce(:#{#search.siteId},null) is null or ppd.siteId = :#{#search.siteId} )
    """
    )
    fun searchPricePresRetail(search: SearchPricePresRequestDTO): List<PharmaPriceDetail>
    fun deleteAllBySiteIdAndTypePriceId(siteId: UUID, typePriceId: UUID)

    fun findFirstByServiceIdAndTypePriceId(serviceId: UUID, typePriceId: UUID): ServicePriceDetail?
    fun findFirstByServiceIdAndTypePriceIdAndSiteId(
        serviceId: UUID,
        typePriceId: UUID,
        siteId: UUID,
    ): ServicePriceDetail?

    fun findAllBySiteIdAndTypePriceId(
        siteId: UUID,
        typePriceId: UUID,
    ): MutableList<ServicePriceDetail>

    @Query(
        """
            SELECT spd FROM ServicePriceDetail spd
            WHERE spd.siteId = :siteId AND spd.serviceId = :serviceId
        """
    )
    fun findByServiceId(siteId: UUID, serviceId: UUID): List<ServicePriceDetail>

    @Query(
        """
        select spd.* from system.sys_service_price_detail spd
         left join system.sys_customer_price_service cps ON cps.price_type = spd.type_price_id and cps.is_default = true
         left join hms.register r ON r.register_type = cps.customer_type
         left join hms.register_service rs on rs.register_id = r.id and rs.service_id = spd.service_id
where spd.service_id = :serviceId
  and rs.id = :registerServiceId
  and spd.site_id = :siteId
    """,
        nativeQuery = true
    )
    fun findByRegisterServiceIdAndServiceId(registerServiceId: UUID, serviceId: UUID, siteId: UUID): ServicePriceDetail

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.ServicePriceDetailFullDTO(
            spd,s,unit,priceType,sg,serviceType
        )
        from ServicePriceDetail spd
            left join ServicePrice sp on spd.cspId = sp.id and sp.isDeleted = false and sp.isActive = true
            left join Service s on spd.serviceId = s.id and s.isDeleted = false and s.isActive = true
            left join ServiceGroup sg on s.serviceGroupId = sg.id and sg.isDeleted = false and sg.isActive = true
            left join Category priceType on sp.priceType = priceType.id and priceType.isDeleted = false and priceType.isActive = true
            left join Category unit on s.unit = unit.id and unit.isDeleted = false and unit.isActive = true
            left join Category serviceType on sg.typeId = serviceType.id and serviceType.isDeleted = false and serviceType.isActive = true
        where (coalesce(:#{#search.siteId},null) is null or sp.siteId = :#{#search.siteId})
        and (coalesce(:#{#search.typePriceId},null) is null or sp.priceType = :#{#search.typePriceId})
        and (coalesce(:#{#search.serviceGroupId},null) is null or s.serviceGroupId = :#{#search.serviceGroupId})
        and (coalesce(:#{#search.serviceTypeId},null) is null or sg.typeId = :#{#search.serviceTypeId})
        and (coalesce(:#{#search.serviceName},null) is null or lower(function('unaccent',s.name)) like  lower(concat('%',function('unaccent',:#{#search.serviceName}),'%') ))
        and sg.id is not null    
        and spd.price is not null
    """
    )
    fun searchCurrent(
        search: SearchServicePriceDetailCurrentRequest,
        pageable: Pageable,
    ): Page<ServicePriceDetailFullDTO>

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.ServicePriceServiceTypeServiceGroupResponse(
            sg.id,sg.name,st.id,st.name
        )
        from ServicePriceDetail spd
            left join ServicePrice sp on spd.cspId = sp.id and sp.isDeleted = false and sp.isActive = true
            left join Service s on spd.serviceId = s.id and s.isDeleted = false and s.isActive = true
            left join ServiceGroup sg on s.serviceGroupId = sg.id and sg.isDeleted = false and sg.isActive = true
            left join Category st on sg.typeId = st.id and st.isDeleted = false and st.isActive = true
        where (coalesce(:#{#search.siteId},null) is null or sp.siteId = :#{#search.siteId})
        and (coalesce(:#{#search.typePriceId},null) is null or sp.priceType = :#{#search.typePriceId})
        and (coalesce(:#{#search.serviceGroupId},null) is null or s.serviceGroupId = :#{#search.serviceGroupId})
        and (coalesce(:#{#search.serviceTypeId},null) is null or sg.typeId = :#{#search.serviceTypeId})
        and (coalesce(:#{#search.serviceName},null) is null or lower(function('unaccent',s.name)) like  lower(concat('%',function('unaccent',:#{#search.serviceName}),'%') ))
        and sg.id is not null    
        and spd.price is not null
        group by sg.id,st.id,sg.name,st.name
        order by st.orderNum
    """
    )
    fun getAllServiceTypeServiceGroupCurrent(search: SearchServicePriceDetailCurrentRequest): List<ServicePriceServiceTypeServiceGroupResponse>

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.ServicePriceCurrentServiceResponse(
            s,sg,st
        )
        from ServicePrice sp
            left join ServicePriceDetail spd on spd.cspId = sp.id
            left join Service s on spd.serviceId = s.id and s.isDeleted = false and s.isActive = true
            left join ServiceGroup sg on s.serviceGroupId = sg.id and sg.isDeleted = false and sg.isActive = true
            left join Category st on sg.typeId = st.id and st.isDeleted = false and st.isActive = true
        where (coalesce(:#{#search.cspId},null) is null or sp.id = :#{#search.cspId})
        and (coalesce(:#{#search.serviceTypeId},null) is null or sp.priceType = :#{#search.serviceTypeId})
        and (coalesce(:#{#search.serviceGroupId},null) is null or s.serviceGroupId = :#{#search.serviceGroupId})
        and (coalesce(:#{#search.serviceTypeId},null) is null or sg.typeId = :#{#search.serviceTypeId})
        and (coalesce(:#{#search.serviceName},null) is null or lower(function('unaccent',s.name)) like  lower(concat('%',function('unaccent',:#{#search.serviceName}),'%') ))
        and sg.id is not null    
        and spd.price is not null
        and sp.isActive = true
        and sp.isDeleted = false
        order by s.orderNum
    """
    )
    fun getAllServices(search: SearchServicePriceDetailRequestDTO): List<ServicePriceCurrentServiceResponse>

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.ServicePriceServiceTypeServiceGroupResponse(
            sg.id,sg.name,st.id,st.name
        )
        from ServicePriceHistory sph
            left join ServicePrice sp on sph.cspId = sp.id and sp.isDeleted = false
            left join Service s on sph.serviceId = s.id and s.isDeleted = false and s.isActive = true
            left join ServiceGroup sg on s.serviceGroupId = sg.id and sg.isDeleted = false and sg.isActive = true
            left join Category st on sg.typeId = st.id and st.isDeleted = false and st.isActive = true
        where (coalesce(:#{#search.cspId},null) is null or sp.id = :#{#search.cspId})
        and sg.id is not null    
        and sph.price is not null
        group by sg.id,st.id,sg.name,st.name
        order by st.orderNum
    """
    )
    fun getAllServiceTypeServiceGroupHistory(search: SearchServicePriceDetailHistoryRequest): List<ServicePriceServiceTypeServiceGroupResponse>

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.ServicePriceServiceTypeServiceGroupResponse(
            sg.id,sg.name,st.id,st.name
        )
        from ServicePriceDetailTemp sph
            left join ServicePrice sp on sph.cspId = sp.id and sp.isDeleted = false
            left join Service s on sph.serviceId = s.id and s.isDeleted = false and s.isActive = true
            left join ServiceGroup sg on s.serviceGroupId = sg.id and sg.isDeleted = false and sg.isActive = true
            left join Category st on sg.typeId = st.id and st.isDeleted = false and st.isActive = true
        where (coalesce(:#{#search.cspId},null) is null or sp.id = :#{#search.cspId})
        and sg.id is not null    
        and sph.price is not null
        group by sg.id,st.id,sg.name,st.name
        order by st.orderNum
    """
    )
    fun getAllServiceTypeServiceGroupTemp(search: SearchServicePriceDetailHistoryRequest): List<ServicePriceServiceTypeServiceGroupResponse>
}