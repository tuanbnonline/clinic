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
        WHERE (COALESCE(:#{#searchModel.name}, NULL) IS NULL OR CAST(FUNCTION('unaccent', sc.name) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#searchModel.name}, '%')))
            AND (COALESCE(:#{#searchModel.code}, NULL) IS NULL OR CAST(FUNCTION('unaccent', sc.code) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#searchModel.code}, '%')))
            AND (COALESCE(:#{#searchModel.comboTypeId}, NULL) IS NULL OR sc.comboTypeId = :#{#searchModel.comboTypeId})
            AND (COALESCE(:#{#searchModel.isActive}, NULL) IS NULL OR sc.isActive = :#{#searchModel.isActive})
            AND sc.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<ServiceComboDTO>

    fun findByProtocolIdAndIsActiveTrueAndIsDeletedFalse(protocolId: UUID): List<ServiceCombo>
}