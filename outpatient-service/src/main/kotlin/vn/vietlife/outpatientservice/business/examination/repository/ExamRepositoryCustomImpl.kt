package vn.vietlife.outpatientservice.business.examination.repository

import org.springframework.stereotype.Repository
import vn.vietlife.core.constant.outpatient.ExamIcdType
import vn.vietlife.core.constant.payment.FeeStatus
import vn.vietlife.outpatientservice.business.examination.dto.request.ExaminationSearch
import vn.vietlife.outpatientservice.business.examination.dto.request.NursingCareSearch
import java.time.LocalDateTime
import java.util.UUID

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

    override fun buildNursingCareExportSql(
        searchModel: NursingCareSearch,
        filterNursingDate: Boolean,
        examIdcType: ExamIcdType,
        params: MutableList<Any>
    ): String {

        val sql = StringBuilder()

        sql.append(
            """
        SELECT 
               en.id                                    AS nursingId,
               r.id                                     AS registerId,
               r.code                                   AS registerCode,
               e.id                                     AS examId,
               e.exam_number                            AS examCode,
               p.id                                     AS patientId,
               p.full_name                              AS patientName,
               gender.name                              AS genderName,
               p.date_of_birth                          AS dateOfBirth,
               p.phone_number                           AS phoneNumber,
               registerType.name                        AS targetName,
               s.name                                   AS serviceName,
               (ei.icd_code || ' - ' || ei.icd_content) AS icd,
               emp.id                                   AS doctorId,
               emp.full_name                            AS doctorName,
               level.name                               AS nursingLevel,
               e.exam_date                              AS examDate,
               (
                 SELECT MAX(endt.date)
                 FROM hms.exam_nursing_detail endt
                 WHERE endt.exam_nursing_id = en.id
               )                                        AS latestNursingAt,
               en.note                                  AS note,
               en.status                                AS nursingStatus
        FROM hms.exam e
        JOIN hms.register r ON e.register_id = r.id
        JOIN hms.patient p 
            ON e.patient_id = p.id 
            AND p.is_deleted = false 
            AND p.is_active = true
        LEFT JOIN system.sys_category gender
            ON p.gender = gender.id 
            AND gender.is_active = true 
            AND gender.is_deleted = false
        LEFT JOIN system.sys_category registerType
            ON r.request_type = registerType.id 
            AND registerType.is_active = true 
            AND registerType.is_deleted = false
        LEFT JOIN system.sys_department d 
            ON e.dept_id = d.id 
            AND d.is_deleted = false 
            AND d.is_active = true
        LEFT JOIN system.sys_service s 
            ON e.service_id = s.id 
            AND s.is_deleted = false 
            AND s.is_active = true
        LEFT JOIN hms.exam_icd ei 
            ON e.id = ei.exam_id 
            AND ei.type = CAST(? AS hms.exam_icd_type)
            AND ei.is_primary = true
        LEFT JOIN system.sys_employee emp 
            ON e.doctor_id = emp.id 
            AND emp.is_deleted = false 
            AND emp.is_active = true
        JOIN hms.exam_nursing en 
            ON e.id = en.exam_id
        LEFT JOIN system.sys_category level 
            ON en.level = level.id 
            AND level.is_active = true 
            AND level.is_deleted = false
        WHERE 1=1
        """
        )

        params.add(examIdcType.name)


        if (!searchModel.pid.isNullOrBlank() && searchModel.pid != "%") {
            sql.append(" AND unaccent(p.code) ILIKE unaccent(?) ")
            params.add("%${searchModel.pid}%")
        }

        if (!searchModel.registerCode.isNullOrBlank() && searchModel.registerCode != "%") {
            sql.append(" AND unaccent(r.code) ILIKE unaccent(?) ")
            params.add("%${searchModel.registerCode}%")
        }

        if (!searchModel.fullName.isNullOrBlank() && searchModel.fullName != "%") {
            sql.append(" AND unaccent(p.full_name) ILIKE unaccent(?) ")
            params.add("%${searchModel.fullName}%")
        }

        if (searchModel.doctorId != null) {
            sql.append(" AND emp.id = ? ")
            params.add(searchModel.doctorId)
        }

        if (searchModel.examDateFrom != null) {
            sql.append(" AND e.exam_date >= ? ")
            params.add(searchModel.examDateFrom!!)
        }

        if (searchModel.examDateTo != null) {
            sql.append(" AND e.exam_date <= ? ")
            params.add(searchModel.examDateTo!!)
        }

        if (searchModel.departmentId != null) {
            sql.append(" AND d.id = ? ")
            params.add(searchModel.departmentId)
        }

        if (searchModel.registerTypeId != null) {
            sql.append(" AND registerType.id = ? ")
            params.add(searchModel.registerTypeId)
        }

        if (searchModel.nursingLevel != null) {
            sql.append(" AND en.level = ? ")
            params.add(searchModel.nursingLevel)
        }

        if (filterNursingDate) {
            val from = searchModel.nursingDateFrom
            val to = searchModel.nursingDateTo

            if (from != null || to != null) {
                sql.append(
                    """
            AND EXISTS (
                SELECT 1
                FROM hms.exam_nursing_detail endt
                WHERE endt.exam_nursing_id = en.id
            """
                )

                if (from != null) {
                    sql.append(" AND endt.date >= ? ")
                    params.add(from)
                }

                if (to != null) {
                    sql.append(" AND endt.date <= ? ")
                    params.add(to)
                }

                sql.append(")")
            }
        }

        sql.append(
            """
        ORDER BY e.exam_date DESC
        """
        )

        return sql.toString()
    }

}