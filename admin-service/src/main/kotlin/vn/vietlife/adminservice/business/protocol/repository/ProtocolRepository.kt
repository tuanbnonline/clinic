package vn.vietlife.adminservice.business.protocol.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.repository.ICategoryRepository
import vn.vietlife.adminservice.business.protocol.dto.response.ProtocolDTO
import vn.vietlife.adminservice.business.protocol.entity.Protocol
import java.util.*

interface ProtocolRepository : ICategoryRepository<Protocol> {
    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.protocol.dto.response.ProtocolDTO(p, c1, c2)
        FROM Protocol p
            LEFT JOIN Category c1 ON c1.id = p.typeId AND c1.isActive = true AND c1.isDeleted = false 
            LEFT JOIN Category c2 ON c2.id = p.specialtyId AND c2.isActive = true AND c2.isDeleted = false
        WHERE (COALESCE(:#{#searchModel.name}, NULL) IS NULL OR CAST(FUNCTION('unaccent', p.name) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#searchModel.name}, '%')))
            AND (COALESCE(:#{#searchModel.code}, NULL) IS NULL OR CAST(FUNCTION('unaccent', p.code) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#searchModel.code}, '%')))
            AND p.isDeleted = false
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
    fun findByIdAndIsDeletedFalse(protocolId: UUID): ProtocolDTO

    fun findByIsActiveTrueAndIsDeletedFalse(): List<Protocol>

    fun findBySpecialtyIdAndIsActiveTrueAndIsDeletedFalse(specialtyId: UUID): Protocol

    fun findByTypeIdAndIsActiveTrueAndIsDeletedFalse(typeId: UUID): List<Protocol>

    @Query(
        """
        SELECT p
        FROM Protocol p 
            JOIN ProtocolServices ps ON p.id = ps.protocolId AND ps.isDeleted = false AND ps.isActive = true 
            JOIN Service s ON ps.serviceId = s.id AND s.isDeleted = false AND s.isActive = true 
        WHERE s.id = :serviceId AND p.isDeleted = false AND p.isActive = true
    """
    )
    fun findServiceProtocols(serviceId: UUID): List<Protocol>
}