package vn.vietlife.reportservice.register.repository

import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Component
import java.util.*

@Component
class RegisterOrderReportJDBCClient(val jdbcClient: JdbcClient) {
    fun findRegisterOrderInfo(
        registerId: UUID,
        serviceTypeCode: String,
        registerOrderIds: List<UUID>
    ): List<Map<String, Any>> {
        val sql = """
            SELECT ro.register_order_number AS "REGISTER_ORDER_NUMBER",
                   p.code                   AS "PID",
                   r.code                   AS "REGISTER_CODE",
                   p.full_name              AS "PATIENT_FULL_NAME",
                   c.name                   AS "PATIENT_GENDER",
                   r.age                    AS "PATIENT_AGE",
                   r.full_address           AS "PATIENT_ADDRESS",
                   d.name                   AS "ORDER_DEPARTMENT",
                   ec.definitive_diagnosis  AS "DIAGNOSIS",
                   r.register_note          AS "NOTE",
                   ro.created_at            AS "ORDER_AT",
                   emp.full_name            AS "ORDER_DOCTOR",
                   e.exam_doc_type          AS "EXAM_DOC_TYPE",
                   eo.preliminary_diagnosis AS "PRELIMINARY_DIAGNOSIS"
            FROM hms.register_order ro
                     LEFT JOIN hms.register r ON ro.register_id = r.id
                     LEFT JOIN hms.exam_conclusion ec ON ro.exam_id = ec.exam_id
                     LEFT JOIN hms.patient p ON r.patient_id = p.id
                     LEFT JOIN system.sys_site s ON r.site_id = s.id
                     LEFT JOIN system.sys_category c_sg ON c_sg.id = ro.service_type_id
                     LEFT JOIN system.sys_category c ON p.gender = c.id
                     LEFT JOIN system.sys_department d ON ro.dept_order = d.id
                     LEFT JOIN system.sys_employee emp ON ro.user_order = emp.id
                     LEFT JOIN hms.exam e ON ro.exam_id = e.id
                     LEFT JOIN hms.exam_overview eo ON ro.exam_id = eo.exam_id
            WHERE r.id = :registerId AND c_sg.code = :serviceTypeCode AND ro.id IN (:registerOrderIds)
    """
        return jdbcClient.sql(sql)
            .param("registerId", registerId)
            .param("serviceTypeCode", serviceTypeCode)
            .param("registerOrderIds", registerOrderIds)
            .query().listOfRows()
    }


    fun findRegisterOrderServices(
        registerId: UUID,
        serviceTypeCode: String,
        registerOrderIds: List<UUID>
    ): List<Map<String, Any>> {
        val sql = """
            SELECT 
                   sg.id       AS serviceGroupId,
                   sg.name     AS serviceGroupName,
                   ro.register_order_number AS registerOrderNumber,
                   s.name      AS serviceName,
                   rs.quantity AS quantity,
                   d.name      AS serviceDepartment
            FROM hms.register_service rs
                     LEFT JOIN hms.register_order ro ON rs.register_order_id = ro.id AND ro.is_active = true AND ro.is_deleted = false
                     LEFT JOIN system.sys_service_group sg ON ro.service_group_id = sg.id AND sg.is_active = true AND sg.is_deleted = false
                     LEFT JOIN system.sys_service s ON rs.service_id = s.id AND s.is_active = true AND s.is_deleted = false
                     LEFT JOIN system.sys_department d ON rs.dept_service = d.id AND d.is_active = true AND d.is_deleted = false
                     LEFT JOIN system.sys_category c_sg ON c_sg.id = ro.service_type_id
            WHERE rs.register_id = :registerId AND rs.is_active = true AND rs.is_deleted = false
                AND c_sg.code = :serviceTypeCode
                AND ro.id IN (:registerOrderIds)
            ORDER BY ro.register_order_number
    """
        return jdbcClient.sql(sql)
            .param("registerId", registerId)
            .param("serviceTypeCode", serviceTypeCode)
            .param("registerOrderIds", registerOrderIds)
            .query().listOfRows()
    }

}