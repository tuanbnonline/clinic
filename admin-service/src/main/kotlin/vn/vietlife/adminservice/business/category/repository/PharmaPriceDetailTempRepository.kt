package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.request.SearchPharmaPriceDetailRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.PharmaPriceDetailDTO
import vn.vietlife.adminservice.business.category.dto.response.PharmaPriceDetailTempFullDTO
import vn.vietlife.adminservice.business.category.entity.PharmaPriceDetailTemp
import java.util.*

@Repository
interface PharmaPriceDetailTempRepository : JpaRepository<PharmaPriceDetailTemp, String> {

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.PharmaPriceDetailDTO(
            c,'csp',s.name,'typePriceName',si.fullName
        )
        FROM PharmaPriceDetail c
            LEFT JOIN Pharma s ON c.pharmaId = s.id AND s.isActive = true AND s.isDeleted = false
            LEFT JOIN Site si ON si.id = c.siteId AND si.isActive = true AND si.isDeleted = false
    """
    )
    fun search(searchModel: SearchPharmaPriceDetailRequestDTO, pageable: Pageable): Page<PharmaPriceDetailDTO>

    //TODO: Thịnh chuyển gc.code = 'PHARMA_PRICE_TYPE' => lấy theo param truyền vào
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
        FROM system.sys_pharma sv
        JOIN system.sys_pharma_group sg 
            ON sv.pharma_group = sg.id 
            AND sg.is_deleted = false 
            AND sg.is_active = true 
            AND (COALESCE(:#{#searchModel.pharmaGroupId}, NULL) IS NULL OR sg.id = :#{#searchModel.pharmaGroupId})
        JOIN system.sys_category priceType ON true
        JOIN system.sys_group_category gc ON priceType.group_id = gc.id AND gc.code = 'PHARMA_PRICE_TYPE'
        LEFT JOIN sys_pharma_price_detail spd 
            ON spd.pharma_id = sv.id 
            AND spd.type_price_id = priceType.id 
        LEFT JOIN system.sys_pharma_price_detail_temp spdt
            ON spdt.pharma_id = sv.id 
            AND spdt.type_price_id = priceType.id 
            AND (COALESCE(:#{#searchModel.cspId}, NULL) IS NULL OR spdt.csp_id = :#{#searchModel.cspId})
        LEFT JOIN system.sys_category unit ON sv.unit_use_id = unit.id AND unit.is_active = true AND unit.is_deleted = false
        """, nativeQuery = true
    )
    fun searchFull(
        searchModel: SearchPharmaPriceDetailRequestDTO,
        pageable: Pageable
    ): Page<PharmaPriceDetailTempFullDTO>


    @Query("SELECT s FROM PharmaPriceDetailTemp s WHERE s.cspId = ?1")
    fun findByCspId(cspId: UUID): List<PharmaPriceDetailTemp>

    fun deleteAllByCspId(cspId: UUID)
}