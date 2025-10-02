package vn.vietlife.reportservice.form.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.reportservice.form.entity.PrintReportEntity
import vn.vietlife.reportservice.form.payload.projection.examination.RegisterOrderProjection
import vn.vietlife.reportservice.form.payload.projection.examination.RegisterOrderServicesProjection
import java.util.*

@Repository
interface ExaminationReportRepository : JpaRepository<PrintReportEntity, UUID> {
    @Query(
        """
        SELECT s.full_name              AS siteName,
               s.full_add               AS siteAddress,
               s.phone_number           AS sitePhone,
               s.website                AS siteWebsite,
               s.email                  AS siteEmail,
               ro.register_order_number AS registerOrderNumber,
               p.code                   AS pid,
               r.code                   AS registerCode,
               p.full_name              AS patientFullName,
               c.name                   AS patientGender,
               r.age                    AS patientAge,
               r.full_address           AS patientAddress,
               d.name                   AS orderDepartment,
               eo.preliminary_diagnosis AS diagnosis,
               r.register_note          AS note,
               ro.created_at            AS orderAt,
               emp.full_name            AS orderDoctor
        FROM hms.register_order ro
                 LEFT JOIN hms.register r ON ro.register_id = r.id
                 LEFT JOIN hms.exam_overview eo ON ro.exam_id = eo.exam_id
                 LEFT JOIN hms.patient p ON r.patient_id = p.id
                 LEFT JOIN system.sys_site s ON r.site_id = s.id
                 LEFT JOIN system.sys_category c ON p.gender = c.id
                 LEFT JOIN system.sys_department d ON ro.dept_order = d.id
                 LEFT JOIN system.sys_employee emp ON ro.user_order = emp.id
        WHERE ro.register_order_number = :registerOrderNumber
    """, nativeQuery = true
    )
    fun findRegisterOrderInfo(registerOrderNumber: String): RegisterOrderProjection

    @Query(
        """
        SELECT 
               sg.id       AS serviceGroupId,
               sg.name     AS serviceGroupName,
               s.name      AS serviceName,
               rs.quantity AS quantity,
               d.name      AS serviceDepartment
        FROM hms.register_service rs
                 LEFT JOIN hms.register_order ro ON rs.register_order_id = ro.id
                 LEFT JOIN system.sys_service_group sg ON ro.service_group_id = sg.id
                 LEFT JOIN system.sys_service s ON rs.service_id = s.id
                 LEFT JOIN system.sys_department d ON rs.dept_service = d.id
        WHERE ro.register_order_number = :registerOrderNumber
    """, nativeQuery = true
    )
    fun findRegisterOrderServices(registerOrderNumber: String): List<RegisterOrderServicesProjection>
}