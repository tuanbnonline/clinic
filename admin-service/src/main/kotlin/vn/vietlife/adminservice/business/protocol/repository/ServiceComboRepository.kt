package vn.vietlife.adminservice.business.protocol.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.repository.ICategoryRepository
import vn.vietlife.adminservice.business.protocol.dto.response.ServiceComboDTO
import vn.vietlife.adminservice.business.protocol.entity.ServiceCombo

interface ServiceComboRepository : ICategoryRepository<ServiceCombo> {
    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.protocol.dto.response.ServiceComboDTO(sc, c, p)
        FROM ServiceCombo sc
            LEFT JOIN Category c ON c.id = sc.comboTypeId AND c.isActive = true AND c.isDeleted = false
            LEFT JOIN Protocol p ON p.id = sc.protocolId
        where (coalesce(:#{#searchModel.name}, null) is null or lower(c.name) like concat('%', lower(:#{#searchModel.name}), '%'))
            AND (coalesce(:#{#searchModel.code}, null) is null or lower(c.code) like concat('%', lower(:#{#searchModel.code}), '%'))
            AND (coalesce(:#{#searchModel.comboTypeId}, null) is null or sc.comboTypeId = :#{#searchModel.comboTypeId})
            AND sc.isDeleted = false AND sc.isActive = true 
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<ServiceComboDTO>

    fun findByProtocolIdAndIsActiveTrueAndIsDeletedFalse(protocolId: Long): List<ServiceCombo>
}