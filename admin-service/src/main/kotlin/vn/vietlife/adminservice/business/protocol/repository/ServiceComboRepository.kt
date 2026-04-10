package vn.vietlife.adminservice.business.protocol.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.repository.ICategoryRepository
import vn.vietlife.adminservice.business.protocol.dto.response.ServiceComboDTO
import vn.vietlife.adminservice.business.protocol.entity.ServiceCombo
import java.util.*

interface ServiceComboRepository : ICategoryRepository<ServiceCombo> {
    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.protocol.dto.response.ServiceComboDTO(sc, s, c1, c2, p)
        FROM ServiceCombo sc
            LEFT JOIN Category c1 ON c1.id = sc.comboTypeId AND c1.isActive = true AND c1.isDeleted = false
            LEFT JOIN Category c2 ON c2.id = sc.servicePriceType AND c2.isActive = true AND c2.isDeleted = false
            LEFT JOIN Protocol p ON p.id = sc.protocolId AND p.isDeleted = false AND p.isActive = true
            LEFT JOIN Site s ON sc.siteId = s.id AND s.isDeleted = false AND s.isActive = true 
        where (coalesce(:#{#searchModel.name}, null) is null or lower(function('unaccent', sc.name)) like concat('%', lower(function('unaccent', :#{#searchModel.name})), '%'))
            AND (coalesce(:#{#searchModel.code}, null) is null or lower(function('unaccent', sc.code)) like concat('%', lower(function('unaccent', :#{#searchModel.code})), '%'))
            AND (coalesce(:#{#searchModel.comboTypeId}, null) is null or sc.comboTypeId = :#{#searchModel.comboTypeId})
            AND (coalesce(:#{#searchModel.isActive}, null) is null or sc.isActive = :#{#searchModel.isActive})
            AND sc.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<ServiceComboDTO>

    fun findByProtocolIdAndIsActiveTrueAndIsDeletedFalse(protocolId: UUID): List<ServiceCombo>


    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.protocol.dto.response.ServiceComboDTO(sc, s, c1, c2, p)
        FROM ServiceCombo sc
            LEFT JOIN Category c1 ON c1.id = sc.comboTypeId AND c1.isActive = true AND c1.isDeleted = false
            LEFT JOIN Category c2 ON c2.id = sc.servicePriceType AND c2.isActive = true AND c2.isDeleted = false
            LEFT JOIN Protocol p ON p.id = sc.protocolId AND p.isDeleted = false AND p.isActive = true
            LEFT JOIN Site s ON sc.siteId = s.id AND s.isDeleted = false AND s.isActive = true 
        where (coalesce(:#{#searchModel.name}, null) is null or lower(function('unaccent', sc.name)) like concat('%', lower(function('unaccent', :#{#searchModel.name})), '%'))
            AND (coalesce(:#{#searchModel.code}, null) is null or lower(function('unaccent', sc.code)) like concat('%', lower(function('unaccent', :#{#searchModel.code})), '%'))
            AND (coalesce(:#{#searchModel.comboTypeId}, null) is null or sc.comboTypeId = :#{#searchModel.comboTypeId})
            AND (coalesce(:#{#searchModel.isActive}, null) is null or sc.isActive = :#{#searchModel.isActive})
            AND sc.isDeleted = false
            AND sc.siteId = :siteIdLogin
    """
    )
    fun searchCommonCustom(siteIdLogin: UUID?, searchModel: SearchModel, pageable: Pageable): Page<ServiceComboDTO>
}