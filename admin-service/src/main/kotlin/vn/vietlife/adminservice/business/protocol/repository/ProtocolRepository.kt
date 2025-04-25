package vn.vietlife.adminservice.business.protocol.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.repository.ICategoryRepository
import vn.vietlife.adminservice.business.protocol.dto.response.ProtocolDTO
import vn.vietlife.adminservice.business.protocol.entity.Protocol

interface ProtocolRepository : ICategoryRepository<Protocol> {
    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.protocol.dto.response.ProtocolDTO(p, c1, c2)
        FROM Protocol p
            LEFT JOIN Category c1 ON c1.id = p.typeId AND c1.isActive = true AND c1.isDeleted = false 
            LEFT JOIN Category c2 ON c2.id = p.specialtyId AND c2.isActive = true AND c2.isDeleted = false
        WHERE (coalesce(:#{#searchModel.name}, null) is null or lower(p.name) like concat('%', lower(:#{#searchModel.name}), '%'))
            AND (coalesce(:#{#searchModel.code}, null) is null or lower(p.code) like concat('%', lower(:#{#searchModel.code}), '%'))
            AND p.isDeleted = false AND p.isActive = true
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<ProtocolDTO>

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.protocol.dto.response.ProtocolDTO(p, c1, c2)
        FROM Protocol p
            LEFT JOIN Category c1 ON c1.id = p.typeId AND c1.isActive = true AND c1.isDeleted = false 
            LEFT JOIN Category c2 ON c2.id = p.specialtyId AND c2.isActive = true AND c2.isDeleted = false
        WHERE p.id = :protocolId AND p.isDeleted = false
    """
    )
    fun findByIdAndIsDeletedFalse(protocolId: Long): ProtocolDTO

    fun findByIsActiveTrueAndIsDeletedFalse(): List<Protocol>

    fun findBySpecialtyIdAndIsActiveTrueAndIsDeletedFalse(specialtyId: Long): Protocol

    fun findByTypeIdAndIsActiveTrueAndIsDeletedFalse(typeId: Long): List<Protocol>
}