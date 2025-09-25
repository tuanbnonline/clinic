package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.request.SearchPharmaPriceDetailRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.PharmaPriceDetailDTO
import vn.vietlife.adminservice.business.category.dto.response.PharmaPriceDetailTempFullDTO
import vn.vietlife.adminservice.business.category.dto.response.PharmaPriceDetailTempFullProjection
import vn.vietlife.adminservice.business.category.entity.PharmaPriceDetailTemp
import java.util.*

@Repository
interface PharmaPriceDetailTempRepository : JpaRepository<PharmaPriceDetailTemp, String> {

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.PharmaPriceDetailDTO(
            c,'csp',s.name,'typePriceName',si.fullName
        )
        from PharmaPriceDetail c
            left join Pharma s on c.pharmaId = s.id and s.isActive = true and s.isDeleted = false
            left join Site si on si.id = c.siteId and si.isActive = true and si.isDeleted = false
    """
    )
    fun search(searchModel: SearchPharmaPriceDetailRequestDTO, pageable: Pageable): Page<PharmaPriceDetailDTO>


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
        from system.sys_pharma sv
        join system.sys_pharma_group sg 
            on sv.pharma_group = sg.id 
            and sg.is_deleted = false 
            and sg.is_active = true 
            and (coalesce(:#{#searchModel.pharmaGroupId},null) is null or sg.id = :#{#searchModel.pharmaGroupId})
        join system.sys_category priceType on true
        join system.sys_group_category gc on priceType.group_id = gc.id and gc.code = 'PHARMA_PRICE_TYPE'
        left join system.sys_pharma_price_detail spd 
            on spd.pharma_id = sv.id 
            and spd.type_price_id = priceType.id 
        left join system.sys_pharma_price_detail_temp spdt
            on spdt.pharma_id = sv.id 
            and spdt.type_price_id = priceType.id 
            and (coalesce(:#{#searchModel.cspId},null) is null or spdt.csp_id = :#{#searchModel.cspId})
        left join system.sys_category unit on sv.unit_use_id = unit.id and unit.is_active = true and unit.is_deleted = false
        """, nativeQuery = true
    )
    fun searchFull(
        searchModel: SearchPharmaPriceDetailRequestDTO,
        pageable: Pageable
    ): Page<PharmaPriceDetailTempFullDTO>


    @Query("select s from PharmaPriceDetailTemp s where s.cspId = ?1")
    fun findByCspId(cspId: UUID): List<PharmaPriceDetailTemp>

    fun deleteAllByCspId(cspId: UUID)

    fun existsByCspId(cspId: UUID): Boolean

    @Query(
        """
        select t.pharma_id
        from system.sys_pharma_price_detail_temp t
        where t.csp_id = :cspId
    """, nativeQuery = true
    )
    fun findAllPharmaIdsByCspId(cspId: UUID): List<UUID>

    fun findByCspIdAndPharmaId(cspId: UUID, pharmaId: UUID): PharmaPriceDetailTemp?

    @Query(
        """
        select sspd.id as id,
           ssp.id as cspId,
           ssp.name as cspName,
           sv.id as pharmaId,
           sv.code as pharmaCode,
           sv.name as pharmaName,
           unit.name as unitName,
           priceType.id as typePriceId,
           priceType.name as typePriceName,
           sspd.price as price,
           sspdt.price as newPrice
        from system.sys_pharma sv
                 left join system.sys_pharma_group sg
                           on sv.pharma_group = sg.id
                               and sg.is_deleted = false
                               and sg.is_active = true
                 join system.sys_category priceType on true
                 join system.sys_pharma_price ssp on ssp.price_type = priceType.id and ssp.id = :#{#searchModel.cspId}
                 left join system.sys_pharma_price_detail_temp sspdt
                           on sspdt.csp_id = ssp.id and sspdt.pharma_id = sv.id and
                              sspdt.type_price_id = priceType.id
                 left join system.sys_pharma_price_detail sspd
                           on sspd.pharma_id = sv.id and sspd.type_price_id = priceType.id and sspd.site_id = ssp.site_id
               left join system.sys_category unit on sv.unit_storage_id = unit.id and unit.is_active = true and unit.is_deleted = false
        where (coalesce(:#{#searchModel.pharmaGroupId},null) is null or sv.pharma_group = :#{#searchModel.pharmaGroupId})
        and (coalesce(:#{#searchModel.pharmaTypeId},null) is null or sg.pharma_type_id = :#{#searchModel.pharmaTypeId})
    """, nativeQuery = true
    )
    fun searchFullV2(
        searchModel: SearchPharmaPriceDetailRequestDTO,
        pageable: Pageable,
    ): Page<PharmaPriceDetailTempFullProjection>

}