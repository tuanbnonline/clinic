package vn.vietlife.paraclinicalservice.lab.result

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.paraclinicalservice.business.entity.ServiceResultHeader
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
}