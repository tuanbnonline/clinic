package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.LisServiceSearchRequest
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.ServiceDTO
import vn.vietlife.adminservice.business.category.dto.response.ServiceInfor
import vn.vietlife.adminservice.business.category.dto.response.service.ServicePriceDTO
import vn.vietlife.adminservice.business.category.entity.Service
import vn.vietlife.adminservice.business.protocol.dto.response.ServiceUnitDTO
import java.util.*


@Repository
interface ServiceRepository : ICategoryHasCodeRepository<Service> {

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.ServiceDTO(
        s,sg,c1.name,c2.name,c3.name,st,accGroup,clinicGroup
        )
        from Service s
            left join ServiceGroup sg on sg.id = s.serviceGroupId and sg.isActive = true and sg.isDeleted = false
            left join Category st on st.id = sg.typeId and st.isActive = true and st.isDeleted = false
            left join Category c1 on s.unit = c1.id and c1.isActive = true and c1.isDeleted = false
            left join Category c2 on s.typeProcedureSurgery = c2.id and c2.isActive = true and c2.isDeleted = false
            left join Category c3 on s.speciality = c3.id and c3.isActive = true and c3.isDeleted = false
            left join Category accGroup on s.accountingReportGroup = accGroup.id and accGroup.isActive = true and accGroup.isDeleted = false
            left join Category clinicGroup on s.clinicalReportGroup = clinicGroup.id and clinicGroup.isActive = true and clinicGroup.isDeleted = false
        where 
        
         (coalesce(:#{#searchModel.name},null) is null or unaccent(s.name) like concat('%',unaccent(:#{#searchModel.name}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or unaccent(s.code) like concat('%',unaccent(:#{#searchModel.code}),'%'))
        
        and (coalesce(:#{#searchModel.serviceGroupId},null) is null or s.serviceGroupId = :#{#searchModel.serviceGroupId})
        and (coalesce(:#{#searchModel.groupCode},null) is null or lower(sg.code) like concat('%',unaccent(:#{#searchModel.groupCode}),'%'))
        
        AND (:#{#searchModel.groupCodes.isEmpty()} = TRUE OR sg.code IN :#{#searchModel.groupCodes} )
        
        and (coalesce(:#{#searchModel.isActive},null) is null or s.isActive = :#{#searchModel.isActive})
        and (coalesce(:#{#searchModel.keyword},null) is null 
                or unaccent(s.name) like concat('%',unaccent(:#{#searchModel.keyword}),'%')
                or unaccent(sg.name) like concat('%',unaccent(:#{#searchModel.keyword}),'%')
                or lower(s.code) like concat('%',unaccent(:#{#searchModel.keyword}),'%')
            )
        and (coalesce(:#{#searchModel.typeId},null) is null or sg.typeId = :#{#searchModel.typeId})
        and (coalesce(:#{#searchModel.id},null) is null or s.id = :#{#searchModel.id})
        and s.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<ServiceDTO>

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.ServiceDTO(
        s,sg,c1.name,c2.name, c3.name
        )
        from Service s
            left join ServiceGroup sg on sg.id = s.serviceGroupId and sg.isActive = true and sg.isDeleted = false
            left join Category c1 on s.unit = c1.id and c1.isActive = true and c1.isDeleted = false
            left join Category c2 on s.typeProcedureSurgery = c2.id and c2.isActive = true and c2.isDeleted = false
            left join Category c_type on c_type.id=sg.typeId and sg.isActive = true and sg.isDeleted = false
            left join Category c3 on s.speciality = c3.id and c3.isActive = true and c3.isDeleted = false
        where 
        
         (coalesce(:#{#searchModel.name},null) is null or unaccent(s.name) like concat('%',unaccent(:#{#searchModel.name}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(s.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        
        and (coalesce(:#{#searchModel.serviceGroupId},null) is null or s.serviceGroupId = :#{#searchModel.serviceGroupId})
        and (coalesce(:#{#searchModel.groupCode},null) is null or lower(sg.code) like concat('%',lower(:#{#searchModel.groupCode}),'%'))
        
        AND (:#{#searchModel.groupCodes.isEmpty()} = TRUE OR sg.code IN :#{#searchModel.groupCodes} )
        
        and (coalesce(:#{#searchModel.isActive},null) is null or s.isActive = :#{#searchModel.isActive})
        and (coalesce(:#{#searchModel.keyword},null) is null 
                or unaccent(s.name) like concat('%',lower(function('unaccent', cast(:#{#searchModel.keyword} as text))),'%')
                or lower(s.code) like concat('%',lower(:#{#searchModel.keyword}),'%')
            )
        and (coalesce(:#{#searchModel.typeId},null) is null or sg.typeId = :#{#searchModel.typeId})
        and (coalesce(:#{#searchModel.isLis},null) is null or s.isLis = :#{#searchModel.isLis})
        and (coalesce(:#{#searchModel.typeCode},null) is null or c_type.code = :#{#searchModel.typeCode})
        and s.isDeleted = false
    """
    )
    fun search(searchModel: LisServiceSearchRequest, pageable: Pageable): Page<ServiceDTO>

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.service.ServicePriceDTO(s, null , spd)
        FROM Service s
            LEFT JOIN ServiceCombo sc ON sc.id = :serviceComboId AND sc.isActive = true and sc.isDeleted = false
            LEFT JOIN ServicePriceDetail spd ON s.id = spd.serviceId AND spd.typePriceId = sc.servicePriceType
        WHERE s.isActive = true AND s.isDeleted = false
            AND sc.siteId = :siteId AND spd.siteId = :siteId
    """
    )
    fun findServicePrice(serviceComboId: UUID, siteId: UUID): List<ServicePriceDTO>

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.protocol.dto.response.ServiceUnitDTO(s, sg, c)
        FROM Service s
            LEFT JOIN ServiceGroup sg on sg.id = s.serviceGroupId and sg.isActive = true and sg.isDeleted = false
            LEFT JOIN Category c on s.unit = c.id and c.isActive = true and c.isDeleted = false
        WHERE s.isActive = true AND s.isDeleted = false
    """
    )
    fun findServicesUnit(): List<ServiceUnitDTO>

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.service.ServicePriceDTO(s, sg, spd)
        FROM Service s
            LEFT JOIN CustomerPriceService cps ON cps.customerType = :registerTypeId AND cps.isDefault = TRUE 
            LEFT JOIN ServiceGroup sg ON sg.id = s.serviceGroupId AND sg.isActive = true AND sg.isDeleted = false
            JOIN ServicePriceDetail spd ON s.id = spd.serviceId AND spd.siteId = :siteId AND spd.typePriceId = cps.priceType
        WHERE s.isActive = true AND s.isDeleted = false
        ORDER BY s.orderNum
    """
    )
    fun findServicePriceByGroup(registerTypeId: UUID, siteId: UUID): List<ServicePriceDTO>

    @Query(
        """
        SELECT s FROM Service s
        WHERE (s.speciality = :specialityId OR s.speciality IS NULL)
            AND s.isDeleted = false AND s.isActive = true 
    """
    )
    fun findBySpeciality(specialityId: UUID): List<Service>

    @Query(
        """
        SELECT s.code
        FROM Service s
        WHERE s.code LIKE CONCAT(:code, '%') AND s.isDeleted = false
    """
    )
    fun findExistCodeLike(code: String): List<String>

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.ServiceDTO(
            s,sg,unit.name,typeSurgery.name,'',serviceType
        )
        from Service s
            left join ServiceGroup sg on sg.id = s.serviceGroupId and sg.isActive = true and sg.isDeleted = false 
            left join Category serviceType on serviceType.id = sg.typeId and serviceType.isActive = true and serviceType.isDeleted = false
            left join Category unit on s.unit = unit.id and unit.isActive = true and unit.isDeleted = false
            left join Category typeSurgery on s.typeProcedureSurgery = typeSurgery.id and typeSurgery.isActive = true and typeSurgery.isDeleted = false
        where s.id = :id
    """
    )
    fun findByIdDetail(id: UUID): ServiceDTO?

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.ServiceDTO(
            s,sg,unit.name,typeSurgery.name,'',serviceType
        )
        from Service s
            left join ServiceGroup sg on sg.id = s.serviceGroupId and sg.isActive = true and sg.isDeleted = false 
            left join Category serviceType on serviceType.id = sg.typeId and serviceType.isActive = true and serviceType.isDeleted = false
            left join Category unit on s.unit = unit.id and unit.isActive = true and unit.isDeleted = false
            left join Category typeSurgery on s.typeProcedureSurgery = typeSurgery.id and typeSurgery.isActive = true and typeSurgery.isDeleted = false
        where s.id IN (:ids)
    """
    )
    fun findByIdsDetail(ids: List<UUID>): List<ServiceDTO>

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.ServiceDTO(
            s, sg, '', '','', c
        ) FROM Service s
            LEFT JOIN ServiceGroup  sg ON sg.id = s.serviceGroupId AND sg.isActive = true and sg.isDeleted = false
            LEFT JOIN Category c ON c.id = sg.typeId AND c.isActive = true and c.isDeleted = false
        WHERE c.code = :examinationCode AND s.isActive = true AND s.isDeleted = false
    """
    )
    fun getExaminationServices(examinationCode: String): List<ServiceDTO>

    fun findAllByIdIn(ids: List<UUID>): List<Service>


    fun findByIsActiveTrueAndIsDeletedFalse(): List<Service>

    @Query(
        value = """
            SELECT MAX(CAST(SUBSTRING(code, 3) AS INTEGER))
            FROM system.sys_service
            WHERE code ~ '^SE[0-9]{5}$'
        """,
        nativeQuery = true
    )
    fun findMaxCodeNumber(): Int?

    @Query(
        """
        SELECT s FROM Service s
            JOIN ServiceGroup sg ON sg.id = s.serviceGroupId AND sg.isDeleted = FALSE AND sg.isActive = TRUE
        WHERE sg.id = :serviceGroupId
    """
    )
    fun findByServiceGroupId(serviceGroupId: UUID): List<Service>

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.ServiceDTO(
        s,sg,c1.name,c2.name,c3.name,st
        )
        from Service s
            left join ServiceGroup sg on sg.id = s.serviceGroupId and sg.isActive = true and sg.isDeleted = false
            left join Category st on st.id = sg.typeId and st.isActive = true and st.isDeleted = false
            left join Category c1 on s.unit = c1.id and c1.isActive = true and c1.isDeleted = false
            left join Category c2 on s.typeProcedureSurgery = c2.id and c2.isActive = true and c2.isDeleted = false
            left join Category c3 on s.speciality = c3.id and c3.isActive = true and c3.isDeleted = false
            left join ServicePriceDetail spd on spd.serviceId = s.id and spd.typePriceId = :#{#searchModel.priceType} and spd.siteId = :siteId
        where 
        
         (coalesce(:#{#searchModel.name},null) is null or unaccent(s.name) like concat('%',unaccent(:#{#searchModel.name}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or unaccent(s.code) like concat('%',unaccent(:#{#searchModel.code}),'%'))
        
        and (coalesce(:#{#searchModel.serviceGroupId},null) is null or s.serviceGroupId = :#{#searchModel.serviceGroupId})
        and (coalesce(:#{#searchModel.groupCode},null) is null or lower(sg.code) like concat('%',unaccent(:#{#searchModel.groupCode}),'%'))
        
        AND (:#{#searchModel.groupCodes.isEmpty()} = TRUE OR sg.code IN :#{#searchModel.groupCodes} )
        
        and (coalesce(:#{#searchModel.isActive},null) is null or s.isActive = :#{#searchModel.isActive})
        and (coalesce(:#{#searchModel.keyword},null) is null 
                or unaccent(s.name) like concat('%',unaccent(:#{#searchModel.keyword}),'%')
                or unaccent(sg.name) like concat('%',unaccent(:#{#searchModel.keyword}),'%')
                or lower(s.code) like concat('%',unaccent(:#{#searchModel.keyword}),'%')
            )
        and (coalesce(:#{#searchModel.typeId},null) is null or sg.typeId = :#{#searchModel.typeId})
        and (coalesce(:#{#searchModel.id},null) is null or s.id = :#{#searchModel.id})
        and s.isDeleted = false
        and spd.price is not null
    """
    )
    fun searchHasPrice(searchModel: SearchModel, pageable: Pageable, siteId: UUID): Page<ServiceDTO>

    @Query(
        """
        SELECT s FROM Service s
            JOIN ServiceGroup sg ON sg.id = s.serviceGroupId AND sg.isDeleted = FALSE AND sg.isActive = TRUE
            JOIN Category c ON sg.typeId = c.id AND c.isDeleted = false AND c.isActive = TRUE
        WHERE c.code = :serviceTypeCode AND (unaccent(s.code) ILIKE unaccent(:keyword) OR unaccent(s.name) ILIKE unaccent(:keyword))
    """
    )
    fun findByServiceTypeCode(keyword: String, serviceTypeCode: String): List<Service>

    @Query(
        """
        SELECT ss.code         AS serviceID,
            ss.name         AS serviceName
        FROM system.sys_service ss
        WHERE ss.is_deleted = FALSE
        AND ss.is_active = TRUE
        AND ss.is_pacs = TRUE
    """, nativeQuery = true
    )
    fun getListServiceToPacs(): List<ServiceInfor>
}