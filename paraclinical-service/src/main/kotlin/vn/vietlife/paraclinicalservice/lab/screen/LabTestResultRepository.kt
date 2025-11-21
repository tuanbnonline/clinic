package vn.vietlife.paraclinicalservice.lab.screen

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.paraclinicalservice.business.entity.ServiceResultHeader
import vn.vietlife.paraclinicalservice.lab.screen.dto.CompleteServiceSearch
import vn.vietlife.paraclinicalservice.lab.screen.dto.CompleteServiceSearchResponse
import vn.vietlife.paraclinicalservice.lab.screen.dto.OtherResultSearchResponse
import vn.vietlife.paraclinicalservice.lab.screen.dto.OtherTestResultLabSearch
import vn.vietlife.paraclinicalservice.lab.screen.dto.TestResultHistorySearch
import vn.vietlife.paraclinicalservice.lab.screen.dto.TestResultHistorySearchResponse
import vn.vietlife.paraclinicalservice.lab.screen.out_service.OutServiceSearch
import vn.vietlife.paraclinicalservice.lab.screen.out_service.OutServiceSearchResponse
import vn.vietlife.paraclinicalservice.lab.screen.specimen_receiption.PrescribedServiceReceptionResponse
import java.util.*

@Repository
interface LabTestResultRepository : JpaRepository<ServiceResultHeader, UUID> {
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
            GROUP BY 
                hcs.sid,
                hro.reg_num,
                hro.register_order_number,
                hp.code,
                hp.full_name,
                hp.year_of_birth,
                scgd.name,
                hro.dept_order,
                sd_dept_order.name,
                hro.user_order,
                se_user_order.full_name,
                hcs.order_at,
                hro.is_out_service,
                hcs.collected_by,
                sec.full_name,
                hcs.collected_at,
                csrh.id,
                csrh.status,
                csrh.signed_at,
                csrh.signed_by,
                sesh.full_name
            ORDER BY hro.reg_num ASC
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
                scd_dept_order.name AS deptOrderName,
                hrs.dept_service AS deptService,
                scd_dept_service.name AS deptServiceName,
                hro.register_order_number AS registerOrderNumber,
                hcs.sid,
                ss.id AS serviceId,
                ss.code AS serviceCode,
                ss.name AS serviceName,
                csrh.signed_at AS signedAt,
                csrh.signed_by AS signedBy,
                sesh.full_name AS signedName
          FROM hms.service_result_header csrh
             LEFT JOIN hms.register_order hro ON hro.id=csrh.register_order_id AND hro.is_deleted=FALSE AND hro.is_active=TRUE
             LEFT JOIN hms.register hr ON hr.id=hro.register_id AND hr.is_deleted=FALSE AND hr.is_active=TRUE
             LEFT JOIN hms.register_service hrs ON hrs.register_order_id=hro.id AND hrs.is_deleted=FALSE AND hrs.is_active=TRUE
             LEFT JOIN hms.specimen hcs ON hcs.register_order_id=csrh.register_order_id AND hcs.is_deleted=FALSE AND hcs.is_active=TRUE
             LEFT JOIN system.sys_service ss ON ss.id=hrs.service_id AND ss.is_deleted=FALSE AND ss.is_active=TRUE  
             LEFT JOIN system.sys_service_group ssg ON ssg.id=hrs.service_group_id AND ssg.is_deleted=FALSE AND ssg.is_active=TRUE
             LEFT JOIN system.sys_category sc_service_type ON sc_service_type.id=ssg.type_id AND sc_service_type.is_deleted=FALSE AND sc_service_type.is_active=TRUE AND sc_service_type.code='XN'
             
             LEFT JOIN system.sys_department scd_dept_order ON scd_dept_order.id=hro.dept_order AND scd_dept_order.is_deleted=FALSE AND scd_dept_order.is_active=TRUE
             LEFT JOIN system.sys_department scd_dept_service ON scd_dept_service.id=csrh.dept_service AND scd_dept_service.is_deleted=FALSE AND scd_dept_service.is_active=TRUE
             LEFT JOIN system.sys_employee seo ON seo.id=hro.user_order AND seo.is_deleted=FALSE AND seo.is_active=TRUE
             LEFT JOIN system.sys_employee sec ON sec.id=hcs.collected_by AND sec.is_deleted=FALSE AND sec.is_active=TRUE
             LEFT JOIN system.sys_employee sesh ON sesh.id=csrh.signed_by AND sesh.is_deleted=FALSE AND sesh.is_active=TRUE
             LEFT JOIN hms.patient hp ON hp.id=hro.patient_id AND hp.is_deleted=FALSE AND hp.is_active=TRUE
             LEFT JOIN system.sys_category scgd ON scgd.id=hp.gender AND scgd.is_deleted=FALSE AND scgd.is_active=TRUE
            WHERE
                (coalesce(:#{#searchModel.pid},null) is null or lower(hp.code) like concat('%',lower(:#{#searchModel.pid}),'%') )
                AND (coalesce(:#{#searchModel.sid},null) is null or lower(hcs.sid) like concat('%',lower(:#{#searchModel.sid}),'%') )
                AND (coalesce(:#{#searchModel.patientName},null) is null or lower(hp.full_name) like concat('%',lower(:#{#searchModel.patientName}),'%') )
                AND (coalesce(:#{#searchModel.registerOrderNumber},null) is null or lower(hro.register_order_number) like concat('%',lower(:#{#searchModel.registerOrderNumber}),'%') )
                
                AND (coalesce(:#{#searchModel.fromDateOfBirth}, null) IS NULL OR hp.date_of_birth >= :#{#searchModel.fromDateOfBirth})
                AND (coalesce(:#{#searchModel.toDateOfBirth}, null) IS NULL OR hp.date_of_birth <= :#{#searchModel.toDateOfBirth})
                
                AND (coalesce(:#{#searchModel.fromOrderAt}, null) IS NULL OR hro.created_at >= :#{#searchModel.fromOrderAt})
                AND (coalesce(:#{#searchModel.toOrderAt}, null) IS NULL OR hro.created_at <= :#{#searchModel.toOrderAt})
                
                AND (:#{#searchModel.serviceGroupCodes.isEmpty()} OR ssg.code IN :#{#searchModel.serviceGroupCodes} )
                
                AND (:#{#searchModel.requestTypes.isEmpty()} OR hr.request_type IN :#{#searchModel.requestTypes} )
                
                AND (:#{#searchModel.deptOrders.isEmpty()} OR hro.dept_order IN :#{#searchModel.deptOrders} )
              
                AND hrs.is_deleted=FALSE AND hrs.is_active=TRUE 
                AND csrh.status=CAST(:resultHeaderStatus AS hms.cls_service_result_header_status)
                AND sc_service_type.code=:serviceTypeCode
            ORDER BY csrh.signed_at DESC
        """, nativeQuery = true
    )
    fun searchCompleteService(
        searchModel: CompleteServiceSearch,
        resultHeaderStatus: String,
        serviceTypeCode: String,
        pageable: Pageable
    ): Page<CompleteServiceSearchResponse>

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
                se_signed_by.full_name AS signedName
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
                
                AND (coalesce(:#{#searchModel.serviceGroupCode},null) is null or lower(ssg.code) like concat('%',lower(:#{#searchModel.serviceGroupCode}),'%') )
                
                AND (:#{#searchModel.deptOrders.isEmpty()} OR hro.dept_order IN :#{#searchModel.deptOrders} )
                
                AND (coalesce(:#{#searchModel.requestType},null) is null or hr.request_type = :#{#searchModel.requestType} )
                
                AND (:#{#searchModel.resultHeaderStatuses.length == 0 } = TRUE 
                        OR csrh.status = ANY(CAST(:#{#searchModel.resultHeaderStatuses} AS hms.cls_service_result_header_status[]))
                    )

                AND hro.is_out_service = TRUE AND csrh.is_deleted=FALSE AND csrh.is_active=TRUE 
            ORDER BY csrh.signed_at DESC
        """, nativeQuery = true
    )
    fun searchOutService(
        searchModel: OutServiceSearch,
        pageable: Pageable
    ): Page<OutServiceSearchResponse>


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
            hs.collected_at AS collectedAt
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
            AND (coalesce(:#{#searchModel.patientName},null) is null or lower(unaccent(hp.full_name)) like concat('%',lower(unaccent(:#{#searchModel.patientName})),'%') )
            AND (coalesce(:#{#searchModel.registerCode},null) is null or lower(hrs.reg_num) like concat('%',lower(:#{#searchModel.registerCode}),'%') )
            AND (coalesce(:#{#searchModel.registerOrderNumber},null) is null or lower(hcsrh.register_order_number) like concat('%',lower(:#{#searchModel.registerOrderNumber}),'%') )
            AND (coalesce(:#{#searchModel.resultHeaderCode},null) is null or lower(hcsrh.code) like concat('%',lower(:#{#searchModel.resultHeaderCode}),'%') )
            AND (:#{#searchModel.serviceGroupCodes.isEmpty()} OR ssg.code IN :#{#searchModel.serviceGroupCodes} )
            
            AND (:#{#searchModel.resultHeaderStatuses.length == 0 } = TRUE 
                        OR hcsrh.status = ANY(CAST(:#{#searchModel.resultHeaderStatuses} AS hms.cls_service_result_header_status[]))
                    )
            AND hro.is_out_service = :isOutService
            AND hcsrh.is_deleted = FALSE AND hcsrh.is_active = TRUE
        ORDER BY hs.collected_at DESC
    """, nativeQuery = true
    )
    fun searchOtherServiceResult(
        searchModel: OtherTestResultLabSearch,
        isOutService: Boolean,
        pageable: Pageable
    ): Page<OtherResultSearchResponse>


    @Query(
        """
        SELECT 
            hrs.service_id AS serviceId,
            ss.code AS serviceCode,
            ss.name AS serviceName,
            hro.register_order_number AS registerOrderNumber,
            hcp.sid AS sid
        FROM hms.register_service hrs
        LEFT JOIN hms.register_order hro ON hro.id=hrs.register_order_id AND hro.is_deleted = FALSE AND hro.is_active = TRUE
        JOIN system.sys_service ss ON ss.id=hrs.service_id AND ss.is_deleted = FALSE AND ss.is_active = TRUE 
		JOIN system.sys_service_group ssg ON ssg.id=ss.service_group_id AND ssg.is_deleted = FALSE AND ssg.is_active = TRUE
        JOIN system.sys_category sc_service_group_type ON sc_service_group_type.id=ssg.type_id AND sc_service_group_type.is_deleted = FALSE 
		AND sc_service_group_type.is_active = TRUE AND sc_service_group_type.code=:serviceGroupTypeCode
		LEFT JOIN hms.specimen hcp ON hcp.register_order_id=hro.id AND hcp.is_deleted = FALSE AND hcp.is_active = TRUE
		WHERE hcp.sid=:sid AND hrs.is_deleted = FALSE AND hrs.is_active = TRUE
    """, nativeQuery = true
    )
    fun findAllPrescribedServiceReception(
        sid: String,
        serviceGroupTypeCode: String,
        pageable: Pageable,
    ): Page<PrescribedServiceReceptionResponse>
}
