package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.request.SearchPharmaPriceDetailRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.PharmaPriceHistoryDTO
import vn.vietlife.adminservice.business.category.dto.response.PharmaPriceHistoryFullDTO
import vn.vietlife.adminservice.business.category.entity.PharmaPriceHistory

@Repository
interface PharmaPriceHistoryRepository : JpaRepository<PharmaPriceHistory, String> {

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.PharmaPriceHistoryDTO(
            c,sp.name,s.name,c1.name,si.fullName
        ) 
        from PharmaPriceHistory c
            left join Pharma s on c.pharmaId = s.id and s.isActive = true and s.isDeleted = false
            left join Site si on si.id = c.siteId and si.isActive = true and si.isDeleted = false
            left join PharmaPrice sp on c.cspId = sp.id and sp.isActive = true and sp.isDeleted = false
            left join Category c1 on c1.id = c.typePriceId and c1.isActive = true and c1.isDeleted = false
    """
    )
    fun search(searchModel: SearchModel, pageable: Pageable): Page<PharmaPriceHistoryDTO>

    //TODO: Thịnh chuyển gc.code = 'PHARMA_PRICE_TYPE' => lấy theo param truyền vào
    @Query(
        """
        select sph.id as id,
           sph.csp_id as cspId,
           'cspName' as cspName,
           sv.id as pharmaId,
           sv.code as pharmaCode,
           sv.name as pharmaName,
           unit.name as unitName,
           priceType.id as typePriceId,
           priceType.name as typePriceName,
           sph.price as price
        from system.sys_pharma sv
        join system.sys_pharma_group sg 
            on sv.pharma_group = sg.id 
            and sg.is_deleted = false 
            and sg.is_active = true 
            and (coalesce(:#{#searchModel.pharmaGroupId},null) is null or sg.id = :#{#searchModel.pharmaGroupId})
        join system.sys_category priceType on true
        join system.sys_group_category gc on priceType.group_id = gc.id and gc.code = 'PHARMA_PRICE_TYPE'
        left join system.sys_pharma_price_history sph 
            on sph.pharma_id = sv.id 
            and sph.type_price_id = priceType.id
            and (coalesce(:#{#searchModel.cspId},null) is null or sph.csp_id = :#{#searchModel.cspId})
        left join system.sys_category unit on sv.unit_use_id = unit.id and unit.is_active = true and unit.is_deleted = false
    """, nativeQuery = true
    )
    fun searchFull(
        searchModel: SearchPharmaPriceDetailRequestDTO,
        pageable: Pageable
    ): Page<PharmaPriceHistoryFullDTO>


}