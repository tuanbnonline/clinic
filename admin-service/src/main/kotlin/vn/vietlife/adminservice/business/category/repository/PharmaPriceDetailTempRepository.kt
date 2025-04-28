package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.request.SearchPharmaPriceDetailRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.PharmaPriceDetailDTO
import vn.vietlife.adminservice.business.category.dto.response.ServicePriceDetailTempFullDTO
import vn.vietlife.adminservice.business.category.entity.PharmaPriceDetailTemp
import vn.vietlife.adminservice.business.category.entity.ServicePriceDetailTemp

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
        from sys_pharma sv
        join sys_pharma_group sg 
            on sv.service_group_id = sg.id 
            and sg.is_deleted = false 
            and sg.is_active = true 
            and (coalesce(:#{#searchModel.groupPharmaId},null) is null or sg.id = :#{#searchModel.groupPharmaId})
        join sys_category priceType on true
        join sys_pharma_category gc on priceType.group_id = gc.id and gc.code = 'PRICE_TYPE'
        left join sys_pharma_price_detail spd 
            on spd.pharma_id = sv.id 
            and spd.type_price_id = priceType.id 
        left join sys_pharma_price_detail_temp spdt
            on spdt.pharma_id = sv.id 
            and spdt.type_price_id = priceType.id 
            and (coalesce(:#{#searchModel.cspId},null) is null or spdt.csp_id = :#{#searchModel.cspId})
        left join sys_category unit on sv.unit = unit.id and unit.is_active = true and unit.is_deleted = false
        """, nativeQuery = true
    )
    fun searchFull(
        searchModel: SearchPharmaPriceDetailRequestDTO,
        pageable: Pageable
    ): Page<ServicePriceDetailTempFullDTO>


    @Query("select s from ServicePriceDetailTemp s where s.cspId = ?1")
    fun findByCspId(cspId: Long): List<ServicePriceDetailTemp>

    fun deleteAllByCspId(cspId: Long)
}