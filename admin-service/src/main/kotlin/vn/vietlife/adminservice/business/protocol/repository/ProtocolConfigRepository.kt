package vn.vietlife.adminservice.business.protocol.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.repository.ICategoryRepository
import vn.vietlife.adminservice.business.protocol.entity.ProtocolConfig
import java.util.*

interface ProtocolConfigRepository : ICategoryRepository<ProtocolConfig> {
    @Query(
        """
        SELECT pc FROM ProtocolConfig pc
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<ProtocolConfig>

    fun findByProtocolIdAndIsActiveTrueAndIsDeletedFalseOrderByOrderNum(protocolId: UUID): List<ProtocolConfig>
}