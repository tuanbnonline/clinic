package vn.vietlife.paraclinicalservice.lab.result

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.core.constant.ServiceType
import vn.vietlife.paraclinicalservice.business.entity.ServiceResultHeader
import vn.vietlife.paraclinicalservice.lab.material_use.dto.request.SearchServiceUnregisteredMaterialUsedRequest
import vn.vietlife.paraclinicalservice.lab.material_use.dto.response.ServiceUnregisteredMaterialUsedProjection
import vn.vietlife.paraclinicalservice.lab.material_use.dto.response.TestResultMaterialUsedItemsProjection
import vn.vietlife.paraclinicalservice.lab.material_use.dto.response.TestResultMaterialUsedProjection
import java.util.*

interface ServiceTestResultRepository : JpaRepository<ServiceResultHeader, UUID> {
    @Query(
        """
        SELECT * FROM (
        SELECT 
            hsrh.id AS resultHeaderId,
            hsrh.code AS resultHeaderCode,
            hsrh.status AS resultHeaderStatus,
            hs.sid AS sid,
            hs.collected_at AS collectedAt,
            hp.code AS pid,
            hp.full_name AS patientName,
            hp.phone_number AS phoneNumber,
            ssg.id AS serviceGroupId,
            ssg.code AS serviceGroupCode,
            ssg.name AS serviceGroupName,
            NULL::uuid AS serviceId,
            NULL::text AS serviceName,
            hro.register_order_number AS registerOrderNumber,
            hro.reg_num AS registerCode,
            hro.register_id AS registerId,
            hro.created_at AS orderAt,
            hs.estimate_at AS estimateAt,
            'ROUTINE' AS type
        FROM hms.service_result_header hsrh
        LEFT JOIN hms.specimen hs ON hs.register_order_id = hsrh.register_order_id AND hs.is_deleted = FALSE AND hs.is_active = TRUE
        LEFT JOIN hms.register_order hro ON hro.id=hs.register_order_id AND hro.is_deleted = FALSE AND hro.is_active = TRUE
        LEFT JOIN system.sys_service_group ssg ON ssg.id=hro.service_group_id AND ssg.is_deleted = FALSE AND ssg.is_active = TRUE
        LEFT JOIN hms.patient hp ON hp.id=hro.patient_id AND hp.is_deleted = FALSE AND hp.is_active = TRUE
        WHERE 
             (coalesce(:#{#searchModel.toCollectedAt},null) is null or DATE(hs.collected_at) <= :#{#searchModel.toCollectedAt} )

            AND (coalesce(:#{#searchModel.fromCollectedAt},null) is null or DATE(hs.collected_at) >= :#{#searchModel.fromCollectedAt} )

            AND (coalesce(:#{#searchModel.patientName},null) is null or lower(unaccent(hp.full_name)) like concat('%',lower(unaccent(:#{#searchModel.patientName})),'%') )

            AND (coalesce(:#{#searchModel.sid},null) is null or lower(hs.sid) like concat('%',lower(:#{#searchModel.sid}),'%') )

            AND (coalesce(:#{#searchModel.registerCode},null) is null or lower(hro.reg_num) like concat('%',lower(:#{#searchModel.registerCode}),'%') )

            AND (coalesce(:#{#searchModel.registerOrderNumber},null) is null or lower(hsrh.register_order_number) like concat('%',lower(:#{#searchModel.registerOrderNumber}),'%') )

            AND (coalesce(:#{#searchModel.resultHeaderCode},null) is null or lower(hsrh.code) like concat('%',lower(:#{#searchModel.resultHeaderCode}),'%') )

            AND (:#{#searchModel.serviceGroupCodes.isEmpty()} OR (ssg.code IN :#{#searchModel.serviceGroupCodes} AND ssg.code IN :routineServiceGroups))

            AND (:#{#searchModel.resultHeaderStatuses.length == 0 } = TRUE 
                        OR hsrh.status = ANY(CAST(:#{#searchModel.resultHeaderStatuses} AS hms.cls_service_result_header_status[]))
                    )
            AND hro.is_out_service = :#{#searchModel.isOutService}
            AND hsrh.is_sent_out = :#{#searchModel.isOutService}
            AND hsrh.is_deleted = FALSE AND hsrh.is_active = TRUE
        
            UNION ALL
        
        SELECT
            hcsrh.id AS resultHeaderId,
            hcsrh.code AS resultHeaderCode,
            hcsrh.status AS resultHeaderStatus,
            hs.sid AS sid,
            hs.collected_at AS collectedAt,
            hp.code AS pid,
            hp.full_name AS patientName,
            hp.phone_number AS phoneNumber,
            ssg.id AS serviceGroupId,
            ssg.code AS serviceGroupCode,
            ssg.name AS serviceGroupName,
            ss.id AS serviceId,
            ss.name AS serviceName,
            hro.register_order_number AS registerOrderNumber,
            hro.reg_num AS registerCode,
            hro.register_id AS registerId,
            hro.created_at AS orderAt,
            hs.estimate_at AS estimateAt,
            'OTHER' AS type
        FROM hms.service_result_header hcsrh
        LEFT JOIN hms.specimen hs ON hs.register_order_id = hcsrh.register_order_id AND hs.is_deleted=FALSE AND hs.is_active=TRUE
        LEFT JOIN hms.register_order hro ON hro.id=hcsrh.register_order_id AND hro.is_deleted = FALSE AND hro.is_active = TRUE
        LEFT JOIN hms.register_service hrs ON hrs.id=hcsrh.register_service_id AND hrs.is_deleted = FALSE AND hrs.is_active = TRUE
        LEFT JOIN hms.patient hp ON hp.id=hro.patient_id AND hp.is_deleted = FALSE AND hp.is_active = TRUE
        LEFT JOIN system.sys_service ss ON ss.id=hrs.service_id AND ss.is_deleted = FALSE AND ss.is_active = TRUE
        LEFT JOIN system.sys_service_group ssg ON ssg.id=ss.service_group_id AND ssg.is_deleted = FALSE AND ssg.is_active = TRUE
        WHERE 
             (coalesce(:#{#searchModel.toCollectedAt},null) is null or DATE(hs.collected_at) <= :#{#searchModel.toCollectedAt} )
            AND (coalesce(:#{#searchModel.fromCollectedAt},null) is null or DATE(hs.collected_at) >= :#{#searchModel.fromCollectedAt} )
            AND (coalesce(:#{#searchModel.sid},null) is null or lower(unaccent(hs.sid)) like concat('%',lower(unaccent(:#{#searchModel.sid})),'%') )
            AND (coalesce(:#{#searchModel.patientName},null) is null or lower(unaccent(hp.full_name)) like concat('%',lower(unaccent(:#{#searchModel.patientName})),'%') )
            AND (coalesce(:#{#searchModel.registerCode},null) is null or lower(hrs.reg_num) like concat('%',lower(:#{#searchModel.registerCode}),'%') )
            AND (coalesce(:#{#searchModel.registerOrderNumber},null) is null or lower(hcsrh.register_order_number) like concat('%',lower(:#{#searchModel.registerOrderNumber}),'%') )
            AND (coalesce(:#{#searchModel.resultHeaderCode},null) is null or lower(hcsrh.code) like concat('%',lower(:#{#searchModel.resultHeaderCode}),'%') )
            AND (:#{#searchModel.serviceGroupCodes.isEmpty()} OR (ssg.code IN :#{#searchModel.serviceGroupCodes} AND ssg.code IN :otherServiceGroups))
            
            AND (:#{#searchModel.resultHeaderStatuses.length == 0 } = TRUE 
                        OR hcsrh.status = ANY(CAST(:#{#searchModel.resultHeaderStatuses} AS hms.cls_service_result_header_status[]))
                    )
            AND hro.is_out_service = false
            AND hcsrh.is_sent_out = false
            AND hcsrh.is_deleted = FALSE AND hcsrh.is_active = TRUE
        ) str
        ORDER BY collectedAt DESC, orderAt DESC 
    """, countQuery = """
                SELECT COUNT(*) FROM (
            SELECT hsrh.id 
            FROM hms.service_result_header hsrh
        LEFT JOIN hms.specimen hs ON hs.register_order_id = hsrh.register_order_id AND hs.is_deleted = FALSE AND hs.is_active = TRUE
        LEFT JOIN hms.register_order hro ON hro.id=hs.register_order_id AND hro.is_deleted = FALSE AND hro.is_active = TRUE
        LEFT JOIN system.sys_service_group ssg ON ssg.id=hro.service_group_id AND ssg.is_deleted = FALSE AND ssg.is_active = TRUE
        LEFT JOIN hms.patient hp ON hp.id=hro.patient_id AND hp.is_deleted = FALSE AND hp.is_active = TRUE
        WHERE 
             (coalesce(:#{#searchModel.toCollectedAt},null) is null or DATE(hs.collected_at) <= :#{#searchModel.toCollectedAt} )

            AND (coalesce(:#{#searchModel.fromCollectedAt},null) is null or DATE(hs.collected_at) >= :#{#searchModel.fromCollectedAt} )

            AND (coalesce(:#{#searchModel.patientName},null) is null or lower(unaccent(hp.full_name)) like concat('%',lower(unaccent(:#{#searchModel.patientName})),'%') )

            AND (coalesce(:#{#searchModel.sid},null) is null or lower(hs.sid) like concat('%',lower(:#{#searchModel.sid}),'%') )

            AND (coalesce(:#{#searchModel.registerCode},null) is null or lower(hro.reg_num) like concat('%',lower(:#{#searchModel.registerCode}),'%') )

            AND (coalesce(:#{#searchModel.registerOrderNumber},null) is null or lower(hsrh.register_order_number) like concat('%',lower(:#{#searchModel.registerOrderNumber}),'%') )

            AND (coalesce(:#{#searchModel.resultHeaderCode},null) is null or lower(hsrh.code) like concat('%',lower(:#{#searchModel.resultHeaderCode}),'%') )

            AND (:#{#searchModel.serviceGroupCodes.isEmpty()} OR (ssg.code IN :#{#searchModel.serviceGroupCodes} AND ssg.code IN :routineServiceGroups))

            AND (:#{#searchModel.resultHeaderStatuses.length == 0 } = TRUE 
                        OR hsrh.status = ANY(CAST(:#{#searchModel.resultHeaderStatuses} AS hms.cls_service_result_header_status[]))
                    )
            AND hro.is_out_service = :#{#searchModel.isOutService}
            AND hsrh.is_sent_out = :#{#searchModel.isOutService}
            AND hsrh.is_deleted = FALSE AND hsrh.is_active = TRUE
            UNION ALL
            SELECT hcsrh.id FROM hms.service_result_header hcsrh
        LEFT JOIN hms.specimen hs ON hs.register_order_id = hcsrh.register_order_id AND hs.is_deleted=FALSE AND hs.is_active=TRUE
        LEFT JOIN hms.register_order hro ON hro.id=hcsrh.register_order_id AND hro.is_deleted = FALSE AND hro.is_active = TRUE
        LEFT JOIN hms.register_service hrs ON hrs.id=hcsrh.register_service_id AND hrs.is_deleted = FALSE AND hrs.is_active = TRUE
        LEFT JOIN hms.patient hp ON hp.id=hro.patient_id AND hp.is_deleted = FALSE AND hp.is_active = TRUE
        LEFT JOIN system.sys_service ss ON ss.id=hrs.service_id AND ss.is_deleted = FALSE AND ss.is_active = TRUE
        LEFT JOIN system.sys_service_group ssg ON ssg.id=ss.service_group_id AND ssg.is_deleted = FALSE AND ssg.is_active = TRUE
        WHERE 
             (coalesce(:#{#searchModel.toCollectedAt},null) is null or DATE(hs.collected_at) <= :#{#searchModel.toCollectedAt} )
            AND (coalesce(:#{#searchModel.fromCollectedAt},null) is null or DATE(hs.collected_at) >= :#{#searchModel.fromCollectedAt} )
            AND (coalesce(:#{#searchModel.sid},null) is null or lower(unaccent(hs.sid)) like concat('%',lower(unaccent(:#{#searchModel.sid})),'%') )
            AND (coalesce(:#{#searchModel.patientName},null) is null or lower(unaccent(hp.full_name)) like concat('%',lower(unaccent(:#{#searchModel.patientName})),'%') )
            AND (coalesce(:#{#searchModel.registerCode},null) is null or lower(hrs.reg_num) like concat('%',lower(:#{#searchModel.registerCode}),'%') )
            AND (coalesce(:#{#searchModel.registerOrderNumber},null) is null or lower(hcsrh.register_order_number) like concat('%',lower(:#{#searchModel.registerOrderNumber}),'%') )
            AND (coalesce(:#{#searchModel.resultHeaderCode},null) is null or lower(hcsrh.code) like concat('%',lower(:#{#searchModel.resultHeaderCode}),'%') )
            AND (:#{#searchModel.serviceGroupCodes.isEmpty()} OR (ssg.code IN :#{#searchModel.serviceGroupCodes} AND ssg.code IN :otherServiceGroups))
            
            AND (:#{#searchModel.resultHeaderStatuses.length == 0 } = TRUE 
                        OR hcsrh.status = ANY(CAST(:#{#searchModel.resultHeaderStatuses} AS hms.cls_service_result_header_status[]))
                    )
            AND hro.is_out_service = false
            AND hcsrh.is_sent_out = false
            AND hcsrh.is_deleted = FALSE AND hcsrh.is_active = TRUE
        ) c        
    """, nativeQuery = true
    )
    fun findServiceTestResults(
        searchModel: ServiceTestResultSearch,
        routineServiceGroups: List<String>,
        otherServiceGroups: List<String>,
        pageable: Pageable
    ): Page<ServiceTestResultSearchResponse>


    @Query(
        """
        select s.id as serviceId,
                s.name as serviceName,
                s.code as serviceCode,
                sum(rs.quantity) as count
        from hms.register_service rs
            join system.sys_service s on rs.service_id = s.id and s.is_deleted = false
            join system.sys_service_group sg on sg.id = s.service_group_id and sg.is_deleted = false
            join system.sys_category type on sg.type_id = type.id 
        where rs.is_deleted = false and rs.is_active = true
        and (coalesce(:#{#serviceType},null) is null or type.code = :#{#serviceType.code})
        and (coalesce(:#{#search.fromDate},null) is null or rs.created_at::date >= :#{#search.fromDate})
        and (coalesce(:#{#search.toDate},null) is null or rs.created_at::date <= :#{#search.toDate})
        and (coalesce(:#{#search.serviceId},null) is null or rs.service_id = :#{#search.serviceId})
        group by rs.service_id,s.id
    """, nativeQuery = true
    )
    fun getServiceUnregisteredMaterialUsed(
        search: SearchServiceUnregisteredMaterialUsedRequest,
        serviceType: ServiceType? = null,
        pageable: Pageable
    ): Page<ServiceUnregisteredMaterialUsedProjection>


    @Query(
        """
        select 
             r.code as registerCode,
             pa.full_name as patientName,
             ro.register_order_number as registerOrderCode,
             srh.status as serviceHeaderStatus,
             srh.code as serviceResultHeaderCode,
             srh.id as serviceResultHeaderId,
             srh.signed_at as serviceResultHeaderSignAt,
             srh.signed_by as serviceResultHeaderSignBy,
             emp.full_name as serviceResultHeaderSignByName,
             psd.code as stockDocumentCode
        from hms.service_result_header srh
            join hms.register_service rs on srh.register_service_id = rs.id and rs.is_deleted = false
            join hms.register_order ro on srh.register_order_id = ro.id and ro.is_deleted = false
            join hms.register r on r.id = ro.register_id and r.is_deleted = false
            join hms.patient pa on pa.id = r.patient_id and pa.is_deleted = false
            left join system.sys_employee emp on emp.id = srh.signed_by and emp.is_deleted = false
            left join hms.cls_materials_used mu on mu.result_header_id = srh.id
            left join hms.pharma_stock_document psd on mu.stock_document = psd.id and psd.is_deleted = false
        where rs.service_id = :#{#search.serviceId}
        and (coalesce(:#{#search.fromDate},null) is null or rs.created_at::date >= :#{#search.fromDate})
        and (coalesce(:#{#search.toDate},null) is null or rs.created_at::date <= :#{#search.toDate})
    """, nativeQuery = true
    )
    fun getTestResultMaterialUsed(
        search: SearchServiceUnregisteredMaterialUsedRequest,
    ): List<TestResultMaterialUsedProjection>

    @Query(
        """
        select 
             pharmaId,
             pharmaCode,
             pharmaName,
             unitId,
             unitName,
             sum(quantityBase) as quantityBase,
             sum(quantity) as quantity,
             1 as count,
             sum(totalQuantityBase) as totalQuantityBase,
            sum(totalQuantity) as totalQuantity
        from (
            select 
                mud.pharma_id as pharmaId,
                p.code as pharmaCode,
                p.name as pharmaName,
                mud.unit as unitId,
                unit.name as unitName,
                mud.quantity_base as quantityBase,
                mud.quantity as quantity,
                mud.quantity_base as totalQuantityBase,
                mud.quantity as totalQuantity
            from hms.cls_materials_used mu
                join hms.cls_materials_used_dt mud on mu.id = mud.cls_material_id
                left join system.sys_pharma p on mud.pharma_id = p.id and p.is_deleted = false
                left join system.sys_category unit on mud.unit = unit.id and p.is_deleted = false
            where mu.result_header_id = :serviceResultHeaderId
        ) temp
        group by pharmaId,pharmaCode,pharmaName,unitId,unitName
        
    """, nativeQuery = true
    )
    fun getMaterialUsedByServiceResultHeader(serviceResultHeaderId: UUID): List<TestResultMaterialUsedItemsProjection>
}