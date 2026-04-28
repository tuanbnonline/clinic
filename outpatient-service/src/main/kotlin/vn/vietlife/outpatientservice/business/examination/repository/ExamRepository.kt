package vn.vietlife.outpatientservice.business.examination.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.core.constant.ServiceType
import vn.vietlife.core.constant.outpatient.ExamIcdType
import vn.vietlife.core.constant.outpatient.ExaminationDocType
import vn.vietlife.core.constant.outpatient.ExaminationStatus
import vn.vietlife.core.constant.payment.FeeStatus
import vn.vietlife.outpatientservice.business.examination.dto.request.ExaminationSearch
import vn.vietlife.outpatientservice.business.examination.dto.request.NursingCareSearch
import vn.vietlife.outpatientservice.business.examination.dto.response.projection.ExamHistoryProjection
import vn.vietlife.outpatientservice.business.examination.dto.response.projection.NursingCareProjection
import vn.vietlife.outpatientservice.business.examination.entity.ExamEntity
import vn.vietlife.outpatientservice.business.register.dto.response.IExamPatient
import vn.vietlife.outpatientservice.business.register.dto.response.IOutpatientVisit
import java.util.*

interface ExamRepository : JpaRepository<ExamEntity, UUID>, ExamRepositoryCustom {
    @Query(
        """
            SELECT e.id        AS examId,
               e.exam_number   AS examNumber,
               e.patient_id    AS patientId,
               e.service_id    AS serviceId,
               s.name          AS serviceName,
               e.dept_id       AS deptId,
               d.name          AS deptName,
               e.doctor_id     AS doctorId,
               emp.full_name   AS doctorName,
               e.protocol_id   AS protocolId,
               e.exam_doc_type AS examDocType,
               e.exam_date     AS examDate,
               e.exam_time     AS examTime,
               e.exam_status   AS examStatus,
               e.finished_at   AS finishedAt,
               e.has_survey    AS hasSurvey,
               p.full_name     AS patientName,
               p.full_address  AS patientAddress,
               p.gender        AS patientGender,
               g.name          AS patientGenderName,
               p.year_of_birth AS patientAge,
               p.date_of_birth AS patientBirth,
               en.id           AS nursingId
            FROM hms.exam e
                 LEFT JOIN hms.register r ON r.id = e.register_id
                 LEFT JOIN hms.patient p ON p.id = r.patient_id AND p.is_deleted = FALSE AND p.is_active = TRUE
                 LEFT JOIN hms.exam_nursing en ON e.id = en.exam_id AND r.id = en.register_id
                 LEFT JOIN system.sys_category g ON p.gender = g.id AND g.is_deleted = FALSE AND g.is_active = TRUE
                 LEFT JOIN system.sys_department d ON d.id = e.dept_id AND d.is_deleted = FALSE AND d.is_active = TRUE
                 LEFT JOIN system.sys_employee emp ON emp.id = e.doctor_id AND emp.is_deleted = FALSE AND emp.is_active = TRUE
                 LEFT JOIN system.sys_service s ON s.id = e.service_id AND s.is_deleted = FALSE AND s.is_active = TRUE
            WHERE r.code = :registerCode AND e.is_deleted = FALSE AND e.is_active = TRUE
        """, nativeQuery = true
    )
    fun findByRegisterCode(registerCode: String): List<IExamPatient>

    @Query(
        """
            SELECT DISTINCT r.id        AS registerId,
                r.code                  AS registerCode,
                e.exam_number           AS examNumber,
                p.id                    AS patientId,
                p.code                  AS pid,
                p.full_name             AS fullName,
                p.gender                AS genderId,
                gender.name             AS genderName,
                p.phone_number          AS phoneNumber,
                p.full_address          AS address,
                p.date_of_birth         AS dateOfBirth,
                r.age                   AS age,
                p.id_num                AS citizenId,
                r.prioritize            AS priority,
                r.priority_type         AS priorityId,
                priority.name           AS priorityName,
                ec.definitive_diagnosis AS diagnosis,
                ec.treatment_plan       AS treatmentPlan,
                e.exam_status           AS examinationStatus,
                e.service_id            AS serviceId,
                s.name                  AS serviceName,
                e.doctor_id             AS doctorId,
                emp.full_name           AS doctorName,
                e.created_at            AS createdAt,
                r.register_type         AS registerType,
                rs.type_price_id        AS priceType,
                e.id                    AS examId,
                r.is_appointment        AS isAppointment,
                r.resource_visit        AS resourceVisitId,
                rv.name                 AS resourceVisitName,
                r.resource_user         AS resourceUserId,
                emp.full_name           AS resourceUserName,
                rs.fee_status           AS feeStatus,
                rs.status               AS serviceStatus,
                CASE e.exam_status
                    WHEN 'NEW' THEN 1
                    WHEN 'IN_PROGRESS' THEN 2
                    WHEN 'IN_PROGRESS_PARACLINICAL' THEN 3
                    WHEN 'COMPLETED' THEN 4
                    WHEN 'CANCELED' THEN 5
                    ELSE 99
                END AS examStatusOrder,
                CASE rs.status
                    WHEN 'CREATED' THEN 1
                    WHEN 'PENDING_PAYMENT' THEN 2
                    WHEN 'PENDING_EXECUTION' THEN 3
                    WHEN 'EXECUTING' THEN 4
                    WHEN 'PENDING_CONFIRMATION' THEN 5
                    WHEN 'PENDING_RESULT' THEN 6
                    WHEN 'RELEASE_RESULTS' THEN 7
                    WHEN 'EXECUTED' THEN 8
                    WHEN 'CANCELED' THEN 9
                    ELSE 99
                END AS registerServiceStatusOrder,
                r.register_date, rs.created_at, r.status AS registerStatus
        FROM hms.exam e
         JOIN hms.register r ON e.register_id = r.id
         JOIN hms.register_order ro
                   ON e.id = ro.exam_id AND r.id = ro.register_id AND ro.is_deleted = FALSE AND ro.is_active = TRUE
         JOIN hms.register_service rs
                   ON rs.service_id = e.service_id AND ro.id = rs.register_order_id AND
                      rs.is_active = TRUE AND
                      rs.is_deleted = FALSE
         JOIN hms.patient p ON r.patient_id = p.id
         LEFT JOIN system.sys_category gender ON p.gender = gender.id
         LEFT JOIN system.sys_category priority ON r.priority_type = priority.id
         LEFT JOIN system.sys_service s ON e.service_id = s.id
         LEFT JOIN system.sys_service_group sg ON s.service_group_id = sg.id
         LEFT JOIN system.sys_category groupType ON sg.type_id = groupType.id
         LEFT JOIN hms.exam_conclusion ec ON e.id = ec.exam_id
         LEFT JOIN system.sys_employee emp ON e.doctor_id = emp.id AND emp.is_deleted = false AND emp.is_active = TRUE
         LEFT JOIN system.sys_category rv ON r.resource_visit = rv.id AND rv.is_deleted = FALSE AND rv.is_active = TRUE
         LEFT JOIN system.sys_employee re ON r.resource_user = re.id AND re.is_deleted = FALSE AND re.is_active = TRUE
            WHERE unaccent(p.code) ILIKE unaccent(:#{#examinationSearch.pid})
              AND unaccent(p.full_name) ILIKE unaccent(:#{#examinationSearch.fullName})
              AND unaccent(r.code) ILIKE unaccent(:#{#examinationSearch.registerCode})
              AND (CAST(:#{#examinationSearch.examStatus?.ordinal()} AS int) IS NULL OR e.exam_status = cast(:#{#examinationSearch.examStatus?.name} as hms.examination_status))
              AND (CAST(:#{#examinationSearch.registerServiceStatus?.ordinal()} AS int) IS NULL OR rs.status = 
                    cast(:#{#examinationSearch.registerServiceStatus?.name} as hms.register_service_status))
              AND r.register_date BETWEEN :#{#examinationSearch.registerDateTimeFrom} AND :#{#examinationSearch.registerDateTimeTo}
              AND (CAST(:#{#examinationSearch.departmentId} AS UUID) IS NULL OR e.dept_id = :#{#examinationSearch.departmentId})
              AND (CAST(:#{#examinationSearch.registerType} AS UUID) IS NULL OR r.register_type = :#{#examinationSearch.registerType})
              AND groupType.code = :examinationCode
              AND CASE
                      WHEN r.no_fees = TRUE THEN true
                      ELSE rs.fee_status = cast(:#{#feeStatus?.name } as hms.fee_status)
                END
            AND e.is_active = TRUE AND e.is_deleted = FALSE
            AND rs.is_active = TRUE AND rs.is_deleted = FALSE
        ORDER BY r.register_date DESC, rs.created_at DESC, e.created_at DESC, registerServiceStatusOrder, examStatusOrder
    """, countQuery = """
        SELECT DISTINCT COUNT(1)
        FROM hms.exam e
         JOIN hms.register r ON e.register_id = r.id
         JOIN hms.register_order ro
                   ON e.id = ro.exam_id AND r.id = ro.register_id AND ro.is_deleted = FALSE AND ro.is_active = TRUE
         JOIN hms.register_service rs
                   ON rs.service_id = e.service_id AND ro.id = rs.register_order_id AND
                      rs.is_active = TRUE AND
                      rs.is_deleted = FALSE
         JOIN hms.patient p ON r.patient_id = p.id
         LEFT JOIN system.sys_category gender ON p.gender = gender.id
         LEFT JOIN system.sys_category priority ON r.priority_type = priority.id
         LEFT JOIN system.sys_service s ON e.service_id = s.id
         LEFT JOIN system.sys_service_group sg ON s.service_group_id = sg.id
         LEFT JOIN system.sys_category groupType ON sg.type_id = groupType.id
         LEFT JOIN hms.exam_conclusion ec ON e.id = ec.exam_id
         LEFT JOIN system.sys_employee emp ON e.doctor_id = emp.id AND emp.is_deleted = false AND emp.is_active = TRUE
         LEFT JOIN system.sys_category rv ON r.resource_visit = rv.id AND rv.is_deleted = FALSE AND rv.is_active = TRUE
         LEFT JOIN system.sys_employee re ON r.resource_user = re.id AND re.is_deleted = FALSE AND re.is_active = TRUE
            WHERE unaccent(p.code) ILIKE unaccent(:#{#examinationSearch.pid})
              AND unaccent(p.full_name) ILIKE unaccent(:#{#examinationSearch.fullName})
              AND unaccent(r.code) ILIKE unaccent(:#{#examinationSearch.registerCode})
              AND (CAST(:#{#examinationSearch.examStatus?.ordinal()} AS int) IS NULL OR e.exam_status = cast(:#{#examinationSearch.examStatus?.name} as hms.examination_status))
              AND (CAST(:#{#examinationSearch.registerServiceStatus?.ordinal()} AS int) IS NULL OR rs.status = 
                    cast(:#{#examinationSearch.registerServiceStatus?.name} as hms.register_service_status))
              AND r.register_date BETWEEN :#{#examinationSearch.registerDateTimeFrom} AND :#{#examinationSearch.registerDateTimeTo}
              AND (CAST(:#{#examinationSearch.departmentId} AS UUID) IS NULL OR e.dept_id = :#{#examinationSearch.departmentId})
              AND (CAST(:#{#examinationSearch.registerType} AS UUID) IS NULL OR r.register_type = :#{#examinationSearch.registerType})
              AND groupType.code = :examinationCode
              AND CASE
                      WHEN r.no_fees = TRUE THEN true
                      ELSE rs.fee_status = cast(:#{#feeStatus?.name } as hms.fee_status)
                END
            AND e.is_active = TRUE AND e.is_deleted = FALSE
    """, nativeQuery = true
    )
    fun search(
        examinationSearch: ExaminationSearch,
        examinationCode: String,
        feeStatus: FeeStatus,
        departmentId: UUID?,
        employeeId: UUID?,
        pageable: Pageable,
    ): Page<IOutpatientVisit>

    @Query(
        """
            SELECT DISTINCT r.id        AS registerId,
                r.code                  AS registerCode,
                e.exam_number           AS examNumber,
                p.id                    AS patientId,
                p.code                  AS pid,
                p.full_name             AS fullName,
                p.gender                AS genderId,
                gender.name             AS genderName,
                p.phone_number          AS phoneNumber,
                p.full_address          AS address,
                p.date_of_birth         AS dateOfBirth,
                r.age                   AS age,
                p.id_num                AS citizenId,
                r.prioritize            AS priority,
                r.priority_type         AS priorityId,
                priority.name           AS priorityName,
                ec.definitive_diagnosis AS diagnosis,
                ec.treatment_plan       AS treatmentPlan,
                e.exam_status           AS examinationStatus,
                e.service_id            AS serviceId,
                s.name                  AS serviceName,
                e.doctor_id             AS doctorId,
                emp.full_name           AS doctorName,
                e.created_at            AS createdAt,
                r.register_type         AS registerType,
                rs.type_price_id        AS priceType,
                e.id                    AS examId,
                r.is_appointment        AS isAppointment,
                r.resource_visit        AS resourceVisitId,
                rv.name                 AS resourceVisitName,
                r.resource_user         AS resourceUserId,
                emp.full_name           AS resourceUserName,
                rs.fee_status           AS feeStatus,
                rs.status               AS serviceStatus,
                CASE e.exam_status
                    WHEN 'NEW' THEN 1
                    WHEN 'IN_PROGRESS' THEN 2
                    WHEN 'IN_PROGRESS_PARACLINICAL' THEN 3
                    WHEN 'COMPLETED' THEN 4
                    WHEN 'CANCELED' THEN 5
                    ELSE 99
                END AS examStatusOrder,
                CASE rs.status
                    WHEN 'CREATED' THEN 1
                    WHEN 'PENDING_PAYMENT' THEN 2
                    WHEN 'PENDING_EXECUTION' THEN 3
                    WHEN 'EXECUTING' THEN 4
                    WHEN 'PENDING_CONFIRMATION' THEN 5
                    WHEN 'PENDING_RESULT' THEN 6
                    WHEN 'RELEASE_RESULTS' THEN 7
                    WHEN 'EXECUTED' THEN 8
                    WHEN 'CANCELED' THEN 9
                    ELSE 99
                END AS registerServiceStatusOrder,
                r.register_date, rs.created_at, r.status AS registerStatus,
                r.emergency as emergency
        FROM hms.exam e
         JOIN hms.register r ON e.register_id = r.id
         JOIN hms.register_order ro
                   ON e.id = ro.exam_id AND r.id = ro.register_id AND ro.is_deleted = FALSE AND ro.is_active = TRUE
         JOIN hms.register_service rs
                   ON rs.service_id = e.service_id AND ro.id = rs.register_order_id AND
                      rs.is_active = TRUE AND
                      rs.is_deleted = FALSE
         JOIN hms.patient p ON r.patient_id = p.id
         LEFT JOIN system.sys_category gender ON p.gender = gender.id
         LEFT JOIN system.sys_category priority ON r.priority_type = priority.id
         LEFT JOIN system.sys_service s ON e.service_id = s.id
         LEFT JOIN system.sys_service_group sg ON s.service_group_id = sg.id
         LEFT JOIN system.sys_category groupType ON sg.type_id = groupType.id
         LEFT JOIN hms.exam_conclusion ec ON e.id = ec.exam_id
         LEFT JOIN system.sys_employee emp ON e.doctor_id = emp.id AND emp.is_deleted = false AND emp.is_active = TRUE
         LEFT JOIN system.sys_category rv ON r.resource_visit = rv.id AND rv.is_deleted = FALSE AND rv.is_active = TRUE
         LEFT JOIN system.sys_employee re ON r.resource_user = re.id AND re.is_deleted = FALSE AND re.is_active = TRUE
            WHERE unaccent(p.code) ILIKE unaccent(:#{#examinationSearch.pid})
              AND unaccent(p.full_name) ILIKE unaccent(:#{#examinationSearch.fullName})
              AND unaccent(r.code) ILIKE unaccent(:#{#examinationSearch.registerCode})
              AND (CAST(:#{#examinationSearch.examStatus?.ordinal()} AS int) IS NULL OR e.exam_status = cast(:#{#examinationSearch.examStatus?.name} as hms.examination_status))
              AND (CAST(:#{#examinationSearch.registerServiceStatus?.ordinal()} AS int) IS NULL OR rs.status = 
                    cast(:#{#examinationSearch.registerServiceStatus?.name} as hms.register_service_status))
              AND r.register_date BETWEEN :#{#examinationSearch.registerDateTimeFrom} AND :#{#examinationSearch.registerDateTimeTo}
              AND (CAST(:#{#examinationSearch.departmentId} AS UUID) IS NULL OR e.dept_id = :#{#examinationSearch.departmentId})
              AND (CAST(:#{#examinationSearch.registerType} AS UUID) IS NULL OR r.register_type = :#{#examinationSearch.registerType})
              AND groupType.code = :examinationCode
              AND CASE
                      WHEN r.no_fees = TRUE THEN true
                      ELSE rs.fee_status = cast(:#{#feeStatus?.name } as hms.fee_status)
                END
            AND e.is_active = TRUE AND e.is_deleted = FALSE
            AND rs.is_active = TRUE AND rs.is_deleted = FALSE
            AND (:hasAllowedIds = FALSE OR e.id IN (:allowedIds))
            AND e.site_id = :siteId
        ORDER BY r.register_date DESC, rs.created_at DESC, e.created_at DESC, registerServiceStatusOrder, examStatusOrder
    """, countQuery = """
        SELECT DISTINCT COUNT(1)
        FROM hms.exam e
         JOIN hms.register r ON e.register_id = r.id
         JOIN hms.register_order ro
                   ON e.id = ro.exam_id AND r.id = ro.register_id AND ro.is_deleted = FALSE AND ro.is_active = TRUE
         JOIN hms.register_service rs
                   ON rs.service_id = e.service_id AND ro.id = rs.register_order_id AND
                      rs.is_active = TRUE AND
                      rs.is_deleted = FALSE
         JOIN hms.patient p ON r.patient_id = p.id
         LEFT JOIN system.sys_category gender ON p.gender = gender.id
         LEFT JOIN system.sys_category priority ON r.priority_type = priority.id
         LEFT JOIN system.sys_service s ON e.service_id = s.id
         LEFT JOIN system.sys_service_group sg ON s.service_group_id = sg.id
         LEFT JOIN system.sys_category groupType ON sg.type_id = groupType.id
         LEFT JOIN hms.exam_conclusion ec ON e.id = ec.exam_id
         LEFT JOIN system.sys_employee emp ON e.doctor_id = emp.id AND emp.is_deleted = false AND emp.is_active = TRUE
         LEFT JOIN system.sys_category rv ON r.resource_visit = rv.id AND rv.is_deleted = FALSE AND rv.is_active = TRUE
         LEFT JOIN system.sys_employee re ON r.resource_user = re.id AND re.is_deleted = FALSE AND re.is_active = TRUE
            WHERE unaccent(p.code) ILIKE unaccent(:#{#examinationSearch.pid})
              AND unaccent(p.full_name) ILIKE unaccent(:#{#examinationSearch.fullName})
              AND unaccent(r.code) ILIKE unaccent(:#{#examinationSearch.registerCode})
              AND (CAST(:#{#examinationSearch.examStatus?.ordinal()} AS int) IS NULL OR e.exam_status = cast(:#{#examinationSearch.examStatus?.name} as hms.examination_status))
              AND (CAST(:#{#examinationSearch.registerServiceStatus?.ordinal()} AS int) IS NULL OR rs.status = 
                    cast(:#{#examinationSearch.registerServiceStatus?.name} as hms.register_service_status))
              AND r.register_date BETWEEN :#{#examinationSearch.registerDateTimeFrom} AND :#{#examinationSearch.registerDateTimeTo}
              AND (CAST(:#{#examinationSearch.departmentId} AS UUID) IS NULL OR e.dept_id = :#{#examinationSearch.departmentId})
              AND (CAST(:#{#examinationSearch.registerType} AS UUID) IS NULL OR r.register_type = :#{#examinationSearch.registerType})
              AND groupType.code = :examinationCode
              AND CASE
                      WHEN r.no_fees = TRUE THEN true
                      ELSE rs.fee_status = cast(:#{#feeStatus?.name } as hms.fee_status)
                END
            AND e.is_active = TRUE AND e.is_deleted = FALSE
            AND (:hasAllowedIds = FALSE OR e.id IN (:allowedIds))
            AND e.site_id = :siteId
    """, nativeQuery = true
    )
    fun searchScope(
        examinationSearch: ExaminationSearch,
        examinationCode: String,
        feeStatus: FeeStatus,
        departmentId: UUID?,
        employeeId: UUID?,
        hasAllowedIds: Boolean,
        allowedIds: List<UUID>,
        siteId: UUID,
        pageable: Pageable,
    ): Page<IOutpatientVisit>

    @Query(
        """
        SELECT r.request_type                 AS medicalTreatmentType,
               c.name                         AS medicalTreatmentName,
               r.site_id                      AS siteId,
               s.name                         AS siteName,
               r.register_date                AS receptionTime,
               r.id                           AS registerId,
               r.code                         AS registerCode,
               e.id                           AS examId,
               e.exam_number                  AS examNumber,
               ep.id                          AS prescriptionId,
               ep.code                        AS prescriptionCode,
               (SELECT STRING_AGG(ei.icd_code, ', ')
                FROM hms.exam_icd ei
                WHERE ei.exam_id = e.id
                  AND ei.type = CAST(:#{#examIcdType.name} AS hms.exam_icd_type)) AS icdCodes,
               e.exam_status                  AS examStatus,
               e.finished_at                  AS finishedAt
        FROM hms.register r
                 JOIN hms.exam e ON e.register_id = r.id AND e.patient_id = r.patient_id
                 LEFT JOIN system.sys_category c ON c.id = r.request_type AND c.is_deleted = false AND c.is_active = true
                 LEFT JOIN system.sys_site s ON s.id = r.site_id AND s.is_deleted = false AND s.is_active = true
                 LEFT JOIN hms.exam_prescription ep ON ep.exam_id = e.id
        WHERE r.patient_id = :patientId
        ORDER BY
          split_part(e.exam_number, '-', 1) DESC ,
          split_part(e.exam_number, '-', 2)::int DESC 
""", nativeQuery = true
    )
    fun getExamHistory(patientId: UUID, examIcdType: ExamIcdType): List<ExamHistoryProjection>

    fun countByRegisterId(registerId: UUID): Long
    fun findByRegisterIdAndIsDeletedFalse(registerId: UUID): List<ExamEntity>

    @Query(
        """
        SELECT e FROM ExamEntity e WHERE e.registerId = :registerId AND e.examDocType = :primary
    """
    )
    fun findPrimaryExamByRegister(registerId: UUID, primary: ExaminationDocType): ExamEntity?
    fun findAllByRegisterIdAndExamStatus(registerId: UUID, examStatus: ExaminationStatus): List<ExamEntity>

    @Query(
        """
        SELECT en.id                                    AS nursingId,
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
               (SELECT MAX(endt.date)
                 FROM hms.exam_nursing_detail endt
                 WHERE endt.exam_nursing_id = en.id
                )                                       AS latestNursingAt,
               en.note                                  AS note,
               en.status                                AS nursingStatus
        FROM hms.exam e
                 JOIN hms.register r ON e.register_id = r.id
                 JOIN hms.patient p ON e.patient_id = p.id AND p.is_deleted = false AND p.is_active = true
                 LEFT JOIN system.sys_category gender
                           on p.gender = gender.id and gender.is_active = true and gender.is_deleted = false
                 LEFT JOIN system.sys_category registerType
                           on r.request_type = registerType.id and registerType.is_active = true and
                              registerType.is_deleted = false
                 LEFT JOIN system.sys_department d ON e.dept_id = d.id AND d.is_deleted = false AND d.is_active = true
                 LEFT JOIN system.sys_service s ON e.service_id = s.id AND s.is_deleted = false AND s.is_active = true
                 LEFT JOIN hms.exam_icd ei ON e.id = ei.exam_id AND ei.type = CAST(:#{#examIdcType.name} AS hms.exam_icd_type) AND ei.is_primary = true
                 LEFT JOIN system.sys_employee emp ON e.doctor_id = emp.id AND emp.is_deleted = false AND emp.is_active = true
                 JOIN hms.exam_nursing en ON e.id = en.exam_id
                 LEFT JOIN system.sys_category level ON en.level = level.id and level.is_active = true and level.is_deleted = false
        WHERE p.code ILIKE :#{#searchModel.pid}
          AND r.code ILIKE :#{#searchModel.registerCode}
          AND p.full_name ILIKE :#{#searchModel.fullName}
          AND (CAST(:#{#searchModel.doctorId} as uuid) IS NULL OR emp.id = :#{#searchModel.doctorId})
          AND e.exam_date BETWEEN :#{#searchModel.examDateFrom} AND :#{#searchModel.examDateTo}
          AND (CAST(:#{#searchModel.departmentId} as uuid) IS NULL OR d.id = :#{#searchModel.departmentId})
          AND (CAST(:#{#searchModel.registerTypeId} as uuid) IS NULL OR registerType.id = :#{#searchModel.registerTypeId})
          AND (CAST(:#{#searchModel.nursingLevel} as uuid) IS NULL OR en.level = :#{#searchModel.nursingLevel})
          AND (
            :filterNursingDate = false
            OR
            EXISTS (
                SELECT 1
                FROM hms.exam_nursing_detail endt
                WHERE endt.exam_nursing_id = en.id
                  AND endt.date BETWEEN :#{#searchModel.nursingDateFrom}
                                    AND :#{#searchModel.nursingDateTo}
            )
        )
        AND e.site_id = :siteId
        ORDER BY e.exam_date DESC
    """,
        countQuery = """
        SELECT COUNT(*)
        FROM hms.exam e
                 JOIN hms.register r ON e.register_id = r.id
                 JOIN hms.patient p ON e.patient_id = p.id AND p.is_deleted = false AND p.is_active = true
                 LEFT JOIN system.sys_category gender
                           on p.gender = gender.id and gender.is_active = true and gender.is_deleted = false
                 LEFT JOIN system.sys_category registerType
                           on r.request_type = registerType.id and registerType.is_active = true and
                              registerType.is_deleted = false
                 LEFT JOIN system.sys_department d ON e.dept_id = d.id AND d.is_deleted = false AND d.is_active = true
                 LEFT JOIN system.sys_service s ON e.service_id = s.id AND s.is_deleted = false AND s.is_active = true
                 LEFT JOIN hms.exam_icd ei ON e.id = ei.exam_id AND ei.type = CAST(:#{#examIdcType.name} AS hms.exam_icd_type) AND ei.is_primary = true
                 LEFT JOIN system.sys_employee emp ON e.doctor_id = emp.id AND emp.is_deleted = false AND emp.is_active = true
                 JOIN hms.exam_nursing en ON e.id = en.exam_id
                 LEFT JOIN system.sys_category level ON en.level = level.id and level.is_active = true and level.is_deleted = false
        WHERE p.code ILIKE :#{#searchModel.pid}
          AND r.code ILIKE :#{#searchModel.registerCode}
          AND p.full_name ILIKE :#{#searchModel.fullName}
          AND (CAST(:#{#searchModel.doctorId} as uuid) IS NULL OR emp.id = :#{#searchModel.doctorId})
          AND e.exam_date BETWEEN :#{#searchModel.examDateFrom} AND :#{#searchModel.examDateTo}
          AND (CAST(:#{#searchModel.departmentId} as uuid) IS NULL OR d.id = :#{#searchModel.departmentId})
          AND (CAST(:#{#searchModel.registerTypeId} as uuid) IS NULL OR registerType.id = :#{#searchModel.registerTypeId})
          AND (CAST(:#{#searchModel.nursingLevel} as uuid) IS NULL OR en.level = :#{#searchModel.nursingLevel})
          AND (
            :filterNursingDate = false
            OR
            EXISTS (
                SELECT 1
                FROM hms.exam_nursing_detail endt
                WHERE endt.exam_nursing_id = en.id
                  AND endt.date BETWEEN :#{#searchModel.nursingDateFrom}
                                    AND :#{#searchModel.nursingDateTo}
            )
        )
        AND e.site_id = :siteId
    """,
        nativeQuery = true
    )
    fun findNursingExams(
        filterNursingDate: Boolean,
        searchModel: NursingCareSearch,
        examIdcType: ExamIcdType,
        siteId: UUID,
        pageable: Pageable,
    ): Page<NursingCareProjection>

    @Query(
        """
        SELECT *
        FROM hms.exam e
        WHERE e.patient_id = :patientId
            AND e.register_id = :registerId
            AND e.is_deleted = FALSE
            AND e.is_active = TRUE
    """, nativeQuery = true
    )
    fun findAllByPatientIdAndRegisterId(patientId: UUID, registerId: UUID): List<ExamEntity>

    @Query(
        """
        select exists(
            select s.name,serviceType.name,serviceType.code
            from system.sys_service s
                     left join system.sys_service_group sg on s.service_group_id = sg.id and sg.is_deleted = false
                     left join system.sys_category serviceType on serviceType.id = sg.type_id and serviceType.is_deleted = false
            where s.id = :serviceId and serviceType.code = :serviceTypeCode
        )
    """, nativeQuery = true
    )
    fun isMedicalExamService(serviceId: UUID?, serviceTypeCode: String = ServiceType.KB.code): Boolean

    @Query(
        """
            select s.id
            from system.sys_service s
                     left join system.sys_service_group sg on s.service_group_id = sg.id and sg.is_deleted = false and s.is_active = true
                     left join system.sys_category serviceType on serviceType.id = sg.type_id and serviceType.is_deleted = false AND serviceType.is_active = true
            where s.id IN (:serviceIds) and serviceType.code = :serviceTypeCode
    """, nativeQuery = true
    )
    fun findMedicalExamServices(serviceIds: List<UUID>, serviceTypeCode: String = ServiceType.KB.code): List<UUID>

    fun deleteByRegisterId(registerId: UUID): List<ExamEntity>

    fun countByRegisterIdAndIsActiveTrueAndIsDeletedFalse(registerId: UUID): Long

    fun findAllByIdInAndIsDeletedFalse(ids: List<UUID>): List<ExamEntity>

    fun findAllByRegisterIdAndIsDeletedFalse(registerId: UUID): List<ExamEntity>
}