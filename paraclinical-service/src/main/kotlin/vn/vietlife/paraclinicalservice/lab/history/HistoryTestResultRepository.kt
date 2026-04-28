package vn.vietlife.paraclinicalservice.lab.history

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.paraclinicalservice.business.entity.ServiceResultHeader
import vn.vietlife.paraclinicalservice.lab.history.repository.HistoryTestResultRepositoryCustom
import vn.vietlife.paraclinicalservice.lab.out_service.LabHistoryByRegisterProjection
import vn.vietlife.paraclinicalservice.lab.out_service.OutServiceSearch
import vn.vietlife.paraclinicalservice.lab.out_service.OutServiceSearchResponse
import java.util.*

@Repository
interface HistoryTestResultRepository : JpaRepository<ServiceResultHeader, UUID>, HistoryTestResultRepositoryCustom {
    @Query(
        """
           SELECT
                hp.code AS pid,
                hp.full_name AS patientName,
                hp.year_of_birth AS yearOfBirth,
                scgd.name AS gender,
                hro.dept_order AS deptBy,
                sd_dept_order.name AS deptName,
                hro.user_order AS orderBy,
                se_user_order.full_name AS orderName,
                hcs.order_at AS orderAt,
                hro.reg_num AS registerCode,
                hro.register_order_number AS registerOrderNumber,
                hro.is_out_service AS outService,
                hcs.sid,
                hcs.collected_by AS collectedBy,
                sec.full_name AS collectedName,
                hcs.collected_at AS collectedAt,
                csrh.id AS resultHeaderId,
                csrh.status AS resultHeaderStatus,
                csrh.signed_at AS signedAt,
                csrh.signed_by AS signedBy,
                sesh.full_name AS signedName
            FROM hms.specimen hcs
            LEFT JOIN hms.service_result_header csrh ON csrh.register_order_id=hcs.register_order_id AND hcs.is_deleted=FALSE AND hcs.is_active=TRUE
            LEFT JOIN hms.register_order hro ON hro.id=csrh.register_order_id AND hro.is_deleted=FALSE AND hro.is_active=TRUE
            LEFT JOIN system.sys_department sd_dept_order ON sd_dept_order.id=hro.dept_order AND sd_dept_order.is_deleted=FALSE AND sd_dept_order.is_active=TRUE
            LEFT JOIN system.sys_employee se_user_order ON se_user_order.id=hro.user_order AND se_user_order.is_deleted=FALSE AND se_user_order.is_active=TRUE
            LEFT JOIN system.sys_employee sec ON sec.id=hcs.collected_by AND sec.is_deleted=FALSE AND sec.is_active=TRUE
            LEFT JOIN system.sys_employee sesh ON sesh.id=csrh.signed_by AND sesh.is_deleted=FALSE AND sesh.is_active=TRUE
            LEFT JOIN hms.patient hp ON hp.id=hro.patient_id AND hp.is_deleted=FALSE AND hp.is_active=TRUE
            LEFT JOIN system.sys_category scgd ON scgd.id=hp.gender AND scgd.is_deleted=FALSE AND scgd.is_active=TRUE
            LEFT JOIN system.sys_service_group ssg ON ssg.id=csrh.service_group_id AND ssg.is_deleted=FALSE AND ssg.is_active=TRUE
            WHERE
                (coalesce(:#{#searchModel.sid},null) is null or lower(hcs.sid) like concat('%',lower(:#{#searchModel.sid}),'%') )
                AND (coalesce(:#{#searchModel.registerCode},null) is null or lower(hro.reg_num) like concat('%',lower(:#{#searchModel.registerCode}),'%') )
                AND (coalesce(:#{#searchModel.registerOrderNumber},null) is null or lower(hro.register_order_number) like concat('%',lower(:#{#searchModel.registerOrderNumber}),'%') )
                AND (coalesce(:#{#searchModel.pid},null) is null or lower(hp.code) like concat('%',lower(:#{#searchModel.pid}),'%') )
                AND (coalesce(:#{#searchModel.patientName},null) is null or lower(hp.full_name) like concat('%',lower(:#{#searchModel.patientName}),'%') )
                AND (coalesce(:#{#searchModel.orderName},null) is null or lower(se_user_order.full_name) like concat('%',lower(:#{#searchModel.orderName}),'%') )
                AND (:#{#searchModel.serviceGroupCodes.isEmpty()} OR ssg.code IN :#{#searchModel.serviceGroupCodes} )
                AND (:#{#searchModel.resultHeaderStatuses.length == 0 } = TRUE 
                        OR csrh.status = ANY(CAST(:#{#searchModel.resultHeaderStatuses} AS hms.cls_service_result_header_status[]))
                    )
                AND csrh.is_deleted = false
                AND csrh.is_active = true
            
            ORDER BY hro.created_at DESC
        """, nativeQuery = true
    )
    fun searchTestResultHistory(
        searchModel: TestResultHistorySearch,
        pageable: Pageable
    ): Page<TestResultHistorySearchResponse>

    @Query(
        """
            SELECT
                hp.code AS pid,
                hp.full_name AS patientName,
                hp.date_of_birth AS dateOfBirth,
                hcs.order_at AS orderAt,
                hro.dept_order AS deptOrder,
                sd_dept_order.name AS deptOrderName,
                hro.register_order_number AS registerOrderNumber,
                hcs.sid,
                csrh.id AS resultHeaderId,
                csrh.code AS resultHeaderCode,
                csrh.status AS resultHeaderStatus,
                
                csrh.sent_by AS sentBy,
                se_sent_out_by.full_name AS sentByName,
                
                csrh.sent_out_at AS sentOutAt,
                csrh.sent_out_from AS sentOutFrom,
                sd_dept_sent_out_from.name AS sentOutFromName,
                
                csrh.sent_out_to AS sentOutTo,
                sc_dept_sent_out_to.name AS sentOutToName,
                
                csrh.received_in AS receivedIn,
                sd_dept_received_in.name AS receivedInName,
               
                csrh.reported_at AS reportedAt,
                csrh.reported_by AS reportedBy,
                se_report_by.full_name AS reportedName,
                csrh.signed_at AS signedAt,
                csrh.signed_by AS signedBy,
                se_signed_by.full_name AS signedName,
                hr.emergency as emergency
          FROM hms.service_result_header csrh
             LEFT JOIN hms.specimen hcs ON hcs.register_order_id=csrh.register_order_id AND hcs.is_deleted=FALSE AND hcs.is_active=TRUE  
             LEFT JOIN system.sys_service_group ssg ON ssg.id=csrh.service_group_id AND ssg.is_deleted=FALSE AND ssg.is_active=TRUE
             LEFT JOIN hms.register_order hro ON hro.id=csrh.register_order_id AND hro.is_deleted=FALSE AND hro.is_active=TRUE
             LEFT JOIN hms.register hr ON hr.id=hro.register_id AND hr.is_deleted=FALSE AND hr.is_active=TRUE
             LEFT JOIN system.sys_department sd_dept_order ON sd_dept_order.id=hro.dept_order AND sd_dept_order.is_deleted = FALSE AND sd_dept_order.is_active = TRUE
             LEFT JOIN system.sys_department sd_dept_sent_out_from ON sd_dept_sent_out_from.id=csrh.sent_out_from AND sd_dept_sent_out_from.is_deleted = FALSE AND sd_dept_sent_out_from.is_active = TRUE
             LEFT JOIN system.sys_category sc_dept_sent_out_to ON sc_dept_sent_out_to.id=csrh.sent_out_to AND sc_dept_sent_out_to.is_deleted=FALSE AND sc_dept_sent_out_to.is_active=TRUE
             LEFT JOIN system.sys_department sd_dept_received_in ON sd_dept_received_in.id=csrh.received_in AND sd_dept_received_in.is_deleted = FALSE AND sd_dept_received_in.is_active = TRUE
             LEFT JOIN system.sys_employee se_user_order ON se_user_order.id=hro.user_order AND se_user_order.is_deleted=FALSE AND se_user_order.is_active=TRUE
             LEFT JOIN system.sys_employee se_collected_by ON se_collected_by.id=hcs.collected_by AND se_collected_by.is_deleted=FALSE AND se_collected_by.is_active=TRUE
             LEFT JOIN system.sys_employee se_sent_out_by ON se_sent_out_by.id=csrh.sent_by AND se_sent_out_by.is_deleted=FALSE AND se_sent_out_by.is_active=TRUE
             LEFT JOIN system.sys_employee se_report_by ON se_report_by.id=csrh.signed_by AND se_report_by.is_deleted=FALSE AND se_report_by.is_active=TRUE
             LEFT JOIN system.sys_employee se_signed_by ON se_signed_by.id=csrh.signed_by AND se_signed_by.is_deleted=FALSE AND se_signed_by.is_active=TRUE
             LEFT JOIN hms.patient hp ON hp.id=hro.patient_id AND hp.is_deleted=FALSE AND hp.is_active=TRUE
             LEFT JOIN system.sys_category scgd ON scgd.id=hp.gender AND scgd.is_deleted=FALSE AND scgd.is_active=TRUE
            WHERE  
                (coalesce(:#{#searchModel.pid},null) is null or lower(hp.code) like concat('%',lower(:#{#searchModel.pid}),'%') )
                AND (coalesce(:#{#searchModel.sid},null) is null or lower(hcs.sid) like concat('%',lower(:#{#searchModel.sid}),'%') )
                AND (coalesce(:#{#searchModel.patientName},null) is null or lower(hp.full_name) like concat('%',lower(:#{#searchModel.patientName}),'%') )
                AND (coalesce(:#{#searchModel.registerOrderNumber},null) is null or lower(hro.register_order_number) like concat('%',lower(:#{#searchModel.registerOrderNumber}),'%') )
                
                AND (coalesce(:#{#searchModel.fromOrderAt}, null) IS NULL OR hro.created_at >= :#{#searchModel.fromOrderAt})
                AND (coalesce(:#{#searchModel.toOrderAt}, null) IS NULL OR hro.created_at <= :#{#searchModel.toOrderAt})
                
                AND (:#{#searchModel.deptOrders.isEmpty()} OR hro.dept_order IN :#{#searchModel.deptOrders} )
                
                 AND (:#{#searchModel.serviceGroupCodes.isEmpty()} OR ssg.code IN :#{#searchModel.serviceGroupCodes} )
                
                AND (:#{#searchModel.requestTypes.isEmpty()} OR hr.request_type IN :#{#searchModel.requestTypes} )
                
                AND (:#{#searchModel.resultHeaderStatuses.length == 0 } = TRUE 
                        OR csrh.status = ANY(CAST(:#{#searchModel.resultHeaderStatuses} AS hms.cls_service_result_header_status[]))
                    )

                AND hro.is_out_service = TRUE AND csrh.is_deleted=FALSE AND csrh.is_active=TRUE 
            ORDER BY
                CASE csrh.status
                    WHEN 'COMPLETE' THEN 4
                    WHEN 'TAKE_OUT' THEN 3
                    WHEN 'PENDING_RESULT' THEN 2
                    WHEN 'RECEIVED' THEN 1
                    ELSE 999
                END,
                CASE WHEN csrh.status = 'RECEIVED' THEN hcs.collected_at END ASC,
                CASE WHEN csrh.status = 'PENDING_RESULT' THEN csrh.reported_at END ASC,
                CASE WHEN csrh.status = 'TAKE_OUT' THEN csrh.sent_out_at END ASC,
                CASE WHEN csrh.status = 'COMPLETE' THEN csrh.signed_at END DESC
        """, nativeQuery = true
    )
    fun searchOutService(
        searchModel: OutServiceSearch,
        pageable: Pageable
    ): Page<OutServiceSearchResponse>


    @Query(
        """
        SELECT srh.register_order_number as registerOrderNumber,
		ro.created_at AS orderAt,
		s.name AS serviceName,
		sp.parameter_name as parameterName,
		rstr.result_value as resultValue,
		rstr.unit as unit,
		rstr.type_data as typeData,
		rstr.reference_range as referenceRange,
		rstr.abnormal_flag as abnormalFlag,
		srh.signed_at as signedAt,
        srh.id as serviceResultHeaderId
		FROM hms.service_result_header srh
		JOIN hms.register_order ro ON srh.register_order_id =  ro.id AND ro.is_deleted = FALSE AND ro.is_active = TRUE
		JOIN hms.register_service rs ON rs.register_order_id =  srh.register_order_id AND rs.is_deleted = FALSE AND rs.is_active = TRUE
		JOIN hms.register r ON r.id =  rs.register_id AND r.is_deleted = FALSE AND r.is_active = TRUE
		JOIN system.sys_service_group sg ON rs.service_group_id =  sg.id AND sg.is_deleted = FALSE AND sg.is_active = TRUE
        JOIN system.sys_service s ON rs.service_id= s.id AND s.is_deleted = FALSE AND s.is_active = TRUE
		JOIN hms.routine_service_test_result rstr ON srh.id = rstr.result_header_id AND rstr.is_deleted = FALSE AND rstr.is_active = TRUE
		LEFT JOIN system.service_parameter sp ON rstr.parameter_id = sp.id AND sp.is_deleted = FALSE AND sp.is_active = TRUE
		WHERE srh.is_deleted = FALSE AND srh.is_active = TRUE 
		AND rstr.result_value IS NOT NULL
        AND srh.status = 'COMPLETE'
        AND r.id = :#{#registerId}
        AND (coalesce(:#{#searchKeyword},null) is null 
            OR unaccent(lower(s.name)) LIKE concat('%', unaccent(lower(:#{#searchKeyword})), '%')
            OR unaccent(lower(sp.parameter_name)) LIKE concat('%', unaccent(lower(:#{#searchKeyword})), '%')
        )
    """, nativeQuery = true
    )
    fun getHistoryByRegisterId(
        registerId: UUID,
        searchKeyword: String? = null,
        pageable: Pageable
    ): Page<LabHistoryByRegisterProjection>

}