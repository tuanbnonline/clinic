package vn.vietlife.reportservice.customerservice.speciality.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Slice
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import vn.vietlife.reportservice.customerservice.speciality.dto.response.SpecialityProjection
import vn.vietlife.reportservice.customerservice.speciality.dto.response.request.SearchSpecialityRequest
import vn.vietlife.reportservice.form.entity.PrintReportEntity
import java.time.LocalDateTime
import java.util.UUID

interface SpecialityRepository: JpaRepository<PrintReportEntity, UUID> {

    @Query(
        value = """
            WITH nursing_base AS (
                SELECT
                    en.id AS nursing_id,
                    en.exam_id,
                    en.note,
                    en.level,
                    en.doctor_id,
                    ROW_NUMBER() OVER (
                        PARTITION BY en.exam_id
                        ORDER BY en.created_at
                    ) AS care_count
                FROM hms.exam_nursing en
            ),
            
            fee_one AS (
                SELECT DISTINCT ON (f.register_id)
                    f.register_id,
                    f.fee_number,
                    f.site_id,
                    f.pid
                FROM hms.fee f
                ORDER BY f.register_id, f.created_at DESC
            ),
            
            service_one AS (
                SELECT DISTINCT ON (r.id)
                    r.id AS register_id,
                    s.name AS serviceName,
                    sc.name AS specialityServiceName,
                    combo.name AS serviceComboName
                FROM hms.register r
                LEFT JOIN hms.register_service rs ON rs.register_id = r.id
                LEFT JOIN system.sys_service s ON s.id = rs.service_id
                LEFT JOIN system.sys_category sc ON sc.id = s.speciality
                LEFT JOIN hms.fee_detail fd ON fd.fee_item_id = rs.id
                LEFT JOIN system.sys_service_combo combo ON combo.id = fd.combo_id
                ORDER BY r.id, rs.created_at
            ),
            
            icd_group_agg AS (
                SELECT
                    exam_icd.exam_id,
                    STRING_AGG(DISTINCT sys_icd_group.name, ', ' ORDER BY sys_icd_group.name) AS icdGroupName
                FROM hms.exam_icd exam_icd
                LEFT JOIN system.sys_icd sys_icd
                       ON exam_icd.icd_id = sys_icd.id
                LEFT JOIN system.sys_icd_group
                       ON sys_icd.icd_group_id = sys_icd_group.id
                WHERE exam_icd.type = 'DEFINITIVE'
                  AND exam_icd.is_primary = true
                GROUP BY exam_icd.exam_id
            )
            
            SELECT
                exam.id AS exam_id,
                EXTRACT(DAY FROM exam.created_at) AS dayCreatedAt,
                EXTRACT(MONTH FROM exam.created_at) AS monthCreatedAt,
                EXTRACT(YEAR FROM exam.created_at) AS yearCreatedAt,
            
                sys_site.name AS siteName,
                fee_one.fee_number AS feeNumber,
            
                patient.full_name AS patientFullName,
                patient.date_of_birth AS patientDateOfBirth,
                genderCategory.name AS genderCategoryName,
                patient.phone_number AS patientPhoneNumber,
                patient.full_address AS patientFullAddress,
            
                service_one.serviceName,
                service_one.specialityServiceName,
                service_one.serviceComboName,
            
                sys_department.name AS departmentName,
                doctor_employee.full_name AS doctorEmployeeName,
                nurse_employee.full_name AS nurseEmployeeName,
            
                resource_category.name AS resourceVisitName,
                exam_conclusion.definitive_diagnosis AS definitiveDiagnosis,
                icd_group_agg.icdGroupName,
                '' AS nano,
            
                nursing_base.care_count as careCount,
            
                 CASE
                    WHEN COUNT(exam_nursing_detail.id) OVER (
                        PARTITION BY nursing_base.nursing_id
                    ) = 0
                    THEN 0
                    ELSE ROW_NUMBER() OVER (
                        PARTITION BY nursing_base.nursing_id
                        ORDER BY exam_nursing_detail.date
                    )
                END AS detailCount,
            
                nurse_level_category.name AS nurseLevelName,
            
                EXTRACT(DAY FROM exam_conclusion.appointment_date) AS dayAppointmentDate,
                EXTRACT(MONTH FROM exam_conclusion.appointment_date) AS monthAppointmentDate,
                EXTRACT(YEAR FROM exam_conclusion.appointment_date) AS yearAppointmentDate,
            
                EXTRACT(DAY FROM exam_nursing_detail.date) AS dayExamNursingDetailDate,
                EXTRACT(MONTH FROM exam_nursing_detail.date) AS monthExamNursingDetailDate,
                EXTRACT(YEAR FROM exam_nursing_detail.date) AS yearExamNursingDetailDate,
            
                exam_nursing_detail_employee.full_name AS examNursingDetailEmployeeName,
                nursing_base.note AS careCountNote,
                exam_nursing_detail.result AS careCountResult,
                exam_nursing_detail.note AS careCountDetailNote
            
            FROM hms.exam
            
            LEFT JOIN nursing_base
                   ON nursing_base.exam_id = exam.id
            
            LEFT JOIN hms.exam_nursing_detail
                   ON exam_nursing_detail.exam_nursing_id = nursing_base.nursing_id
            
            LEFT JOIN system.sys_employee exam_nursing_detail_employee
                   ON exam_nursing_detail_employee.id = exam_nursing_detail.nursing_id
            
            LEFT JOIN system.sys_employee nurse_employee
                   ON nurse_employee.id = nursing_base.doctor_id
            
            LEFT JOIN hms.register
                   ON register.id = exam.register_id
            
            LEFT JOIN fee_one
                   ON fee_one.register_id = register.id
            
            LEFT JOIN system.sys_site
                   ON sys_site.id = fee_one.site_id
            
            LEFT JOIN hms.patient
                   ON patient.id = fee_one.pid
            
            LEFT JOIN system.sys_category genderCategory
                   ON genderCategory.id = patient.gender
            
            LEFT JOIN service_one
                   ON service_one.register_id = register.id
            
            LEFT JOIN system.sys_department
                   ON sys_department.id = exam.dept_id
            
            LEFT JOIN system.sys_employee doctor_employee
                   ON doctor_employee.id = exam.doctor_id
            
            LEFT JOIN system.sys_category resource_category
                   ON resource_category.id = register.resource_visit
            
            LEFT JOIN hms.exam_conclusion
                   ON exam_conclusion.exam_id = exam.id
            
            LEFT JOIN system.sys_category nurse_level_category
                   ON nurse_level_category.id = nursing_base.level
            
            LEFT JOIN icd_group_agg
                   ON icd_group_agg.exam_id = exam.id
            
            WHERE exam.is_deleted = false
            AND patient.is_deleted = false
            
              AND (coalesce(:#{#searchParam.feeNumber},null) is null or fee_one.fee_number ILIKE CONCAT('%', lower(:#{#searchParam.feeNumber}), '%'))
              AND (coalesce(:#{#searchParam.customerName},null) is null or patient.full_name ILIKE CONCAT('%', lower(:#{#searchParam.customerName}), '%'))
              AND (coalesce(:#{#searchParam.patientPhoneNumber},null) is null or patient.phone_number ILIKE CONCAT('%', lower(:#{#searchParam.patientPhoneNumber}), '%'))
              AND (coalesce(:#{#searchParam.site},null) is null or sys_site.id = :#{#searchParam.site})
              AND (coalesce(:#{#searchParam.department},null) is null or sys_department.id = :#{#searchParam.department})
              AND (coalesce(:#{#searchParam.resource},null) is null or resource_category.id = :#{#searchParam.resource})
              AND (coalesce(:#{#searchParam.doctorEmployee},null) is null or doctor_employee.id = :#{#searchParam.doctorEmployee})
                AND (
                     CAST(:#{#searchParam.isAppointment} AS boolean) IS NULL
                    OR exam_conclusion.appointment_date IS NOT NULL
                )
              AND (coalesce(:fromDate,null) is null or exam.created_at >= :fromDate)
              AND (coalesce(:toDate,null) is null or exam.created_at <= :toDate)
            
            ORDER BY
                exam.id,
                nursing_base.care_count,
                exam_nursing_detail.date
             
        """,
            nativeQuery = true
        )
    fun export(
        @Param("fromDate") fromDate: LocalDateTime?,
        @Param("toDate") toDate: LocalDateTime?,
        searchParam: SearchSpecialityRequest,
        pageable: Pageable): Slice<SpecialityProjection>

    @Query(
        value = """
         SELECT MAX(detailCount)
            FROM (
                SELECT
                    CASE
                        WHEN COUNT(endt.id) OVER (
                            PARTITION BY en.id
                        ) = 0
                        THEN 0
                        ELSE ROW_NUMBER() OVER (
                            PARTITION BY en.id
                            ORDER BY endt.date
                        )
                    END AS detailCount
            
                FROM hms.exam_nursing en
                LEFT JOIN hms.exam_nursing_detail endt
                       ON endt.exam_nursing_id = en.id
            ) t
        """,
        nativeQuery = true
    )
    fun findMaxCareCount(): Int?

    @Query(
        value = """
            WITH nursing_base AS (
                SELECT
                    en.id AS nursing_id,
                    en.exam_id,
                    en.note,
                    en.level,
                    en.doctor_id,
                    ROW_NUMBER() OVER (
                        PARTITION BY en.exam_id
                        ORDER BY en.created_at
                    ) AS care_count
                FROM hms.exam_nursing en
            ),

            fee_one AS (
                SELECT DISTINCT ON (f.register_id)
                    f.register_id,
                    f.fee_number,
                    f.site_id,
                    f.pid
                FROM hms.fee f
                ORDER BY f.register_id, f.created_at DESC
            ),

            service_one AS (
                SELECT DISTINCT ON (r.id)
                    r.id AS register_id,
                    s.name AS serviceName,
                    sc.name AS specialityServiceName,
                    combo.name AS serviceComboName
                FROM hms.register r
                LEFT JOIN hms.register_service rs ON rs.register_id = r.id
                LEFT JOIN system.sys_service s ON s.id = rs.service_id
                LEFT JOIN system.sys_category sc ON sc.id = s.speciality
                LEFT JOIN hms.fee_detail fd ON fd.fee_item_id = rs.id
                LEFT JOIN system.sys_service_combo combo ON combo.id = fd.combo_id
                ORDER BY r.id, rs.created_at
            ),

            icd_group_agg AS (
                SELECT
                    exam_icd.exam_id,
                    STRING_AGG(DISTINCT sys_icd_group.name, ', ' ORDER BY sys_icd_group.name) AS icdGroupName
                FROM hms.exam_icd exam_icd
                LEFT JOIN system.sys_icd sys_icd
                       ON exam_icd.icd_id = sys_icd.id
                LEFT JOIN system.sys_icd_group
                       ON sys_icd.icd_group_id = sys_icd_group.id
                WHERE exam_icd.type = 'DEFINITIVE'
                  AND exam_icd.is_primary = true
                GROUP BY exam_icd.exam_id
            )

            SELECT DISTINCT ON (exam.id)
                exam.id AS exam_id,
                EXTRACT(DAY FROM exam.created_at) AS dayCreatedAt,
                EXTRACT(MONTH FROM exam.created_at) AS monthCreatedAt,
                EXTRACT(YEAR FROM exam.created_at) AS yearCreatedAt,

                sys_site.name AS siteName,
                fee_one.fee_number AS feeNumber,

                patient.full_name AS patientFullName,
                patient.date_of_birth AS patientDateOfBirth,
                genderCategory.name AS genderCategoryName,
                patient.phone_number AS patientPhoneNumber,
                patient.full_address AS patientFullAddress,

                CASE
                    WHEN service_one.serviceName IS NOT NULL
                     AND service_one.specialityServiceName IS NOT NULL
                        THEN service_one.serviceName || ' - ' || service_one.specialityServiceName
                    ELSE COALESCE(service_one.serviceName, service_one.specialityServiceName)
                END AS serviceName,

                service_one.serviceComboName,

                sys_department.name AS departmentName,
                doctor_employee.full_name AS doctorEmployeeName,
                nurse_employee.full_name AS nurseEmployeeName,

                resource_category.name AS resourceVisitName,
                exam_conclusion.definitive_diagnosis AS definitiveDiagnosis,
                icd_group_agg.icdGroupName,
                '' AS nano,
                nurse_level_category.name AS nurseLevelName,
                EXTRACT(DAY FROM exam_conclusion.appointment_date) AS dayAppointmentDate,
                EXTRACT(MONTH FROM exam_conclusion.appointment_date) AS monthAppointmentDate,
                EXTRACT(YEAR FROM exam_conclusion.appointment_date) AS yearAppointmentDate

            FROM hms.exam

            LEFT JOIN nursing_base
                   ON nursing_base.exam_id = exam.id

            LEFT JOIN hms.exam_nursing_detail
                   ON exam_nursing_detail.exam_nursing_id = nursing_base.nursing_id

            LEFT JOIN system.sys_employee exam_nursing_detail_employee
                   ON exam_nursing_detail_employee.id = exam_nursing_detail.nursing_id

            LEFT JOIN system.sys_employee nurse_employee
                   ON nurse_employee.id = nursing_base.doctor_id

            LEFT JOIN hms.register
                   ON register.id = exam.register_id

            LEFT JOIN fee_one
                   ON fee_one.register_id = register.id

            LEFT JOIN system.sys_site
                   ON sys_site.id = fee_one.site_id

            LEFT JOIN hms.patient
                   ON patient.id = fee_one.pid

            LEFT JOIN system.sys_category genderCategory
                   ON genderCategory.id = patient.gender

            LEFT JOIN service_one
                   ON service_one.register_id = register.id

            LEFT JOIN system.sys_department
                   ON sys_department.id = exam.dept_id

            LEFT JOIN system.sys_employee doctor_employee
                   ON doctor_employee.id = exam.doctor_id

            LEFT JOIN system.sys_category resource_category
                   ON resource_category.id = register.resource_visit

            LEFT JOIN hms.exam_conclusion
                   ON exam_conclusion.exam_id = exam.id

            LEFT JOIN system.sys_category nurse_level_category
                   ON nurse_level_category.id = nursing_base.level

            LEFT JOIN icd_group_agg
                   ON icd_group_agg.exam_id = exam.id

            WHERE exam.is_deleted = false
            AND patient.is_deleted = false
            
              AND (coalesce(:#{#searchParam.feeNumber},null) is null or fee_one.fee_number ILIKE CONCAT('%', lower(:#{#searchParam.feeNumber}), '%'))
              AND (coalesce(:#{#searchParam.customerName},null) is null or patient.full_name ILIKE CONCAT('%', lower(:#{#searchParam.customerName}), '%'))
              AND (coalesce(:#{#searchParam.patientPhoneNumber},null) is null or patient.phone_number ILIKE CONCAT('%', lower(:#{#searchParam.patientPhoneNumber}), '%'))
              AND (coalesce(:#{#searchParam.site},null) is null or sys_site.id = :#{#searchParam.site})
              AND (coalesce(:#{#searchParam.department},null) is null or sys_department.id = :#{#searchParam.department})
              AND (coalesce(:#{#searchParam.resource},null) is null or resource_category.id = :#{#searchParam.resource})
              AND (coalesce(:#{#searchParam.doctorEmployee},null) is null or doctor_employee.id = :#{#searchParam.doctorEmployee})
                AND (
                     CAST(:#{#searchParam.isAppointment} AS boolean) IS NULL
                    OR exam_conclusion.appointment_date IS NOT NULL
                )
              AND (coalesce(:fromDate,null) is null or exam.created_at >= :fromDate)
              AND (coalesce(:toDate,null) is null or exam.created_at <= :toDate)
            
            ORDER BY exam.id, exam.created_at DESC
             
        """,
        countQuery = """
             WITH nursing_base AS (
                SELECT
                    en.id AS nursing_id,
                    en.exam_id,
                    en.note,
                    en.level,
                    en.doctor_id,
                    ROW_NUMBER() OVER (
                        PARTITION BY en.exam_id
                        ORDER BY en.created_at
                    ) AS care_count
                FROM hms.exam_nursing en
            ),

            fee_one AS (
                SELECT DISTINCT ON (f.register_id)
                    f.register_id,
                    f.fee_number,
                    f.site_id,
                    f.pid
                FROM hms.fee f
                ORDER BY f.register_id, f.created_at DESC
            ),

            service_one AS (
                SELECT DISTINCT ON (r.id)
                    r.id AS register_id,
                    s.name AS serviceName,
                    sc.name AS specialityServiceName,
                    combo.name AS serviceComboName
                FROM hms.register r
                LEFT JOIN hms.register_service rs ON rs.register_id = r.id
                LEFT JOIN system.sys_service s ON s.id = rs.service_id
                LEFT JOIN system.sys_category sc ON sc.id = s.speciality
                LEFT JOIN hms.fee_detail fd ON fd.fee_item_id = rs.id
                LEFT JOIN system.sys_service_combo combo ON combo.id = fd.combo_id
                ORDER BY r.id, rs.created_at
            ),

            icd_group_agg AS (
                SELECT
                    exam_icd.exam_id,
                    STRING_AGG(DISTINCT sys_icd_group.name, ', ' ORDER BY sys_icd_group.name) AS icdGroupName
                FROM hms.exam_icd exam_icd
                LEFT JOIN system.sys_icd sys_icd
                       ON exam_icd.icd_id = sys_icd.id
                LEFT JOIN system.sys_icd_group
                       ON sys_icd.icd_group_id = sys_icd_group.id
                WHERE exam_icd.type = 'DEFINITIVE'
                  AND exam_icd.is_primary = true
                GROUP BY exam_icd.exam_id
            )
            
            SELECT COUNT(DISTINCT exam.id)
            
            FROM hms.exam
                        LEFT JOIN nursing_base
                   ON nursing_base.exam_id = exam.id

            LEFT JOIN hms.exam_nursing_detail
                   ON exam_nursing_detail.exam_nursing_id = nursing_base.nursing_id

            LEFT JOIN system.sys_employee exam_nursing_detail_employee
                   ON exam_nursing_detail_employee.id = exam_nursing_detail.nursing_id

            LEFT JOIN system.sys_employee nurse_employee
                   ON nurse_employee.id = nursing_base.doctor_id

            LEFT JOIN hms.register
                   ON register.id = exam.register_id

            LEFT JOIN fee_one
                   ON fee_one.register_id = register.id

            LEFT JOIN system.sys_site
                   ON sys_site.id = fee_one.site_id

            LEFT JOIN hms.patient
                   ON patient.id = fee_one.pid

            LEFT JOIN system.sys_category genderCategory
                   ON genderCategory.id = patient.gender

            LEFT JOIN service_one
                   ON service_one.register_id = register.id

            LEFT JOIN system.sys_department
                   ON sys_department.id = exam.dept_id

            LEFT JOIN system.sys_employee doctor_employee
                   ON doctor_employee.id = exam.doctor_id

            LEFT JOIN system.sys_category resource_category
                   ON resource_category.id = register.resource_visit

            LEFT JOIN hms.exam_conclusion
                   ON exam_conclusion.exam_id = exam.id

            LEFT JOIN system.sys_category nurse_level_category
                   ON nurse_level_category.id = nursing_base.level

            LEFT JOIN icd_group_agg
                   ON icd_group_agg.exam_id = exam.id

            WHERE exam.is_deleted = false
            AND patient.is_deleted = false
            
              AND (coalesce(:#{#searchParam.feeNumber},null) is null or fee_one.fee_number ILIKE CONCAT('%', lower(:#{#searchParam.feeNumber}), '%'))
              AND (coalesce(:#{#searchParam.customerName},null) is null or patient.full_name ILIKE CONCAT('%', lower(:#{#searchParam.customerName}), '%'))
              AND (coalesce(:#{#searchParam.patientPhoneNumber},null) is null or patient.phone_number ILIKE CONCAT('%', lower(:#{#searchParam.patientPhoneNumber}), '%'))
              AND (coalesce(:#{#searchParam.site},null) is null or sys_site.id = :#{#searchParam.site})
              AND (coalesce(:#{#searchParam.department},null) is null or sys_department.id = :#{#searchParam.department})
              AND (coalesce(:#{#searchParam.resource},null) is null or resource_category.id = :#{#searchParam.resource})
              AND (coalesce(:#{#searchParam.doctorEmployee},null) is null or doctor_employee.id = :#{#searchParam.doctorEmployee})
                AND (
                     CAST(:#{#searchParam.isAppointment} AS boolean) IS NULL
                    OR exam_conclusion.appointment_date IS NOT NULL
                )
              AND (coalesce(:fromDate,null) is null or exam.created_at >= :fromDate)
              AND (coalesce(:toDate,null) is null or exam.created_at <= :toDate)
              
        """,
        nativeQuery = true
    )
    fun searchSpeciality(
            @Param("fromDate") fromDate: LocalDateTime?,
            @Param("toDate") toDate: LocalDateTime?,
            searchParam: SearchSpecialityRequest,
            pageable: Pageable): Page<SpecialityProjection>


}