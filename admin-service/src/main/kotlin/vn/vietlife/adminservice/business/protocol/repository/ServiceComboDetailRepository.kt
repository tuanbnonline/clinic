package vn.vietlife.adminservice.business.protocol.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.repository.ICategoryRepository
import vn.vietlife.adminservice.business.protocol.entity.ServiceComboDetail

interface ServiceComboDetailRepository : ICategoryRepository<ServiceComboDetail> {
    @Query("""
        SELECT scd FROM ServiceComboDetail scd
    """)
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<ServiceComboDetail>

    fun findByComboIdAndIsActiveTrueAndIsDeletedFalse(protocolId: Long): List<ServiceComboDetail>
}