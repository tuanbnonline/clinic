package vn.vietlife.adminservice.business.protocol.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.repository.ICategoryRepository
import vn.vietlife.adminservice.business.protocol.entity.ProtocolConfg

interface ProtocolConfigRepository : ICategoryRepository<ProtocolConfg> {
    @Query("""
        SELECT pc FROM ProtocolConfg pc
    """)
    override fun search(searchModel: SearchModel, pageable: Pageable): Page<ProtocolConfg>

    fun findByProtocolIdAndIsActiveTrueAndIsDeletedFalse(protocolId: Long): List<ProtocolConfg>
}