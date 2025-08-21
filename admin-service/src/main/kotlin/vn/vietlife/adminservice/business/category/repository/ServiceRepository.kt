package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.ServiceDTO
import vn.vietlife.adminservice.business.category.dto.response.service.ServicePriceDTO
import vn.vietlife.adminservice.business.category.entity.Service
import vn.vietlife.adminservice.business.protocol.dto.response.ServiceUnitDTO
import java.util.*


@Repository
interface ServiceRepository : ICategoryHasCodeRepository<Service> {

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.ServiceDTO(
        s,sg,c1.name,c2.name
        )
        FROM Service s
            LEFT JOIN ServiceGroup sg ON sg.id = s.serviceGroupId AND sg.isActive = true AND sg.isDeleted = false
            LEFT JOIN Category c1 ON s.unit = c1.id AND c1.isActive = true AND c1.isDeleted = false
            LEFT JOIN Category c2 ON s.typeProcedureSurgery = c2.id AND c2.isActive = true AND c2.isDeleted = false
        WHERE (COALESCE(:#{#searchModel.name}, NULL) IS NULL OR CAST(FUNCTION('unaccent', s.name) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#searchModel.name}, '%')))
        AND (COALESCE(:#{#searchModel.code}, NULL) IS NULL OR CAST(FUNCTION('unaccent', s.code) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#searchModel.code}, '%')))
        AND (COALESCE(:#{#searchModel.serviceGroupId}, NULL) IS NULL OR s.serviceGroupId = :#{#searchModel.serviceGroupId})
        AND (COALESCE(:#{#searchModel.isActive}, NULL) IS NULL OR s.isActive = :#{#searchModel.isActive})
        AND (COALESCE(:#{#searchModel.keyword}, NULL) IS NULL 
                OR CAST(FUNCTION('unaccent', s.name) AS STRING) ILIKE CAST(FUNCTION('unaccent', CONCAT('%', :#{#searchModel.keyword}, '%')) AS STRING)
                OR CAST(FUNCTION('unaccent', s.code) AS STRING) ILIKE CAST(FUNCTION('unaccent', CONCAT('%', :#{#searchModel.keyword}, '%')) AS STRING)
            )
        AND (COALESCE(:#{#searchModel.typeId}, NULL) IS NULL OR sg.typeId = :#{#searchModel.typeId})
        AND s.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<ServiceDTO>

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.service.ServicePriceDTO(s.id, s.code, s.name, s.serviceGroupId, spd.price)
        FROM Service s
            LEFT JOIN ServiceCombo sc ON sc.id = :serviceComboId AND sc.isActive = true AND sc.isDeleted = false
            LEFT JOIN ServicePriceDetail spd ON s.id = spd.serviceId AND spd.typePriceId = sc.servicePriceType
        WHERE s.isActive = true AND s.isDeleted = false
    """
    )
    fun findServicePrice(serviceComboId: UUID): List<ServicePriceDTO>

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.protocol.dto.response.ServiceUnitDTO(s, sg, c)
        FROM Service s
            LEFT JOIN ServiceGroup sg ON sg.id = s.serviceGroupId AND sg.isActive = true AND sg.isDeleted = false
            LEFT JOIN Category c ON s.unit = c.id AND c.isActive = true AND c.isDeleted = false
        WHERE s.isActive = true AND s.isDeleted = false
    """
    )
    fun findServicesUnit(): List<ServiceUnitDTO>

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.service.ServicePriceDTO(s.id, s.code, s.name, sg.id, spd.price)
        FROM Service s
            LEFT JOIN ServiceGroup sg ON sg.id = s.serviceGroupId AND sg.isActive = true AND sg.isDeleted = false
            LEFT JOIN ServicePriceDetail spd ON s.id = spd.serviceId AND spd.typePriceId = :priceTypeId
        WHERE s.isActive = true AND s.isDeleted = false AND s.serviceGroupId = :serviceGroupId
        ORDER BY s.orderNum
    """
    )
    fun findServicePriceByGroup(serviceGroupId: UUID, priceTypeId: UUID, pageable: Pageable): Page<ServicePriceDTO>

    @Query("""
        SELECT s FROM Service s
        WHERE (s.speciality = :specialityId OR s.speciality IS NULL)
            AND s.isDeleted = false AND s.isActive = true 
    """)
    fun findBySpeciality(specialityId: UUID): List<Service>

    @Query(
        """
        SELECT s.code
        FROM Service s
        WHERE s.code ILIKE CONCAT(:code, '%') AND s.isDeleted = false
    """
    )
    fun findExistCodeLike(code: String): List<String>

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.ServiceDTO(
            s,sg,unit.name,typeSurgery.name,serviceType
        )
        FROM Service s
            LEFT JOIN ServiceGroup sg ON sg.id =s.serviceGroupId AND sg.isActive = true AND sg.isDeleted = false 
            LEFT JOIN Category serviceType ON serviceType.id = sg.typeId AND serviceType.isActive = true AND serviceType.isDeleted = false
            LEFT JOIN Category unit ON s.unit = unit.id AND unit.isActive = true AND unit.isDeleted = false
            LEFT JOIN Category typeSurgery ON s.typeProcedureSurgery = typeSurgery.id AND typeSurgery.isActive = true AND typeSurgery.isDeleted = false
        WHERE s.id = :id
    """
    )
    fun findByIdDetail(id: UUID): ServiceDTO?

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.ServiceDTO(
            s, sg, '', '', c
        ) FROM Service s
            LEFT JOIN ServiceGroup  sg ON sg.id = s.serviceGroupId
            LEFT JOIN Category c ON c.id = sg.typeId
        WHERE c.code = :examinationCode
    """
    )
    fun getExaminationServices(examinationCode: String): List<ServiceDTO>

    fun findAllByIdIn(ids: List<UUID>): List<Service>
}