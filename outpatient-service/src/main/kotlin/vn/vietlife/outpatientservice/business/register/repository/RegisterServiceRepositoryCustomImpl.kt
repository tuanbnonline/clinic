package vn.vietlife.outpatientservice.business.register.repository

import org.springframework.stereotype.Repository
import vn.vietlife.outpatientservice.business.register.dto.request.registerservice.*
import vn.vietlife.utils.DateRangeUtils

@Repository
class RegisterServiceRepositoryCustomImpl: RegisterServiceRepositoryCustom {

    override fun buildExportSql(
        searchModel: SearchRegisterServiceRequest,
        servicePendingStatus: String,
        params: MutableList<Any>
    ): String {

        val (createdAtFrom, createdAtTo) =
            DateRangeUtils.toDateTimeRange(
                searchModel.createdAtFrom,
                searchModel.createdAtTo
            )

        val (dateOfBirthFrom, dateOfBirthTo) =
            DateRangeUtils.toDateTimeRange(
                searchModel.dateOfBirthFrom,
                searchModel.dateOfBirthTo
            )

        val sql = StringBuilder()

        sql.append(
            """
        SELECT 
            rs.id as id,
            rs.created_at as createdAt,
            rs.fee_status as feeStatus,
            rs.register_order_number as registerOrderNumber,
            rs.reg_num as regNum,
            gender.name AS genderName,
            p.date_of_birth AS dateOfBirth,
            s.name AS serviceName,
            dept.name AS deptName,
            p.code AS patientCode,
            p.full_name AS patientName,
            empOrder.full_name AS userOrderName,
            srh.id AS serviceResultId,
            srh.status AS serviceResultStatus,
            srh.signed_at AS serviceResultSignedAt,
            empSign.full_name AS serviceResultSignedByName,
            serviceType.code AS serviceTypeCode,
            sg.code AS serviceGroupCode,
            e.exam_number AS examNumber

        FROM hms.register_service rs

        LEFT JOIN hms.register r 
            ON rs.register_id = r.id 
            AND r.is_deleted = false 
            AND r.is_active = true

        LEFT JOIN hms.patient p 
            ON r.patient_id = p.id 
            AND p.is_deleted = false 
            AND p.is_active = true

        LEFT JOIN system.sys_service s 
            ON rs.service_id = s.id 
            AND s.is_deleted = false 
            AND s.is_active = true

        LEFT JOIN system.sys_service_group sg 
            ON s.service_group_id = sg.id 
            AND sg.is_deleted = false 
            AND sg.is_active = true

        LEFT JOIN system.sys_category gender 
            ON p.gender = gender.id 
            AND gender.is_active = true 
            AND gender.is_deleted = false

        LEFT JOIN system.sys_department dept 
            ON rs.dept_service = dept.id 
            AND dept.is_active = true 
            AND dept.is_deleted = false

        LEFT JOIN system.sys_employee emp 
            ON emp.id = rs.user_service 
            AND emp.is_active = true 
            AND emp.is_deleted = false

        LEFT JOIN system.sys_employee empOrder 
            ON empOrder.id = rs.user_order 
            AND empOrder.is_active = true 
            AND empOrder.is_deleted = false

        LEFT JOIN system.sys_category serviceType 
            ON rs.service_type_id = serviceType.id 
            AND serviceType.is_active = true 
            AND serviceType.is_deleted = false

        LEFT JOIN hms.service_result_header srh 
            ON srh.register_service_id = rs.id 
            AND srh.is_deleted = false 
            AND srh.is_active = true

        LEFT JOIN hms.exam e 
            ON e.id = rs.exam_id 
            AND e.is_deleted = false 
            AND e.is_active = true

        LEFT JOIN system.sys_employee empSign 
            ON empSign.id = srh.signed_by 
            AND empSign.is_active = true 
            AND empSign.is_deleted = false

        WHERE rs.is_active = true 
        AND rs.is_deleted = false
        """
        )

        if (searchModel.specialtyId != null) {
            sql.append(" AND s.speciality = ? ")
            params.add(searchModel.specialtyId!!)
        }

        if (!searchModel.registerCode.isNullOrBlank() && searchModel.registerCode != "null") {
            sql.append(" AND unaccent(rs.reg_num) ILIKE unaccent(?) ")
            params.add("%${searchModel.registerCode!!.trim()}%")
        }

        if (searchModel.registerId != null) {
            sql.append(" AND rs.register_id = ? ")
            params.add(searchModel.registerId!!)
        }

        if (!searchModel.patientCode.isNullOrBlank() && searchModel.patientCode != "null") {
            sql.append(" AND unaccent(p.code) ILIKE unaccent(?) ")
            params.add("%${searchModel.patientCode!!.trim()}%")
        }

        if (!searchModel.patientName.isNullOrBlank() && searchModel.patientName != "null") {
            sql.append(" AND unaccent(p.full_name) ILIKE unaccent(?) ")
            params.add("%${searchModel.patientName!!.trim()}%")
        }

        if (dateOfBirthFrom != null) {
            sql.append(" AND p.date_of_birth >= ? ")
            params.add(dateOfBirthFrom)
        }

        if (dateOfBirthTo != null) {
            sql.append(" AND p.date_of_birth <= ? ")
            params.add(dateOfBirthTo)
        }

        if (searchModel.genderId != null) {
            sql.append(" AND p.gender = ? ")
            params.add(searchModel.genderId!!)
        }

        if (createdAtFrom != null) {
            sql.append(" AND rs.created_at >= ? ")
            params.add(createdAtFrom)
        }

        if (createdAtTo != null) {
            sql.append(" AND rs.created_at <= ? ")
            params.add(createdAtTo)
        }

        if (searchModel.procSurTypeId != null) {
            sql.append(" AND s.type_procedure_surgery = ? ")
            params.add(searchModel.procSurTypeId!!)
        }

        if (searchModel.status != null) {
            sql.append(" AND rs.status = CAST(? AS hms.register_service_status) ")
            params.add(searchModel.status!!.name)
        }

        if (searchModel.departmentId != null) {
            sql.append(" AND rs.dept_service = ? ")
            params.add(searchModel.departmentId!!)
        }

        if (!searchModel.doctorExeName.isNullOrBlank() && searchModel.doctorExeName != "null") {
            sql.append(" AND unaccent(emp.full_name) ILIKE unaccent(?) ")
            params.add("%${searchModel.doctorExeName!!.trim()}%")
        }

        if (searchModel.serviceTypeId != null) {
            sql.append(" AND rs.service_type_id = ? ")
            params.add(searchModel.serviceTypeId!!)
        }

        if (!searchModel.serviceTypeCode.isNullOrBlank() && searchModel.serviceTypeCode != "null") {
            sql.append(" AND serviceType.code = ? ")
            params.add(searchModel.serviceTypeCode!!)
        }

        if (searchModel.serviceId != null) {
            sql.append(" AND rs.service_id = ? ")
            params.add(searchModel.serviceId!!)
        }

        if (!searchModel.serviceName.isNullOrBlank() && searchModel.serviceName != "null") {
            sql.append(" AND unaccent(s.name) ILIKE unaccent(?) ")
            params.add("%${searchModel.serviceName!!.trim()}%")
        }

        if (searchModel.date != null) {
            sql.append(" AND true ")
        }

        sql.append(" ORDER BY rs.created_at DESC ")

        return sql.toString()
    }

}