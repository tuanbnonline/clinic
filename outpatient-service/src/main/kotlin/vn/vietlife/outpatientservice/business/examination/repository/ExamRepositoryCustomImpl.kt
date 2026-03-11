package vn.vietlife.outpatientservice.business.examination.repository

import org.springframework.stereotype.Repository
import vn.vietlife.core.constant.payment.FeeStatus
import vn.vietlife.outpatientservice.business.examination.dto.request.ExaminationSearch
import java.time.LocalDateTime
import java.util.*

@Repository
class ExamRepositoryCustomImpl: ExamRepositoryCustom {

    override fun buildExportSql(
        examinationSearch: ExaminationSearch,
        examinationCode: String,
        feeStatus: FeeStatus,
        employeeId: UUID?,
        hasAllowedIds: Boolean,
        allowedIds: List<UUID>,
        registerDateFrom: LocalDateTime?,
        registerDateTo: LocalDateTime?,
        params: MutableList<Any>,
    ): String {

        val sql = StringBuilder()

        sql.append(
            """
        SELECT DISTINCT
            r.id        AS registerId,
            r.code      AS registerCode,
            e.exam_number AS examNumber,
            p.id        AS patientId,
            p.code      AS pid,
            p.full_name AS fullName,
            p.gender    AS genderId,
            gender.name AS genderName,
            p.phone_number AS phoneNumber,
            p.full_address AS address,
            p.date_of_birth AS dateOfBirth,
            r.age       AS age,
            p.id_num    AS citizenId,
            r.prioritize AS priority,
            r.priority_type AS priorityId,
            priority.name AS priorityName,
            ec.definitive_diagnosis AS diagnosis,
            ec.treatment_plan AS treatmentPlan,
            e.exam_status AS examinationStatus,
            e.service_id AS serviceId,
            s.name AS serviceName,
            e.doctor_id AS doctorId,
            emp.full_name AS doctorName,
            e.created_at AS createdAt,
            r.register_type AS registerType,
            register_type_category.name as registerTypeName,
            rs.type_price_id AS priceType,
            e.id AS examId,
            r.is_appointment AS isAppointment,
            r.resource_visit AS resourceVisitId,
            rv.name AS resourceVisitName,
            r.resource_user AS resourceUserId,
            re.full_name AS resourceUserName,
            rs.fee_status AS feeStatus,
            rs.status AS serviceStatus,
            r.register_date,
            rs.created_at
        FROM hms.exam e
        JOIN hms.register r ON e.register_id = r.id
        JOIN hms.register_order ro
            ON e.id = ro.exam_id 
            AND r.id = ro.register_id
            AND ro.is_deleted = FALSE 
            AND ro.is_active = TRUE
        JOIN hms.register_service rs
            ON rs.service_id = e.service_id 
            AND ro.id = rs.register_order_id
            AND rs.is_active = TRUE
            AND rs.is_deleted = FALSE
        JOIN hms.patient p ON r.patient_id = p.id
        LEFT JOIN system.sys_category gender ON p.gender = gender.id
        LEFT JOIN system.sys_category priority ON r.priority_type = priority.id
        LEFT JOIN system.sys_service s ON e.service_id = s.id
        LEFT JOIN system.sys_service_group sg ON s.service_group_id = sg.id
        LEFT JOIN system.sys_category groupType ON sg.type_id = groupType.id
        LEFT JOIN hms.exam_conclusion ec ON e.id = ec.exam_id
        LEFT JOIN system.sys_employee emp 
            ON e.doctor_id = emp.id 
            AND emp.is_deleted = FALSE 
            AND emp.is_active = TRUE
        LEFT JOIN system.sys_category rv 
            ON r.resource_visit = rv.id 
            AND rv.is_deleted = FALSE 
            AND rv.is_active = TRUE
        LEFT JOIN system.sys_employee re 
            ON r.resource_user = re.id 
            AND re.is_deleted = FALSE 
            AND re.is_active = TRUE
        LEFT JOIN system.sys_category register_type_category
            ON register_type_category.id = r.register_type
        WHERE 1=1
        """
        )

        if (!examinationSearch.pid.isNullOrBlank() && examinationSearch.pid != "%") {
            sql.append(" AND unaccent(p.code) ILIKE unaccent(?) ")
            params.add("%${examinationSearch.pid}%")
        }

        if (!examinationSearch.fullName.isNullOrBlank()  && examinationSearch.fullName != "%") {
            sql.append(" AND unaccent(p.full_name) ILIKE unaccent(?) ")
            params.add("%${examinationSearch.fullName}%")
        }

        if (!examinationSearch.registerCode.isNullOrBlank()  && examinationSearch.registerCode != "%") {
            sql.append(" AND unaccent(r.code) ILIKE unaccent(?) ")
            params.add("%${examinationSearch.registerCode}%")
        }

        if (examinationSearch.examStatus != null) {
            sql.append(" AND e.exam_status = CAST(? AS hms.examination_status) ")
            params.add(examinationSearch.examStatus.name)
        }

        if (examinationSearch.registerServiceStatus != null) {
            sql.append(" AND rs.status = CAST(? AS hms.register_service_status) ")
            params.add(examinationSearch.registerServiceStatus.name)
        }

        if (registerDateFrom != null) {
            sql.append(" AND r.register_date >= ? ")
            params.add(registerDateFrom)
        }

        if (registerDateTo != null) {
            sql.append(" AND r.register_date <= ? ")
            params.add(registerDateTo)
        }

        if (examinationSearch.departmentId != null) {
            sql.append(" AND e.dept_id = ? ")
            params.add(examinationSearch.departmentId)
        }

        if (examinationSearch.registerType != null) {
            sql.append(" AND r.register_type = ? ")
            params.add(examinationSearch.registerType)
        }

        sql.append(" AND groupType.code = ? ")
        params.add(examinationCode)

        if (feeStatus != null) {
            sql.append(
                """
            AND CASE
                    WHEN r.no_fees = TRUE THEN TRUE
                    ELSE rs.fee_status = CAST(? AS hms.fee_status)
                END
            """
            )
            params.add(feeStatus.name)
        }

        sql.append(
            """
        AND e.is_active = TRUE 
        AND e.is_deleted = FALSE
        AND rs.is_active = TRUE 
        AND rs.is_deleted = FALSE
        """
        )

        if (hasAllowedIds && allowedIds.isNotEmpty()) {
            sql.append(" AND e.id IN (${allowedIds.joinToString(",") { "?" }}) ")
            params.addAll(allowedIds)
        }

        sql.append(
            """
        ORDER BY 
            r.register_date DESC,
            rs.created_at DESC,
            e.created_at DESC
        """
        )

        return sql.toString()
    }

}