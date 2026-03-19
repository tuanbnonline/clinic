package vn.vietlife.outpatientservice.business.register.repository

import org.springframework.stereotype.Repository
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterVitalSignSearch
import java.time.LocalDateTime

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

}