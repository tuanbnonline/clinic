package vn.vietlife.adminservice.business.protocol.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.repository.ICategoryRepository
import vn.vietlife.adminservice.business.protocol.dto.response.ServiceComboDetailDTO
import vn.vietlife.adminservice.business.protocol.entity.ServiceComboDetail

interface ServiceComboDetailRepository : ICategoryRepository<ServiceComboDetail> {
    @Query(
        """
        SELECT scd FROM ServiceComboDetail scd
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<ServiceComboDetail>

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.protocol.dto.response.ServiceComboDetailDTO(scd, s) FROM ServiceComboDetail scd
            LEFT JOIN ServiceCombo sc ON scd.comboId = sc.id AND sc.isDeleted = false AND sc.isActive = true
            LEFT JOIN Service s ON scd.serviceId = s.id AND sc.isDeleted = false AND sc.isActive = true
        WHERE scd.isDeleted = false AND scd.isActive = true
    """
    )
    fun findByCombo(comboId: Long): List<ServiceComboDetailDTO>

    fun findByComboIdAndIsActiveTrueAndIsDeletedFalse(comboId: Long): List<ServiceComboDetail>
}