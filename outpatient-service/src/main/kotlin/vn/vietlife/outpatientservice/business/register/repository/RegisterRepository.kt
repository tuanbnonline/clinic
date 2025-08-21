package vn.vietlife.outpatientservice.business.register.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.outpatientservice.business.examination.dto.response.projection.FeeHistoryProjection
import vn.vietlife.outpatientservice.business.register.constants.ExaminationDocType
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterSearchModel
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterVitalSignSearch
import vn.vietlife.outpatientservice.business.register.dto.response.IOutpatientVisit
import vn.vietlife.outpatientservice.business.register.dto.response.RegisterCategoryResponse
import vn.vietlife.outpatientservice.business.register.dto.response.RegisterProjection
import vn.vietlife.outpatientservice.business.register.dto.response.RegisterVitalSignResponse
import vn.vietlife.outpatientservice.business.register.dto.response.projection.RegisterHistoryProjection
import vn.vietlife.outpatientservice.business.register.dto.response.projection.RegisterStandaloneServiceProjection
import vn.vietlife.outpatientservice.business.register.dto.response.projection.SummaryPatientProjection
import vn.vietlife.outpatientservice.business.register.entity.RegisterEntity
import vn.vietlife.utils.constant.FeeStatus
import java.util.*


interface RegisterRepository : JpaRepository<RegisterEntity, UUID> {

    @Query(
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
            r.created_by AS createdBy,
            createdBy.name AS createdByName,
            r.register_note AS note,
            exists(SELECT f.id
                FROM hms.fee f 
                WHERE f.register_id = r.id AND f.is_active = true AND f.is_deleted = false
                AND f.fee_status = :feeStatus
            ) as  isUnpaid
        FROM hms.register r
            JOIN hms.patient p ON r.patient_id = p.id
            LEFT JOIN system.sys_category c ON p.gender = c.id AND c.is_deleted = false AND c.is_active = true
            LEFT JOIN system.sys_category requestType ON r.request_type = requestType.id AND requestType.is_deleted = false AND requestType.is_active = true
            LEFT JOIN hms.exam ex ON ex.register_id = r.id AND ex.is_deleted = false AND ex.is_active = true AND ex.exam_doc_type = :examDocType
            LEFT JOIN system.sys_employee doctor ON ex.doctor_id = doctor.id AND doctor.is_deleted = false AND doctor.is_active = true 
            LEFT JOIN system.sys_department dept ON ex.dept_id = dept.id AND dept.is_deleted = false AND dept.is_active = true 
            LEFT JOIN system.sys_employee createdBy ON r.created_by = createdBy.id AND createdBy.is_deleted = false AND createdBy.is_active = true
        WHERE 
            (COALESCE(:#{#searchModel.fullName}, NULL) IS NULL OR LOWER(UNACCENT(p.full_name)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#searchModel.fullName}, '%')))
        AND (COALESCE(:#{#searchModel.registerCode}, NULL) IS NULL OR LOWER(UNACCENT(r.code)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#searchModel.registerCode}, '%')))
        AND (COALESCE(:#{#searchModel.patientCode}, NULL) IS NULL OR LOWER(UNACCENT(p.code)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#searchModel.patientCode}, '%')))
        AND (COALESCE(:#{#searchModel.fromDateOfBirth}, NULL) IS NULL OR p.date_of_birth >= :#{#searchModel.fromDateOfBirth})
        AND (COALESCE(:#{#searchModel.toDateOfBirth}, NULL) IS NULL OR p.date_of_birth <= :#{#searchModel.toDateOfBirth})
        AND (COALESCE(:#{#searchModel.gender}, NULL) IS NULL OR p.gender = :#{#searchModel.gender})
        AND (COALESCE(:#{#searchModel.phoneNumber}, NULL) IS NULL OR LOWER(UNACCENT(p.phone_number)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#searchModel.phoneNumber}, '%')))  )
        AND (COALESCE(:#{#searchModel.createdBy}, NULL) IS NULL OR r.created_by = :#{#searchModel.createdBy})
        AND (COALESCE(:#{#searchModel.requestType}, NULL) IS NULL OR r.request_type = :#{#searchModel.requestType})
        AND (COALESCE(:#{#searchModel.registerDateFromDate}, NULL) IS NULL OR r.register_date >= :#{#searchModel.registerDateFromDate})
        AND (COALESCE(:#{#searchModel.registerDateToDate}, NULL) IS NULL OR r.register_date <= :#{#searchModel.registerDateToDate})
        AND (COALESCE(:#{#searchModel.statusId}, NULL) IS NULL OR r.status = :#{#searchModel.statusId})
        AND r.is_deleted = false
        AND r.is_active = true
        AND p.is_deleted = false
        AND p.is_active = true
    """,
        countQuery = """
        SELECT count(1)
        FROM hms.register r
            JOIN hms.patient p ON r.patient_id = p.id
        WHERE 
            (COALESCE(:#{#searchModel.fullName}, NULL) IS NULL OR LOWER(UNACCENT(p.full_name)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#searchModel.fullName}, '%')))
        AND (COALESCE(:#{#searchModel.registerCode}, NULL) IS NULL OR LOWER(UNACCENT(r.code)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#searchModel.registerCode}, '%')))
        AND (COALESCE(:#{#searchModel.patientCode}, NULL) IS NULL OR LOWER(UNACCENT(p.code)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#searchModel.patientCode}, '%')))
        AND (COALESCE(:#{#searchModel.fromDateOfBirth}, NULL) IS NULL OR p.date_of_birth >= :#{#searchModel.fromDateOfBirth})
        AND (COALESCE(:#{#searchModel.toDateOfBirth}, NULL) IS NULL OR p.date_of_birth <= :#{#searchModel.toDateOfBirth})
        AND (COALESCE(:#{#searchModel.gender}, NULL) IS NULL OR p.gender = :#{#searchModel.gender})
        AND (COALESCE(:#{#searchModel.phoneNumber}, NULL) IS NULL OR LOWER(UNACCENT(p.phone_number)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#searchModel.phoneNumber}, '%')))  )
        AND (COALESCE(:#{#searchModel.createdBy}, NULL) IS NULL OR r.created_by = :#{#searchModel.createdBy})
        AND (COALESCE(:#{#searchModel.requestType}, NULL) IS NULL OR r.request_type = :#{#searchModel.requestType})
        AND (COALESCE(:#{#searchModel.registerDateFromDate}, NULL) IS NULL OR r.register_date >= :#{#searchModel.registerDateFromDate})
        AND (COALESCE(:#{#searchModel.registerDateToDate}, NULL) IS NULL OR r.register_date <= :#{#searchModel.registerDateToDate})
        AND (COALESCE(:#{#searchModel.statusId}, NULL) IS NULL OR r.status = :#{#searchModel.statusId})
        AND r.is_deleted = false
        AND r.is_active = true
        AND p.is_deleted = false
        AND p.is_active = true
    """, nativeQuery = true
    )
    fun search(
        searchModel: RegisterSearchModel,
        pageable: Pageable,
        examDocType: ExaminationDocType = ExaminationDocType.PRIMARY,
        feeStatus: FeeStatus = FeeStatus.UNPAID,
    ): Page<RegisterProjection>

    fun findByCodeLikeIgnoreCaseAndIsDeletedFalseAndIsActiveTrue(code: String): List<RegisterCategoryResponse>
    fun findByCodeAndIsDeletedFalseAndIsActiveTrue(code: String): RegisterCategoryResponse
    fun findByPatientIdAndIsDeletedFalseAndIsActiveTrue(patientId: UUID): List<RegisterCategoryResponse>

    @Query(
        """
            SELECT r.id                    AS registerId,
                   r.code                  AS registerCode,
                   p.id                    AS patientId,
                   p.code                  AS pid,
                   p.full_name             AS fullName,
                   p.gender                AS genderId,
                   gender.name             AS genderName,
                   p.phone_number          AS phoneNumber,
                   p.full_address          AS address,
                   p.date_of_birth         AS dateOfBirth,
                   p.year_of_birth         AS yearOfBirth,
                   p.id_num                AS citizenId,
                   r.prioritize            AS priority,
                   r.priority_type         AS priorityId,
                   priority.name           AS priorityName,
                   ec.definitive_diagnosis AS diagnosis,
                   ec.treatment_plan       AS treatmentPlanId,
                   treatmentPlan.name      AS treatmentPlanName,
                   r.status                AS examinationStatus,
                   e.service_id            AS serviceId,
                   s.name                  AS serviceName,
                   e.doctor_id             AS doctorId,
                   emp.full_name           AS doctorName,
                   r.created_at            AS createdAt,
                   r.register_type         AS registerType
            FROM hms.register r
                     LEFT JOIN hms.patient p ON r.patient_id = p.id
                     LEFT JOIN system.sys_category gender ON p.gender = gender.id
                     LEFT JOIN system.sys_category priority ON r.priority_type = priority.id
                     LEFT JOIN hms.exam e ON r.id = e.register_id AND e.exam_doc_type = :examDocType
                     LEFT JOIN hms.exam_conclusion ec ON e.id = ec.exam_id
                     LEFT JOIN system.sys_category treatmentPlan ON ec.treatment_plan = treatmentPlan.id
                     LEFT JOIN system.sys_service s ON e.service_id = s.id AND s.is_deleted = false AND s.is_active = true
                     LEFT JOIN system.sys_employee emp ON e.doctor_id = emp.id AND emp.is_deleted = false AND emp.is_active = true
            WHERE r.code = :registerCode
    """, nativeQuery = true
    )
    fun findOutpatientVisitByCode(registerCode: String, examDocType: ExaminationDocType = ExaminationDocType.PRIMARY): IOutpatientVisit

    @Query(
        """
            SELECT f.fee_type          AS feeType,
                   CASE
                       WHEN fd.register_order_number IS NOT NULL AND fd.register_order_number <> '' THEN
                               (SELECT s.name FROM system.sys_service s WHERE s.id = fd.fee_item_id)
                       WHEN fd.is_combo = TRUE THEN (SELECT sc.name FROM system.sys_service_combo sc WHERE sc.id = fd.fee_item_id)
                       END             AS name,
                   CASE
                       WHEN fd.register_order_number IS NOT NULL AND fd.register_order_number <> '' THEN
                           (SELECT rs.created_at
                            FROM hms.register_service rs
                            WHERE rs.register_id = r.id
                            limit 1)
                       WHEN fd.is_combo = TRUE THEN (SELECT scc.contract_time
                                                     FROM hms.service_combo_customer scc
                                                     WHERE scc.id = fd.fee_item_id)
                       END             AS prescribeTime,
                   CASE
                       WHEN fd.register_order_number IS NOT NULL AND fd.register_order_number <> '' THEN
                           (SELECT e.full_name
                            FROM hms.register_service rs
                                     LEFT JOIN system.sys_employee e ON e.id = rs.user_order
                            WHERE rs.register_id = r.id
                            limit 1)
                       WHEN fd.is_combo = TRUE THEN (SELECT e.full_name
                                                     FROM hms.service_combo_customer scc
                                                              LEFT JOIN system.sys_employee e ON e.id = scc.employee_id
                                                     WHERE scc.id = fd.fee_item_id)
                       END             AS prescriber,
                   fd.quantity         AS quantity,
                   fd.fee_price_cash   AS price,
                   fd.fee_total_amount AS totalAmount,
                   fd.fee_discount     AS discountAmount,
                   fd.fee_paid         AS paymentAmount,
                   fd.fee_status       AS paymentStatus,
                   f.fee_number        AS feeNumber,
                   CONCAT(f.fee_date, ' ', f.fee_time) AS paymentTime,
                   fd.usage_status     AS usageStatus
            FROM hms.fee_detail fd
                     LEFT JOIN hms.fee f ON f.id = fd.fee_id
                     LEFT JOIN hms.register r ON r.id = f.register_id
            WHERE r.id = :registerId
            ORDER BY
                f.fee_date DESC,
                f.fee_time DESC 
    """, nativeQuery = true
    )
    fun getFeeHistories(registerId: UUID): List<FeeHistoryProjection>

    @Query(
        """
        SELECT new vn.vietlife.outpatientservice.business.register.dto.response.RegisterVitalSignResponse(r, p)
        FROM RegisterEntity r
            LEFT JOIN PatientEntity p ON p.id = r.patientId AND p.isDeleted = false AND p.isActive = true
        WHERE CAST(FUNCTION('unaccent', p.fullName) AS STRING) ILIKE CAST(FUNCTION('unaccent', :#{#searchParam.patientName}) AS STRING)  
            AND CAST(FUNCTION('unaccent', r.code) AS STRING) ILIKE CAST(FUNCTION('unaccent', :#{#searchParam.registerNumber}) AS STRING)  
            AND CAST(FUNCTION('unaccent', p.code) AS STRING) ILIKE CAST(FUNCTION('unaccent', :#{#searchParam.pid}) AS STRING) 
            AND (:#{#searchParam.birthDate} IS NULL OR p.dateOfBirth = :#{#searchParam.birthDate})
            AND (:#{#searchParam.gender} IS NULL OR p.gender = :#{#searchParam.gender})
            AND CAST(FUNCTION('unaccent', p.phoneNumber) AS STRING) ILIKE CAST(FUNCTION('unaccent', :#{#searchParam.phoneNumber}) AS STRING)
            AND (:#{#searchParam.requestType} IS NULL OR r.requestType = :#{#searchParam.requestType})
            AND r.isDeleted = false AND r.isActive = true
    """
    )
    fun searchRegisterVitalSign(
        searchParam: RegisterVitalSignSearch,
        pageable: Pageable
    ): Page<RegisterVitalSignResponse>

    @Query(
        """
        SELECT 
               p.id                   AS patientId,
               p.code                 AS pid,
               r.id                   AS registerId,
               r.code                 AS registerCode,
               r.register_type        AS registerType,
               p.full_name            AS fullName,
               p.date_of_birth        AS dateOfBirth,
               p.gender               AS genderId,
               gender.name            AS genderName,
               p.phone_number         AS phoneNumber,
               p.full_address         AS address,
               r.resource_visit       AS resourceVisitId,
               resourceVisit.name     AS resourceVisitName,
               r.resource_user        AS resourceUserId,
               resourceUser.full_name AS resourceUserName,
               r.register_date        AS registerDate
        FROM hms.register r
                 LEFT JOIN hms.patient p ON p.id = r.patient_id AND p.is_deleted = false AND p.is_active = true
                 LEFT JOIN system.sys_category gender
                           ON gender.id = p.gender AND gender.is_deleted = false AND gender.is_active = true
                 LEFT JOIN system.sys_category resourceVisit
                           ON resourceVisit.id = r.resource_visit AND resourceVisit.is_deleted = false AND
                              resourceVisit.is_active = true
                 LEFT JOIN system.sys_employee resourceUser
                           ON resourceUser.id = r.resource_user AND resourceUser.is_deleted = false AND
                              resourceUser.is_active = true
        WHERE r.code = :registerCode
          AND r.is_deleted = false
          AND r.is_active = true
    """, nativeQuery = true
    )
    fun findRegisterStandaloneService(registerCode: String): RegisterStandaloneServiceProjection?

    @Query(
        """
        with totalPayment as(
            SELECT f.register_id AS registerId, sum(COALESCE(f.fee_payment,0)) AS totalPay
            FROM hms.fee f 
            WHERE f.is_deleted = false AND f.is_active = true
            AND f.is_cancel = false AND f.is_refund = false
            GROUP BY f.register_id
        )    
            
        SELECT re.*,
            dept.name AS deptName,
            doctor.full_name AS doctorName,
            ec.treatment_conclusion AS treatmentConclusion,
            ec.appointment_date AS appointmentDate,
            tp.totalPay AS totalPay
        FROM hms.register re
            LEFT JOIN hms.exam ex ON re.id = ex.register_id AND ex.is_deleted = false AND ex.is_active = true AND ex.exam_doc_type = :examDocType
            LEFT JOIN hms.exam_conclusion ec ON ec.exam_id = ex.id
            LEFT JOIN system.sys_employee doctor ON ex.doctor_id = doctor.id AND doctor.is_deleted = false AND doctor.is_active = true 
            LEFT JOIN system.sys_department dept ON ex.dept_id = dept.id AND dept.is_deleted = false AND dept.is_active = true
            LEFT JOIN totalPayment tp ON tp.registerId = re.id 
        WHERE re.patient_id = :patientId
        AND re.is_deleted = false AND re.is_active = true
    """, countQuery = """
        SELECT count(1)
        FROM hms.register re
        WHERE re.patient_id = :patientId
        AND re.is_deleted = false AND re.is_active = true
    """, nativeQuery = true
    )
    fun getAllRegisterByPatientId(
        patientId: UUID, pageable: Pageable,
        examDocType: ExaminationDocType = ExaminationDocType.PRIMARY,
        feeStatus: FeeStatus = FeeStatus.UNPAID,
    ): Page<RegisterHistoryProjection>

    @Query(
        """
        SELECT 
         4000033200  as totalPaymentOfServiceCombo,
         345345345  as totalPaymentOfOutServiceCombo,
         345345345  as totalPaymentOfPrescription,
         234234234  as totalPaymentOfRetailPres,
         4 AS numberOfOutPatient,
         2  as numberOfInPatient,
         9  as totalPrescription,
         10  as totalRetailPres
    """, nativeQuery = true
    )
    fun getSummaryByPatientId(patientId: UUID): SummaryPatientProjection
}