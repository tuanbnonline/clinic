package vn.vietlife.adminservice.business.protocol.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.repository.ICategoryRepository
import vn.vietlife.adminservice.business.protocol.dto.response.PrescribedServiceDTO
import vn.vietlife.adminservice.business.protocol.dto.response.ServiceTemplateDetailDTO
import vn.vietlife.adminservice.business.protocol.entity.ServiceTemplateDetail
import java.util.*

interface ServiceTemplateDetailRepository : ICategoryRepository<ServiceTemplateDetail> {
    @Query(
        """
        SELECT std FROM ServiceTemplateDetail std
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<ServiceTemplateDetail>

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.protocol.dto.response.ServiceTemplateDetailDTO(std, st, s, c, spd) FROM ServiceTemplateDetail std
            LEFT JOIN ServiceTemplate st ON std.serviceTemplateId = st.id AND st.isDeleted = false AND st.isActive = true
            LEFT JOIN Service s ON std.serviceId = s.id AND st.isDeleted = false AND st.isActive = true
            LEFT JOIN Category c ON s.unit = c.id AND c.isDeleted = false AND c.isActive = true 
            LEFT JOIN ServicePriceDetail spd ON s.id = spd.serviceId
        WHERE std.isDeleted = false AND std.isActive = true AND st.id = :templateId
    """
    )
    fun findByTemplate(templateId: UUID): List<ServiceTemplateDetailDTO>

    fun findByServiceTemplateIdAndIsActiveTrueAndIsDeletedFalse(serviceTemplateId: UUID): List<ServiceTemplateDetail>

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.protocol.dto.response.PrescribedServiceDTO(s, spd, std, sd, cps, saf) 
        FROM ServiceTemplateDetail std
            LEFT JOIN Service s ON std.serviceId = s.id AND s.isDeleted = false AND s.isActive = true
            LEFT JOIN ServicePriceDetail spd ON s.id = spd.serviceId
            LEFT JOIN ServiceDept sd ON sd.serviceId = s.id AND sd.isDeleted = false AND s.isActive = true
            LEFT JOIN CustomerPriceService cps ON spd.typePriceId = cps.priceType 
            LEFT JOIN ServiceAdditionalFee saf ON s.id = saf.serviceId AND saf.isDeleted = false AND saf.isActive = true
        WHERE std.isDeleted = false AND std.isActive = true AND std.serviceTemplateId = :templateId 
            AND cps.customerType = :registerTypeId
    """
    )
    fun findPrescribedServiceByTemplate(
        templateId: UUID,
        registerTypeId: UUID
    ): List<PrescribedServiceDTO>
}