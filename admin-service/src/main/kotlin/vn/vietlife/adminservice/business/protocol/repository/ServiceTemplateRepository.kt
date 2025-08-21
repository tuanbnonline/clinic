package vn.vietlife.adminservice.business.protocol.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.repository.ICategoryRepository
import vn.vietlife.adminservice.business.protocol.dto.response.ServiceTemplateDTO
import vn.vietlife.adminservice.business.protocol.entity.ServiceTemplate
import java.util.*

interface ServiceTemplateRepository : ICategoryRepository<ServiceTemplate> {
    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.protocol.dto.response.ServiceTemplateDTO(st, e, c, p)
        FROM ServiceTemplate st
            LEFT JOIN Category c ON c.id = st.specialityId AND c.isActive = true AND c.isDeleted = false
            LEFT JOIN Employee e ON e.id = st.owner AND e.isActive = true AND e.isDeleted = false
            LEFT JOIN Protocol p ON p.id = st.protocolId AND p.isActive = true AND p.isDeleted = false
        where (coalesce(:#{#searchModel.name}, null) is null or lower(function('unaccent', st.name)) like concat('%', lower(function('unaccent', :#{#searchModel.name})), '%'))
            AND (coalesce(:#{#searchModel.code}, null) is null or lower(function('unaccent', st.code)) like concat('%', lower(function('unaccent', :#{#searchModel.code})), '%'))
            AND st.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<ServiceTemplateDTO>

    fun findByProtocolIdAndIsActiveTrueAndIsDeletedFalse(protocolId: UUID): List<ServiceTemplate>
    fun findBySpecialityIdAndIsActiveTrueAndIsDeletedFalse(protocolId: UUID): List<ServiceTemplate>
}