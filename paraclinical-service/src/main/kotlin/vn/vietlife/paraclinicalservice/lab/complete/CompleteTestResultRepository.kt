package vn.vietlife.paraclinicalservice.lab.complete

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.paraclinicalservice.business.entity.ServiceResultHeader
import java.util.*

@Repository
interface CompleteTestResultRepository : JpaRepository<ServiceResultHeader, UUID> {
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
                ssg.code AS serviceGroupCode,
                csrh.id AS resultHeaderId,
                csrh.signed_at AS signedAt,
                csrh.signed_by AS signedBy,
                sesh.full_name AS signedName,
                hr.emergency as emergency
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


}