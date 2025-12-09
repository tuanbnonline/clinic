package vn.vietlife.adminservice.business.protocol.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.repository.ICategoryRepository
import vn.vietlife.adminservice.business.protocol.dto.response.PrescribedServiceDTO
import vn.vietlife.adminservice.business.protocol.dto.response.ServiceComboDetailDTO
import vn.vietlife.adminservice.business.protocol.entity.ServiceComboDetail
import java.util.*

interface ServiceComboDetailRepository : ICategoryRepository<ServiceComboDetail> {
    @Query(
        """
        SELECT scd FROM ServiceComboDetail scd
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<ServiceComboDetail>

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.protocol.dto.response.ServiceComboDetailDTO(scd, s,sg) FROM ServiceComboDetail scd
            LEFT JOIN ServiceCombo sc ON scd.comboId = sc.id AND sc.isDeleted = false AND sc.isActive = true
            JOIN Service s ON scd.serviceId = s.id AND s.isDeleted = false AND s.isActive = true
            JOIN ServiceGroup sg ON sg.id = s.serviceGroupId AND sg.isDeleted = false AND sg.isActive = true
        WHERE scd.isDeleted = false AND scd.isActive = true AND sc.id = :comboId
        """
    )
    fun findByCombo(comboId: UUID): List<ServiceComboDetailDTO>

    fun findByComboIdAndIsActiveTrueAndIsDeletedFalse(comboId: UUID): List<ServiceComboDetail>

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.protocol.dto.response.PrescribedServiceDTO(s, scd, sd, saf) 
        FROM ServiceComboDetail scd
            LEFT JOIN Service s ON scd.serviceId = s.id AND s.isDeleted = false AND s.isActive = true
            LEFT JOIN ServiceDept sd ON sd.serviceId = s.id AND sd.isDeleted = false AND s.isActive = true
            LEFT JOIN ServiceAdditionalFee saf ON s.id = saf.serviceId AND saf.isDeleted = false AND saf.isActive = true
        WHERE scd.isDeleted = false AND scd.isActive = true AND scd.comboId = :comboId
        """
    )
    fun findPrescribedServiceByCombo(comboId: UUID): List<PrescribedServiceDTO>
}