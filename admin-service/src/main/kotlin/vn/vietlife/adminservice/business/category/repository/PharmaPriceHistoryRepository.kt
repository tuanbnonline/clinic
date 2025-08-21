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
        SELECT new vn.vietlife.adminservice.business.category.dto.response.PharmaPriceHistoryDTO(
            c,sp.name,s.name,c1.name,si.fullName
        ) 
        FROM PharmaPriceHistory c
            LEFT JOIN Pharma s ON c.pharmaId = s.id AND s.isActive = true AND s.isDeleted = false
            LEFT JOIN Site si ON si.id = c.siteId AND si.isActive = true AND si.isDeleted = false
            LEFT JOIN PharmaPrice sp ON c.cspId = sp.id AND sp.isActive = true AND sp.isDeleted = false
            LEFT JOIN Category c1 ON c1.id = c.typePriceId AND c1.isActive = true AND c1.isDeleted = false
    """
    )
    fun search(searchModel: SearchModel, pageable: Pageable): Page<PharmaPriceHistoryDTO>

    //TODO: Thịnh chuyển gc.code = 'PHARMA_PRICE_TYPE' => lấy theo param truyền vào
    @Query(
        """
        SELECT sph.id AS id,
           sph.csp_id AS cspId,
           'cspName' AS cspName,
           sv.id AS pharmaId,
           sv.code AS pharmaCode,
           sv.name AS pharmaName,
           unit.name AS unitName,
           priceType.id AS typePriceId,
           priceType.name AS typePriceName,
           sph.price AS price
        FROM system.sys_pharma sv
        JOIN system.sys_pharma_group sg 
            ON sv.pharma_group = sg.id 
            AND sg.is_deleted = false 
            AND sg.is_active = true 
            AND (COALESCE(:#{#searchModel.pharmaGroupId}, NULL) IS NULL OR sg.id = :#{#searchModel.pharmaGroupId})
        JOIN system.sys_category priceType ON true
        JOIN system.sys_group_category gc ON priceType.group_id = gc.id AND gc.code = 'PHARMA_PRICE_TYPE'
        LEFT JOIN system.sys_pharma_price_history sph 
            ON sph.pharma_id = sv.id 
            AND sph.type_price_id = priceType.id
            AND (COALESCE(:#{#searchModel.cspId}, NULL) IS NULL OR sph.csp_id = :#{#searchModel.cspId})
        LEFT JOIN system.sys_category unit ON sv.unit_use_id = unit.id AND unit.is_active = true AND unit.is_deleted = false
    """, nativeQuery = true
    )
    fun searchFull(
        searchModel: SearchPharmaPriceDetailRequestDTO,
        pageable: Pageable
    ): Page<PharmaPriceHistoryFullDTO>


}