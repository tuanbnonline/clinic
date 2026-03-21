package vn.vietlife.outpatientservice.business.register.repository

import org.springframework.stereotype.Repository
import vn.vietlife.core.constant.outpatient.ExaminationDocType
import vn.vietlife.core.constant.payment.FeeStatus
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterSearchModel
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterVitalSignSearch
import java.time.LocalDateTime
import java.util.UUID

@Repository
class RegisterRepositoryCustomImpl: RegisterRepositoryCustom {

    override fun buildRegisterVitalSignSql(
        searchParam: RegisterVitalSignSearch,
        fromDate: LocalDateTime,
        toDate: LocalDateTime,
        params: MutableList<Any>
    ): String {
        val sql = StringBuilder()

        sql.append(
            """
        SELECT 
            r.id            AS registerId,
            r.code          AS registerCode,
            r.register_date AS registerDate,
            r.request_type  AS requestType,
            request_type_category.name as requestTypeName,
            r.register_emp_id AS receptionistId,
            p.full_address AS address,
            p.id            AS patientId,
            p.code          AS patientCode,
            p.full_name     AS patientName,
            p.date_of_birth AS dateOfBirth,
            p.gender        AS gender,
            gender_category.name AS genderName,
            p.phone_number  AS phoneNumber,
            r.created_at AS createdDate,
            receptionist.full_name as receptionistName

        FROM hms.register r
        LEFT JOIN hms.patient p 
            ON p.id = r.patient_id
            AND p.is_deleted = false
            AND p.is_active = true
        LEFT JOIN system.sys_category as request_type_category
            ON request_type_category.id = r.request_type
        LEFT JOIN system.sys_category as gender_category
            ON gender_category.id = p.gender
        LEFT JOIN system.sys_employee as receptionist
            ON receptionist.id = p.created_by

        WHERE 1=1
          AND r.is_deleted = false
          AND r.is_active = true
        """
        )

        if (!searchParam.patientName.isNullOrBlank()) {
            sql.append(" AND unaccent(p.full_name) ILIKE unaccent(?) ")
            params.add("%${searchParam.patientName}%")
        }

        if (!searchParam.registerNumber.isNullOrBlank()) {
            sql.append(" AND unaccent(r.code) ILIKE unaccent(?) ")
            params.add("%${searchParam.registerNumber}%")
        }

        if (!searchParam.pid.isNullOrBlank()) {
            sql.append(" AND unaccent(p.code) ILIKE unaccent(?) ")
            params.add("%${searchParam.pid}%")
        }

        if (searchParam.birthDate != null) {
            sql.append(" AND p.date_of_birth = ? ")
            params.add(searchParam.birthDate)
        }

        if (searchParam.gender != null) {
            sql.append(" AND p.gender = ? ")
            params.add(searchParam.gender)
        }

        if (!searchParam.phoneNumber.isNullOrBlank()) {
            sql.append(" AND COALESCE(p.phone_number, '') ILIKE ? ")
            params.add("%${searchParam.phoneNumber}%")
        }

        if (searchParam.receptionist != null) {
            sql.append(" AND r.register_emp_id = ? ")
            params.add(searchParam.receptionist)
        }

        if (searchParam.requestType != null) {
            sql.append(" AND r.request_type = ? ")
            params.add(searchParam.requestType)
        }

        if (fromDate != null) {
            sql.append(" AND r.register_date >= ? ")
            params.add(fromDate)
        }

        if (toDate != null) {
            sql.append(" AND r.register_date < ? ")
            params.add(toDate)
        }

        sql.append(
            """
        ORDER BY r.code DESC
        """
        )

        return sql.toString()
    }

    override fun buildRegisterSql(
        searchModel: RegisterSearchModel,
        examDocType: ExaminationDocType,
        feeStatus: FeeStatus,
        siteId: UUID?,
        params: MutableList<Any>
    ): String {

        val sql = StringBuilder()

        sql.append(
            """
        SELECT 
            r.id AS id,
            p.code AS patientCode,
            r.code AS registerCode,
            p.full_name AS fullName,
            p.date_of_birth AS dateOfBirth,
            c.name AS gender,
            p.phone_number AS phoneNumber,
            r.created_at AS createdAt,
            r.register_date AS registerDate,
            p.address AS address,
            p.full_address AS fullAddress,
            r.request_type AS requestType,
            requestType.name AS requestTypeName,
            ex.doctor_id AS doctorId,
            doctor.name AS doctorName,
            ex.dept_id AS deptId,
            dept.name AS deptName,
            r.register_emp_id AS registerEmpId,
            e.full_name AS registerEmpName,
            r.register_note AS note,
            p.id AS patientId,
            visitType.name AS visitTypeName
        FROM hms.register r
        JOIN hms.patient p ON r.patient_id = p.id

        LEFT JOIN system.sys_category c 
            ON p.gender = c.id 
            AND c.is_deleted = false 
            AND c.is_active = true

        LEFT JOIN system.sys_category requestType 
            ON r.request_type = requestType.id 
            AND requestType.is_deleted = false 
            AND requestType.is_active = true

        LEFT JOIN hms.exam ex 
            ON ex.register_id = r.id 
            AND ex.is_deleted = false 
            AND ex.is_active = true 
            AND ex.exam_doc_type = CAST(? AS hms.examination_doc_type)

        LEFT JOIN system.sys_employee doctor 
            ON ex.doctor_id = doctor.id 
            AND doctor.is_deleted = false 
            AND doctor.is_active = true 

        LEFT JOIN system.sys_department dept 
            ON ex.dept_id = dept.id 
            AND dept.is_deleted = false 
            AND dept.is_active = true 

        LEFT JOIN system.sys_employee e 
            ON r.register_emp_id = e.id 
            AND e.is_deleted = false 
            AND e.is_active = true

        LEFT JOIN system.sys_category visitType 
            ON r.visit_type = visitType.id 
            AND visitType.is_deleted = false 
            AND visitType.is_active = true

        WHERE r.is_deleted = false
          AND r.is_active = true
          AND p.is_deleted = false
          AND p.is_active = true
        """.trimIndent()
        )

        params.add(examDocType.name)

        if (!searchModel.fullName.isNullOrBlank()) {
            sql.append(" AND p.full_name ILIKE ? ")
            params.add("%${searchModel.fullName!!.lowercase()}%")
        }

        if (!searchModel.registerCode.isNullOrBlank()) {
            sql.append(" AND r.code ILIKE ? ")
            params.add("%${searchModel.registerCode!!.lowercase()}%")
        }

        if (!searchModel.patientCode.isNullOrBlank()) {
            sql.append(" AND p.code ILIKE ? ")
            params.add("%${searchModel.patientCode!!.lowercase()}%")
        }

        if (searchModel.patientId != null) {
            sql.append(" AND p.id = ? ")
            params.add(searchModel.patientId!!)
        }

        if (searchModel.fromDateOfBirth != null) {
            sql.append(" AND p.date_of_birth >= ? ")
            params.add(searchModel.fromDateOfBirth!!)
        }

        if (searchModel.toDateOfBirth != null) {
            sql.append(" AND p.date_of_birth <= ? ")
            params.add(searchModel.toDateOfBirth!!)
        }

        if (searchModel.gender != null) {
            sql.append(" AND p.gender = ? ")
            params.add(searchModel.gender!!)
        }

        if (!searchModel.phoneNumber.isNullOrBlank()) {
            sql.append(" AND p.phone_number ILIKE ? ")
            params.add("%${searchModel.phoneNumber!!.lowercase()}%")
        }

        if (searchModel.createdBy != null) {
            sql.append(" AND r.created_by = ? ")
            params.add(searchModel.createdBy!!)
        }

        if (searchModel.requestType != null) {
            sql.append(" AND r.request_type = ? ")
            params.add(searchModel.requestType!!)
        }

        if (searchModel.registerDateFromDate != null) {
            sql.append(" AND date(r.register_date) >= ? ")
            params.add(searchModel.registerDateFromDate!!)
        }

        if (searchModel.registerDateToDate != null) {
            sql.append(" AND date(r.register_date) <= ? ")
            params.add(searchModel.registerDateToDate!!)
        }

        if (searchModel.registerEmpId != null) {
            sql.append(" AND r.register_emp_id = ? ")
            params.add(searchModel.registerEmpId!!)
        }

        if (!searchModel.isVisitTypeNull() && !searchModel.visitType.isNullOrEmpty()) {
            val placeholders = searchModel.visitType!!.joinToString(",") { "?" }

            sql.append(" AND r.visit_type IN ($placeholders) ")

            params.addAll(searchModel.visitType!!)
        }

        if (siteId != null) {
            sql.append(" AND r.site_id = ? ")
            params.add(siteId)
        }

        sql.append(" ORDER BY p.code, r.register_date, r.last_updated_at, r.created_at DESC ")

        return sql.toString()
    }

}