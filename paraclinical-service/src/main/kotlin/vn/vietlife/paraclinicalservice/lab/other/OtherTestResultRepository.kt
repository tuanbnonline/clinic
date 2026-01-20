package vn.vietlife.paraclinicalservice.lab.other

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.paraclinicalservice.business.entity.ServiceResultHeader
import vn.vietlife.paraclinicalservice.lab.out_service.OutServiceSearch
import vn.vietlife.paraclinicalservice.lab.out_service.OutServiceSearchResponse
import vn.vietlife.paraclinicalservice.lab.complete.CompleteServiceSearch
import vn.vietlife.paraclinicalservice.lab.complete.CompleteServiceSearchResponse
import vn.vietlife.paraclinicalservice.lab.history.TestResultHistorySearch
import vn.vietlife.paraclinicalservice.lab.history.TestResultHistorySearchResponse
import java.util.UUID

@Repository
interface OtherTestResultRepository : JpaRepository<ServiceResultHeader, UUID> {
    @Query(
        """
        SELECT
            hcsrh.id AS resultHeaderId,
            hcsrh.code AS resultHeaderCode,
            hcsrh.status AS resultHeaderStatus,
            hro.register_order_number AS registerOrderNumber,
            hro.reg_num AS registerCode,
            hp.code AS pid,
            hp.full_name AS patientName,
            ss.id AS serviceId,
            ss.name AS serviceName,
            ssg.id AS serviceGroupId,
            ssg.code AS serviceGroupCode,
            hs.collected_at AS collectedAt,
            hs.sid AS sid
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
            AND (:#{#searchModel.serviceGroupCodes.isEmpty()} OR ssg.code IN :#{#searchModel.serviceGroupCodes} )
            
            AND (:#{#searchModel.resultHeaderStatuses.length == 0 } = TRUE 
                        OR hcsrh.status = ANY(CAST(:#{#searchModel.resultHeaderStatuses} AS hms.cls_service_result_header_status[]))
                    )
            AND hro.is_out_service = :isOutService
            AND hcsrh.is_sent_out = :isOutService
            AND hcsrh.is_deleted = FALSE AND hcsrh.is_active = TRUE
        ORDER BY hs.collected_at DESC
    """, nativeQuery = true
    )
    fun searchOtherServiceResult(
        searchModel: OtherTestResultSearch,
        isOutService: Boolean,
        pageable: Pageable
    ): Page<OtherResultSearchResponse>
}