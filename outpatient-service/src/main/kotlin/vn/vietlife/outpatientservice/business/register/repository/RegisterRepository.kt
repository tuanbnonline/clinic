package vn.vietlife.outpatientservice.business.register.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.core.constant.outpatient.ExaminationDocType
import vn.vietlife.core.constant.payment.FeeStatus
import vn.vietlife.outpatientservice.business.examination.dto.response.projection.FeeHistoryProjection
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterSaleLineSearch
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterSearchModel
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterVitalSignSearch
import vn.vietlife.outpatientservice.business.register.dto.response.*
import vn.vietlife.outpatientservice.business.register.dto.response.projection.RegisterEntityProjection
import vn.vietlife.outpatientservice.business.register.dto.response.projection.RegisterHistoryProjection
import vn.vietlife.outpatientservice.business.register.dto.response.projection.RegisterStandaloneServiceProjection
import vn.vietlife.outpatientservice.business.register.dto.response.projection.SummaryPatientProjection
import vn.vietlife.outpatientservice.business.register.entity.RegisterEntity
import java.time.LocalDateTime
import java.util.*


interface RegisterRepository : JpaRepository<RegisterEntity, UUID>, RegisterRepositoryCustom {

    @Query(
        """
        select 
            r.id as id,
            p.code as patientCode,
            r.code as registerCode,
            p.full_name as fullName,
            p.date_of_birth as dateOfBirth,
            c.name as gender,
            p.phone_number as phoneNumber,
            r.created_at as createdAt,
            r.register_date as registerDate,
            p.address as address,
            p.full_address as fullAddress,
            r.request_type as requestType,
            requestType.name as requestTypeName,
            ex.doctor_id as doctorId,
            doctor.name as doctorName,
            ex.dept_id as deptId,
            dept.name as deptName,
            r.register_emp_id as registerEmpId,
            e.full_name as registerEmpName,
            r.register_note as note,
            p.id as patientId,
            visitType.name as visitTypeName,
            r.emergency as emergency
        from hms.register r
            join hms.patient p on r.patient_id = p.id
            left join system.sys_category c on p.gender = c.id and c.is_deleted = false and c.is_active = true
            left join system.sys_category requestType on r.request_type = requestType.id and requestType.is_deleted = false and requestType.is_active = true
            left join hms.exam ex on ex.register_id = r.id and ex.is_deleted = false and ex.is_active = true and ex.exam_doc_type = cast(:#{#examDocType?.name} as hms.examination_doc_type)
            left join system.sys_employee doctor on ex.doctor_id = doctor.id and doctor.is_deleted = false and doctor.is_active = true 
            left join system.sys_department dept on ex.dept_id = dept.id and dept.is_deleted = false and dept.is_active = true 
            left join system.sys_employee e on r.register_emp_id = e.id and e.is_deleted = false and e.is_active = true
            left join system.sys_category visitType on r.visit_type = visitType.id and visitType.is_deleted = false and visitType.is_active = true
        where 
            (coalesce(:#{#searchModel.fullName},null) is null or lower(p.full_name) like concat('%',lower(:#{#searchModel.fullName}),'%') )
        and (coalesce(:#{#searchModel.registerCode},null) is null or lower(r.code) like concat('%',lower(:#{#searchModel.registerCode}),'%') )
        and (coalesce(:#{#searchModel.patientCode},null) is null or lower(p.code) like concat('%',lower(:#{#searchModel.patientCode}),'%') )
        and (coalesce(:#{#searchModel.patientId},null) is null or p.id = :#{#searchModel.patientId})
        and (coalesce(:#{#searchModel.fromDateOfBirth},null) is null or p.date_of_birth >= :#{#searchModel.fromDateOfBirth} )
        and (coalesce(:#{#searchModel.toDateOfBirth},null) is null or p.date_of_birth <= :#{#searchModel.toDateOfBirth} )
        and (coalesce(:#{#searchModel.gender},null) is null or p.gender = :#{#searchModel.gender} )
        and (coalesce(:#{#searchModel.phoneNumber},null) is null or lower(p.phone_number) like concat('%',lower(:#{#searchModel.phoneNumber}),'%')  )
        and (coalesce(:#{#searchModel.createdBy},null) is null or r.created_by = :#{#searchModel.createdBy} )
        and (coalesce(:#{#searchModel.requestType},null) is null or r.request_type = :#{#searchModel.requestType} )
        and (coalesce(:#{#searchModel.registerDateFromDate},null) is null or date(r.register_date) >= :#{#searchModel.registerDateFromDate} )
        and (coalesce(:#{#searchModel.registerDateToDate},null) is null or date(r.register_date) <= :#{#searchModel.registerDateToDate} )
        and (coalesce(:#{#searchModel.registerEmpId},null) is null or r.register_emp_id = :#{#searchModel.registerEmpId} )
        and (:#{#searchModel.visitTypeNull} or r.visit_type in (:#{#searchModel.visitType} ))
        and (coalesce(:siteId,null) is null or r.site_id = :siteId )
        and r.is_deleted = false
        and r.is_active = true
        and p.is_deleted = false
        and p.is_active = true
    """,
        countQuery = """
        select count(distinct r.id)
        from hms.register r
            join hms.patient p on r.patient_id = p.id
            left join hms.exam ex on ex.register_id = r.id and ex.is_deleted = false and ex.is_active = true 
                 and ex.exam_doc_type = cast(:#{#examDocType?.name} as hms.examination_doc_type)
        where 
            r.is_deleted = false and r.is_active = true
            and p.is_deleted = false and p.is_active = true
            and (coalesce(:#{#searchModel.fullName}, null) is null or lower(p.full_name) like concat('%', lower(:#{#searchModel.fullName}), '%'))
            and (coalesce(:#{#searchModel.registerCode}, null) is null or lower(r.code) like concat('%', lower(:#{#searchModel.registerCode}), '%'))
            and (coalesce(:#{#searchModel.patientCode}, null) is null or lower(p.code) like concat('%', lower(:#{#searchModel.patientCode}), '%'))
            and (coalesce(:#{#searchModel.patientId}, null) is null or p.id = :#{#searchModel.patientId})
            and (coalesce(:#{#searchModel.fromDateOfBirth}, null) is null or p.date_of_birth >= :#{#searchModel.fromDateOfBirth})
            and (coalesce(:#{#searchModel.toDateOfBirth}, null) is null or p.date_of_birth <= :#{#searchModel.toDateOfBirth})
            and (coalesce(:#{#searchModel.gender}, null) is null or p.gender = :#{#searchModel.gender})
            and (coalesce(:#{#searchModel.phoneNumber}, null) is null or lower(p.phone_number) like concat('%', lower(:#{#searchModel.phoneNumber}), '%'))
            and (coalesce(:#{#searchModel.createdBy}, null) is null or r.created_by = :#{#searchModel.createdBy})
            and (coalesce(:#{#searchModel.requestType}, null) is null or r.request_type = :#{#searchModel.requestType})
            and (coalesce(:#{#searchModel.registerDateFromDate}, null) is null or date(r.register_date) >= :#{#searchModel.registerDateFromDate})
            and (coalesce(:#{#searchModel.registerDateToDate}, null) is null or date(r.register_date) <= :#{#searchModel.registerDateToDate})
            and (coalesce(:#{#searchModel.registerEmpId}, null) is null or r.register_emp_id = :#{#searchModel.registerEmpId})
            and (:#{#searchModel.visitTypeNull} = true or r.visit_type in (:#{#searchModel.visitType}))
            and (coalesce(:siteId, null) is null or r.site_id = :siteId)
    """, nativeQuery = true
    )
    fun search(
        searchModel: RegisterSearchModel,
        pageable: Pageable,
        examDocType: ExaminationDocType = ExaminationDocType.PRIMARY,
        feeStatus: FeeStatus = FeeStatus.PAID,
        siteId: UUID? = null,
    ): Page<RegisterProjection>

    fun findByCodeLikeIgnoreCaseAndIsDeletedFalseAndIsActiveTrue(code: String): List<RegisterCategoryResponse>
    fun findByCodeAndIsDeletedFalseAndIsActiveTrue(code: String): RegisterCategoryResponse
    fun findByPatientIdAndIsDeletedFalseAndIsActiveTrue(patientId: UUID): List<RegisterCategoryResponse>

    @Query(
        """
            SELECT DISTINCT r.id                    AS registerId,
                   r.code                  AS registerCode,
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
                   r.created_at            AS createdAt,
                   r.register_type         AS registerType,
                   registerType.name       AS registerTypeName,
                   rs.type_price_id        AS priceType,
                   r.status                AS registerStatus
            FROM hms.register r
                     LEFT JOIN hms.exam e ON r.id = e.register_id AND e.exam_doc_type = CAST(:#{#examDocType?.name} AS hms.examination_doc_type) 
                        AND e.is_active = true AND e.is_deleted = false
                     LEFT JOIN hms.patient p ON r.patient_id = p.id
                     LEFT JOIN system.sys_category gender ON p.gender = gender.id AND p.is_deleted = false AND p.is_active = true
                     LEFT JOIN system.sys_category priority ON r.priority_type = priority.id AND p.is_deleted = false AND p.is_active = true
                     LEFT JOIN hms.exam_conclusion ec ON e.id = ec.exam_id
                     LEFT JOIN system.sys_service s ON e.service_id = s.id AND s.is_deleted = false AND s.is_active = true
                     LEFT JOIN system.sys_employee emp ON e.doctor_id = emp.id AND emp.is_deleted = false AND emp.is_active = true
                     LEFT JOIN system.sys_category registerType
                               ON r.register_type = registerType.id AND registerType.is_deleted = false AND registerType.is_active = true
                     LEFT JOIN hms.register_service rs ON e.service_id = rs.service_id AND rs.register_id = r.id AND e.id = rs.exam_id
            WHERE r.code = :registerCode AND r.is_deleted = FALSE AND r.is_active = TRUE
    """, nativeQuery = true
    )
    fun findOutpatientVisitByCode(
        registerCode: String,
        examDocType: ExaminationDocType = ExaminationDocType.PRIMARY
    ): IOutpatientVisit?

    @Query(
        """
            SELECT f.fee_type          AS feeType,
                   CASE
                       WHEN fd.register_order_number IS NOT NULL AND fd.register_order_number <> '' THEN
                               (SELECT s.name FROM system.sys_service s
                                    JOIN hms.register_service rs ON s.id = rs.service_id AND s.is_deleted = false AND s.is_active = true
                                WHERE rs.id = fd.fee_item_id)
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
                   fd.fee_price_base   AS price,
                   fd.fee_total_revenue AS totalAmount,
                   fd.fee_discount     AS discountAmount,
                   fd.fee_total_amount         AS paymentAmount,
                   CASE
                       WHEN fd.register_order_number IS NOT NULL AND fd.register_order_number <> '' THEN
                           CAST((SELECT rs.fee_status
                            FROM hms.register_service rs
                            WHERE rs.register_id = r.id
                            limit 1) AS text)
                       WHEN fd.is_combo = TRUE THEN CAST((SELECT scc.payment_status
                                                     FROM hms.service_combo_customer scc
                                                     WHERE scc.id = fd.fee_item_id) AS text)
                       END             AS paymentStatus,
                   f.fee_number        AS feeNumber,
                   fd.created_at       AS paymentTime,
                   '' AS status
            FROM hms.fee_detail fd
                     LEFT JOIN hms.fee f ON f.id = fd.fee_id
                     LEFT JOIN hms.register r ON r.id = f.register_id AND r.is_deleted = false AND r.is_active = true
            WHERE r.id = :registerId
            ORDER BY f.fee_time DESC 
    """, nativeQuery = true
    )
    fun getFeeHistories(registerId: UUID): List<FeeHistoryProjection>

    @Query(
        """
        SELECT new vn.vietlife.outpatientservice.business.register.dto.response.RegisterVitalSignResponse(r, p)
        FROM RegisterEntity r
            LEFT JOIN PatientEntity p ON p.id = r.patientId AND p.isDeleted = false AND p.isActive = true
        WHERE p.fullName ILIKE :#{#searchParam.patientName}  
            AND r.code ILIKE :#{#searchParam.registerNumber}  
            AND p.code ILIKE :#{#searchParam.pid}  
            AND (COALESCE(:#{#searchParam.birthDate}, NULL) IS NULL OR p.dateOfBirth = :#{#searchParam.birthDate})
            AND (:#{#searchParam.gender} IS NULL OR p.gender = :#{#searchParam.gender})
            AND COALESCE(p.phoneNumber, '') ILIKE :#{#searchParam.phoneNumber}
            AND (:#{#searchParam.receptionist} IS NULL OR r.registerEmpId = :#{#searchParam.receptionist})
            AND (:#{#searchParam.requestType} IS NULL OR r.requestType = :#{#searchParam.requestType})
            AND r.isDeleted = false AND r.isActive = true
            AND (r.registerDate >= :fromDate AND r.registerDate < :toDate)
            AND r.siteId = :siteId
        ORDER BY r.code DESC 
    """,
        countQuery = """
            SELECT COUNT(1)
        FROM RegisterEntity r
            LEFT JOIN PatientEntity p ON p.id = r.patientId AND p.isDeleted = false AND p.isActive = true
        WHERE p.fullName ILIKE :#{#searchParam.patientName}  
            AND r.code ILIKE :#{#searchParam.registerNumber}  
            AND p.code ILIKE :#{#searchParam.pid}  
            AND (COALESCE(:#{#searchParam.birthDate}, NULL) IS NULL OR p.dateOfBirth = :#{#searchParam.birthDate})
            AND (:#{#searchParam.gender} IS NULL OR p.gender = :#{#searchParam.gender})
            AND COALESCE(p.phoneNumber, '') ILIKE :#{#searchParam.phoneNumber}
            AND (:#{#searchParam.receptionist} IS NULL OR r.registerEmpId = :#{#searchParam.receptionist})
            AND (:#{#searchParam.requestType} IS NULL OR r.requestType = :#{#searchParam.requestType})
            AND r.isDeleted = false AND r.isActive = true
            AND (r.registerDate >= :fromDate AND r.registerDate < :toDate)
            AND r.siteId = :siteId
        """
    )
    fun searchRegisterVitalSign(
        searchParam: RegisterVitalSignSearch,
        fromDate: LocalDateTime,
        toDate: LocalDateTime,
        siteId: UUID,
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
            select f.register_id as registerId, sum(coalesce(f.fee_payment,0)) as totalPay
            from hms.fee f 
            where f.is_deleted = false and f.is_active = true
            and f.is_cancel = false and f.is_refund = false
            group by f.register_id
        )    
            
        select re.*,
            dept.name as deptName,
            doctor.full_name as doctorName,
            ec.treatment_conclusion as treatmentConclusion,
            ec.appointment_date as appointmentDate,
            tp.totalPay as totalPay
        from hms.register re
            left join hms.exam ex on re.id = ex.register_id and ex.is_deleted = false and ex.is_active = true and ex.exam_doc_type = cast(:#{#examDocType?.name} as hms.examination_doc_type)
            left join hms.exam_conclusion ec on ec.exam_id = ex.id
            left join system.sys_employee doctor on ex.doctor_id = doctor.id and doctor.is_deleted = false and doctor.is_active = true 
            left join system.sys_department dept on ex.dept_id = dept.id and dept.is_deleted = false and dept.is_active = true
            left join totalPayment tp on tp.registerId = re.id 
        where re.patient_id = :patientId
        and re.is_deleted = false and re.is_active = true
    """, countQuery = """
        select count(1)
        from hms.register re
        where re.patient_id = :patientId
        and re.is_deleted = false and re.is_active = true
    """, nativeQuery = true
    )
    fun getAllRegisterByPatientId(
        patientId: UUID, pageable: Pageable,
        examDocType: ExaminationDocType = ExaminationDocType.PRIMARY,
        feeStatus: FeeStatus = FeeStatus.UNPAID,
    ): Page<RegisterHistoryProjection>

    @Query(
        """
        with payment as(
            select sum(f.fee_payment_total) filter ( 
                        where f.service_combo_customer_id is not null
                        ) as outServiceCombo,
                    sum(f.fee_payment_total) filter ( 
                        where f.service_combo_customer_id is null
                         )as serviceCombo,
                    f.pid as patientId
            from hms.fee f 
            where f.is_deleted = false and f.is_active = true
            and f.is_cancel = false
            and f.pid = :patientId
            group by f.pid
        ),
        pres as (
            select sum(fp.fee_payment_total) filter ( 
                        where  pdp.prescription_id is null
                        ) as retail,
            sum(fp.fee_payment_total) filter (
                where pdp.prescription_id is not null
                 ) as pres,
            count(1) filter ( 
                    where pdp.prescription_id is null
                     ) as retailCount,
            count(1) filter (
                where pdp.prescription_id is not null
                ) as presCount,            
            psd.patient_id as patientId
            from hms.pharma_stock_document psd
            left join hms.pharma_document_pres pdp on psd.id = pdp.psd_id
            join hms.fee_pharma_stock_doc fpsd on psd.id = fpsd.stock_doc_id
            join hms.fee_pharma fp on fpsd.fee_id = fp.id and fp.is_deleted = false and fp.is_active = true
            where psd.patient_id = :patientId 
            and psd.is_active = true and psd.is_deleted = false
            group by psd.patient_id 
        ),
        registerCount as (
            select count(1) as outPatient,r.patient_id as patientId
            from hms.register r
            where r.is_active = true and r.is_deleted = false
            and r.patient_id = :patientId
            group by r.patient_id
        )
            
        select 
         coalesce(payment.serviceCombo,0)  as totalPaymentOfServiceCombo,
         coalesce(payment.outServiceCombo,0)  as totalPaymentOfOutServiceCombo,
         
         coalesce(pres.pres,0)  as totalPaymentOfPrescription,
         coalesce(pres.retail,0)  as totalPaymentOfRetailPres,
         
         coalesce(registerCount.outPatient,0) as numberOfOutPatient,
         0  as numberOfInPatient,
         coalesce(pres.presCount,0)  as totalPrescription,
         coalesce(pres.retailCount,0)  as totalRetailPres,
         register.register_date as lastVisitDate,
         CASE
          WHEN register.register_date IS NULL THEN NULL
          ELSE current_date - register.register_date::date
         END AS daysSinceLastVisit
         from hms.patient patient
         left join payment on patient.id = payment.patientId
         left join pres on patient.id = pres.patientId
         left join registerCount on patient.id = registerCount.patientId
            
         LEFT JOIN LATERAL (
                select register.register_date
                from hms.register register
                where register.patient_id = patient.id
                  and register.is_deleted = false
                  and register.is_active = true
                order by register.register_date desc
                limit 1
             ) register on true
         where patient.id = :patientId
    """, nativeQuery = true
    )
    fun getSummaryByPatientId(patientId: UUID): SummaryPatientProjection


    @Query(
        """
        select r.*,docType.code as docTypeCode,reason.name as reasonName
        from hms.register r
            left join system.sys_category docType on r.personal_doc_type = docType.id and docType.is_deleted = false and docType.is_active = true
            left join system.sys_category reason on r.reason = reason.id and reason.is_deleted = false and reason.is_active = true
      where r.id = :id
    """, nativeQuery = true
    )
    fun findByIdWithDocTypeCode(id: UUID): RegisterEntityProjection

    @Query(
        """
        SELECT cps.price_type
        FROM system.sys_customer_price_service cps
                 JOIN hms.register r ON cps.customer_type = r.register_type
        WHERE cps.is_default = TRUE
          AND r.id = :registerId
    """, nativeQuery = true
    )
    fun findDefaultPriceTyppe(registerId: UUID): UUID?

    @Query(
        """
        select 
            r.id as id,
            site.name siteName,
            r.code as registerCode,
            '' as examCode,
            p.full_name as customerName,
            p.date_of_birth as customerDateOfBirth,
            r.full_address as registerAddress,
            r.register_date as registerDate,
            requestTypeCategory.name as requestTypeName,
            resourceUser.full_name as doctorName

        from hms.register r
            join hms.patient p on r.patient_id = p.id
            left join system.sys_site site on site.id = r.site_id and site.is_deleted = false and site.is_active = true
            left join system.sys_category requestTypeCategory on r.request_type = requestTypeCategory.id
                 and requestTypeCategory.is_deleted = false and requestTypeCategory.is_active = true
            left join system.sys_category visitType on r.visit_type = visitType.id and visitType.is_deleted = false and visitType.is_active = true
            JOIN system.sys_category resourceVisit
              ON resourceVisit.id = r.resource_visit AND resourceVisit.is_deleted = false AND
              resourceVisit.is_active = true and resourceVisit.code = 'CR03'
            LEFT JOIN system.sys_employee resourceUser
              ON resourceUser.id = r.resource_user AND resourceUser.is_deleted = false AND
              resourceUser.is_active = true
            LEFT JOIN hms.register_service
                ON register_service.register_id = r.id
                AND register_service.is_deleted = false
                AND register_service.is_active = true

            LEFT JOIN system.sys_service s
                ON s.id = register_service.service_id
                AND s.is_deleted = false
                AND s.is_active = true
    
            LEFT JOIN system.sys_service_group sg
                ON sg.id = s.service_group_id
                AND sg.is_deleted = false
                AND sg.is_active = true

        where r.is_deleted = false
            and r.is_active = true
            and p.is_deleted = false
            and p.is_active = true
            and r.resource_user in (:#{#searchModel.listDoctorId})
            and (coalesce(:#{#searchModel.siteId}, null) is null or site.id = :#{#searchModel.siteId})
            and (coalesce(:fromDate, null) is null or date(r.register_date) >= :fromDate)
            and (coalesce(:toDate, null) is null or date(r.register_date) <= :toDate)
            and (coalesce(:#{#searchModel.keyword}, null) is null 
                or unaccent(r.code) ilike concat('%',unaccent(:#{#searchModel.keyword}),'%')
                or unaccent(p.full_name) ilike concat('%',unaccent(:#{#searchModel.keyword}),'%'))
            
        GROUP BY
            r.id,
            site.name,
            r.code,
            p.full_name,
            p.date_of_birth,
            r.full_address,
            r.register_date,
            requestTypeCategory.name,
            resourceUser.full_name
        HAVING (
            coalesce(:#{#searchModel.serviceGroupId}, null) is null
            OR BOOL_OR(sg.id = :#{#searchModel.serviceGroupId})
        )
        
        union all

        SELECT
            r.id AS id,
            site.name AS siteName,
            r.code AS registerCode,
            exam.exam_number as examCode,
            p.full_name AS customerName,
            p.date_of_birth AS customerDateOfBirth,
            r.full_address AS registerAddress,
            r.register_date AS registerDate,
            requestTypeCategory.name AS requestTypeName,
            doctor.full_name AS doctorName

        FROM hms.register r
        
        JOIN hms.patient p
            ON r.patient_id = p.id
        
        LEFT JOIN system.sys_site site
            ON site.id = r.site_id
            AND site.is_deleted = false
            AND site.is_active = true
        
        LEFT JOIN system.sys_category requestTypeCategory
            ON r.request_type = requestTypeCategory.id
            AND requestTypeCategory.is_deleted = false
            AND requestTypeCategory.is_active = true
        
        JOIN hms.exam exam
            ON exam.register_id = r.id
            AND exam.is_deleted = false
            AND exam.is_active = true
        
        LEFT JOIN system.sys_employee doctor
            ON exam.doctor_id = doctor.id
            AND doctor.is_deleted = false
            AND doctor.is_active = true
        
        LEFT JOIN hms.register_service
            ON register_service.register_id = r.id
            AND register_service.is_deleted = false
            AND register_service.is_active = true
        
        LEFT JOIN system.sys_service s
            ON s.id = register_service.service_id
            AND s.is_deleted = false
            AND s.is_active = true

        LEFT JOIN system.sys_service_group sg
            ON sg.id = s.service_group_id
            AND sg.is_deleted = false
            AND sg.is_active = true

        where r.is_deleted = false
            and r.is_active = true
            and p.is_deleted = false
            and p.is_active = true
            and exam.doctor_id in (:#{#searchModel.listDoctorId})
            and (coalesce(:#{#searchModel.siteId}, null) is null or site.id = :#{#searchModel.siteId})
            and (coalesce(:fromDate, null) is null or date(r.register_date) >= :fromDate)
            and (coalesce(:toDate, null) is null or date(r.register_date) <= :toDate)
            and (coalesce(:#{#searchModel.keyword}, null) is null 
                or unaccent(r.code) ilike concat('%',unaccent(:#{#searchModel.keyword}),'%')
                or unaccent(p.full_name) ilike concat('%',unaccent(:#{#searchModel.keyword}),'%'))
            AND EXISTS (
                SELECT 1
                FROM hms.fee_detail fd
                WHERE fd.fee_item_id = register_service.id
                    AND fd.is_deleted = false
                    AND fd.is_active = true
            )
        GROUP BY
            r.id,
            site.name,
            r.code,
            exam.exam_number,
            p.full_name,
            p.date_of_birth,
            r.full_address,
            r.register_date,
            requestTypeCategory.name,
            doctor.full_name
        HAVING (
            coalesce(:#{#searchModel.serviceGroupId}, null) is null
            OR BOOL_OR(sg.id = :#{#searchModel.serviceGroupId})
        )
    """,
        countQuery = """
         SELECT COUNT(*)
            FROM (
            
                select
                    r.id
            
                from hms.register r
                    join hms.patient p
                        on r.patient_id = p.id
            
                    left join system.sys_site site
                        on site.id = r.site_id
                        and site.is_deleted = false
                        and site.is_active = true
            
                    left join system.sys_category requestTypeCategory
                        on r.request_type = requestTypeCategory.id
                        and requestTypeCategory.is_deleted = false
                        and requestTypeCategory.is_active = true
            
                    left join system.sys_category visitType
                        on r.visit_type = visitType.id
                        and visitType.is_deleted = false
                        and visitType.is_active = true
            
                    join system.sys_category resourceVisit
                        on resourceVisit.id = r.resource_visit
                        and resourceVisit.is_deleted = false
                        and resourceVisit.is_active = true
                        and resourceVisit.code = 'CR03'
            
                    left join system.sys_employee resourceUser
                        on resourceUser.id = r.resource_user
                        and resourceUser.is_deleted = false
                        and resourceUser.is_active = true
            
                    left join hms.register_service
                        on register_service.register_id = r.id
                        and register_service.is_deleted = false
                        and register_service.is_active = true
            
                    LEFT JOIN system.sys_service s
                        ON s.id = register_service.service_id
                        AND s.is_deleted = false
                        AND s.is_active = true
            
                    LEFT JOIN system.sys_service_group sg
                        ON sg.id = s.service_group_id
                        AND sg.is_deleted = false
                        AND sg.is_active = true
            
                where r.is_deleted = false
                    and r.is_active = true
                    and p.is_deleted = false
                    and p.is_active = true
            
                    and r.resource_user in (:#{#searchModel.listDoctorId})
            
                    and (
                        coalesce(:#{#searchModel.siteId}, null) is null
                        or site.id = :#{#searchModel.siteId}
                    )
            
                    and (
                        coalesce(:fromDate, null) is null
                        or date(r.register_date) >= :fromDate
                    )
            
                    and (
                        coalesce(:toDate, null) is null
                        or date(r.register_date) <= :toDate
                    )
                    and (coalesce(:#{#searchModel.keyword}, null) is null 
                        or unaccent(r.code) ilike concat('%',unaccent(:#{#searchModel.keyword}),'%')
                        or unaccent(p.full_name) ilike concat('%',unaccent(:#{#searchModel.keyword}),'%'))
            
                GROUP BY
                    r.id
            
                HAVING (
                    coalesce(:#{#searchModel.serviceGroupId}, null) is null
                    OR BOOL_OR(
                        sg.id = CAST(:#{#searchModel.serviceGroupId} AS uuid)
                    )
                )
            
                UNION ALL
            
                select
                    exam.id
            
                FROM hms.register r
            
                    JOIN hms.patient p
                        ON r.patient_id = p.id
            
                    LEFT JOIN system.sys_site site
                        ON site.id = r.site_id
                        AND site.is_deleted = false
                        AND site.is_active = true
            
                    LEFT JOIN system.sys_category requestTypeCategory
                        ON r.request_type = requestTypeCategory.id
                        AND requestTypeCategory.is_deleted = false
                        AND requestTypeCategory.is_active = true
            
                    JOIN hms.exam exam
                        ON exam.register_id = r.id
                        AND exam.is_deleted = false
                        AND exam.is_active = true
            
                    LEFT JOIN system.sys_employee doctor
                        ON exam.doctor_id = doctor.id
                        AND doctor.is_deleted = false
                        AND doctor.is_active = true
            
                    LEFT JOIN hms.register_service
                        ON register_service.register_id = r.id
                        AND register_service.is_deleted = false
                        AND register_service.is_active = true
            
                    LEFT JOIN system.sys_service s
                        ON s.id = register_service.service_id
                        AND s.is_deleted = false
                        AND s.is_active = true
            
                    LEFT JOIN system.sys_service_group sg
                        ON sg.id = s.service_group_id
                        AND sg.is_deleted = false
                        AND sg.is_active = true
            
                where r.is_deleted = false
                    and r.is_active = true
                    and p.is_deleted = false
                    and p.is_active = true
            
                    and exam.doctor_id in (:#{#searchModel.listDoctorId})
            
                    and (
                        coalesce(:#{#searchModel.siteId}, null) is null
                        or site.id = :#{#searchModel.siteId}
                    )
            
                    and (
                        coalesce(:fromDate, null) is null
                        or date(r.register_date) >= :fromDate
                    )
            
                    and (
                        coalesce(:toDate, null) is null
                        or date(r.register_date) <= :toDate
                    )

                    and (coalesce(:#{#searchModel.keyword}, null) is null 
                        or unaccent(r.code) ilike concat('%',unaccent(:#{#searchModel.keyword}),'%')
                        or unaccent(p.full_name) ilike concat('%',unaccent(:#{#searchModel.keyword}),'%'))
            
                    AND EXISTS (
                        SELECT 1
                        FROM hms.fee_detail fd
                        WHERE fd.fee_item_id = register_service.id
                            AND fd.is_deleted = false
                            AND fd.is_active = true
                    )
            
                GROUP BY
                    exam.id
            
                HAVING (
                    coalesce(:#{#searchModel.serviceGroupId}, null) is null
                    OR BOOL_OR(
                        sg.id = CAST(:#{#searchModel.serviceGroupId} AS uuid)
                    )
                )
            
            ) t   
            
    """,
        nativeQuery = true
    )
    fun searchForSaleLine(
        fromDate: LocalDateTime?,
        toDate: LocalDateTime?,
        searchModel: RegisterSaleLineSearch,
        pageable: Pageable,
    ): Page<RegisterSaleLineProjection>


    @Query(
        """
         select
            sg.id                                       AS serviceGroupId,
            sg.name                                     AS serviceGroupName,
            s.id                                        AS serviceId,
            s.name                                      AS serviceName,
            r.id as  registerId,
            r.register_date as registerDate,
            COUNT(register_service.service_id)                AS quantity,
            COALESCE(SUM(fee_detail.fee_total_revenue), 0)    AS revenue,


                SUM(COUNT(DISTINCT register_service.service_id)) OVER (PARTITION BY DATE(r.register_date))
        AS totalQuantity,


    SUM(COALESCE(SUM(fee_detail.fee_total_revenue), 0)) OVER (PARTITION BY DATE(r.register_date))
        AS totalRevenue

        from hms.register r
            join hms.patient p on r.patient_id = p.id
            left join system.sys_site site on site.id = r.site_id and site.is_deleted = false and site.is_active = true
            JOIN system.sys_category resourceVisit
              ON resourceVisit.id = r.resource_visit AND resourceVisit.is_deleted = false AND
              resourceVisit.is_active = true and resourceVisit.code = 'CR03'

            JOIN hms.fee
                ON fee.register_id = r.id
                AND fee.is_deleted = false
                AND fee.is_active = true

            JOIN hms.fee_detail
                ON fee_detail.fee_id = fee.id
                AND fee_detail.is_deleted = false
                AND fee_detail.is_active = true

            JOIN hms.register_order
                ON register_order.register_order_number = fee_detail.register_order_number
                AND register_order.register_id = r.id
                AND register_order.is_deleted = false
                AND register_order.is_active = true

            JOIN hms.register_service
                ON register_service.id = fee_detail.fee_item_id

            LEFT JOIN system.sys_service s
                ON s.id = register_service.service_id
                AND s.is_deleted = false
                AND s.is_active = true
                
            LEFT JOIN system.sys_service_group sg
                ON sg.id = s.service_group_id
                AND sg.is_deleted = false
                AND sg.is_active = true

            where r.is_deleted = false
                and r.is_active = true
                and p.is_deleted = false
                and p.is_active = true
                AND :#{#searchModel.checkRunQueryNoExam} = true
                and r.resource_user in (:#{#searchModel.listDoctorId})
            
                    and (
                        coalesce(:#{#searchModel.siteId}, null) is null
                        or site.id = :#{#searchModel.siteId}
                    )
            
                    and (
                        coalesce(:fromDate, null) is null
                        or date(r.register_date) >= :fromDate
                    )
            
                    and (
                        coalesce(:toDate, null) is null
                        or date(r.register_date) <= :toDate
                    )
                    and (coalesce(:#{#searchModel.keyword}, null) is null 
                        or unaccent(s.name) ilike concat('%',unaccent(:#{#searchModel.keyword}),'%'))

        GROUP BY
                sg.id,
                sg.name,
                s.id,
                s.name,
                r.register_date,
                r.id
                
                HAVING (
                    coalesce(:#{#searchModel.serviceGroupId}, null) is null
                    OR BOOL_OR(
                        sg.id = CAST(:#{#searchModel.serviceGroupId} AS uuid)
                    )
                )
                
        union all

        SELECT
            sg.id                                       AS serviceGroupId,
            sg.name                                     AS serviceGroupName,
            s.id                                        AS serviceId,
            s.name                                      AS serviceName,
            r.id as  registerId,
            r.register_date as registerDate,
            COUNT(register_service.service_id)                AS quantity,
            COALESCE(SUM(fee_detail.fee_total_revenue), 0)    AS revenue,

                            SUM(COUNT(register_service.service_id)) OVER (PARTITION BY DATE(r.register_date))
        AS totalQuantity,


    SUM(COALESCE(SUM(fee_detail.fee_total_revenue), 0)) OVER (PARTITION BY DATE(r.register_date))
        AS totalRevenue

        FROM hms.register r

        JOIN hms.patient p
            ON r.patient_id = p.id

        LEFT JOIN system.sys_site site
            ON site.id = r.site_id
            AND site.is_deleted = false
            AND site.is_active = true

         JOIN hms.fee
            ON fee.register_id = r.id
            AND fee.is_deleted = false
            AND fee.is_active = true

        JOIN hms.fee_detail
            ON fee_detail.fee_id = fee.id
            AND fee_detail.is_deleted = false
            AND fee_detail.is_active = true

        JOIN hms.register_order
            ON register_order.register_order_number = fee_detail.register_order_number
            AND register_order.register_id = r.id
            AND register_order.is_deleted = false
            AND register_order.is_active = true

        JOIN hms.exam exam
            ON exam.id = register_order.exam_id
            AND exam.is_deleted = false
            AND exam.is_active = true

        LEFT JOIN system.sys_employee doctor
            ON exam.doctor_id = doctor.id
            AND doctor.is_deleted = false
            AND doctor.is_active = true

        JOIN hms.register_service
            ON register_service.id = fee_detail.fee_item_id

        LEFT JOIN system.sys_service s
            ON s.id = register_service.service_id
            AND s.is_deleted = false
            AND s.is_active = true
            
        LEFT JOIN system.sys_service_group sg
            ON sg.id = s.service_group_id
            AND sg.is_deleted = false
            AND sg.is_active = true

        where r.is_deleted = false
            and r.is_active = true
            and p.is_deleted = false
            and p.is_active = true
            AND :#{#searchModel.checkRunQueryHasExam} = true
            and exam.doctor_id in (:#{#searchModel.listDoctorId})
            
                    and (
                        coalesce(:#{#searchModel.siteId}, null) is null
                        or site.id = :#{#searchModel.siteId}
                    )
            
                    and (
                        coalesce(:fromDate, null) is null
                        or date(r.register_date) >= :fromDate
                    )
            
                    and (
                        coalesce(:toDate, null) is null
                        or date(r.register_date) <= :toDate
                    )
                    and (coalesce(:#{#searchModel.keyword}, null) is null 
                        or unaccent(s.name) ilike concat('%',unaccent(:#{#searchModel.keyword}),'%'))

        GROUP BY
                sg.id,
                sg.name,
                s.id,
                s.name,
                r.register_date,
                r.id
                
                HAVING (
                    coalesce(:#{#searchModel.serviceGroupId}, null) is null
                    OR BOOL_OR(
                        sg.id = CAST(:#{#searchModel.serviceGroupId} AS uuid)
                    )
                )
                
        ORDER BY serviceGroupName asc

    """,
        countQuery = """
         SELECT COUNT(*)
            FROM (
            
                select
            sg.id                                       AS serviceGroupId,
            sg.name                                     AS serviceGroupName,
            s.id                                        AS serviceId,
            s.name                                      AS serviceName,
            r.id as  registerId,
            r.register_date as registerDate,
            COUNT(register_service.service_id)                AS quantity,
            COALESCE(SUM(fee_detail.fee_total_revenue), 0)    AS revenue,


                SUM(COUNT(DISTINCT register_service.service_id)) OVER (PARTITION BY DATE(r.register_date))
        AS totalQuantity,


    SUM(COALESCE(SUM(fee_detail.fee_total_revenue), 0)) OVER (PARTITION BY DATE(r.register_date))
        AS totalRevenue

        from hms.register r
            join hms.patient p on r.patient_id = p.id
            left join system.sys_site site on site.id = r.site_id and site.is_deleted = false and site.is_active = true
            JOIN system.sys_category resourceVisit
              ON resourceVisit.id = r.resource_visit AND resourceVisit.is_deleted = false AND
              resourceVisit.is_active = true and resourceVisit.code = 'CR03'

            JOIN hms.fee
                ON fee.register_id = r.id
                AND fee.is_deleted = false
                AND fee.is_active = true

            JOIN hms.fee_detail
                ON fee_detail.fee_id = fee.id
                AND fee_detail.is_deleted = false
                AND fee_detail.is_active = true

            JOIN hms.register_order
                ON register_order.register_order_number = fee_detail.register_order_number
                AND register_order.register_id = r.id
                AND register_order.is_deleted = false
                AND register_order.is_active = true

            JOIN hms.register_service
                ON register_service.id = fee_detail.fee_item_id

            LEFT JOIN system.sys_service s
                ON s.id = register_service.service_id
                AND s.is_deleted = false
                AND s.is_active = true
                
            LEFT JOIN system.sys_service_group sg
                ON sg.id = s.service_group_id
                AND sg.is_deleted = false
                AND sg.is_active = true

            where r.is_deleted = false
                and r.is_active = true
                and p.is_deleted = false
                and p.is_active = true
                AND :#{#searchModel.checkRunQueryNoExam} = true
                and r.resource_user in (:#{#searchModel.listDoctorId})
            
                    and (
                        coalesce(:#{#searchModel.siteId}, null) is null
                        or site.id = :#{#searchModel.siteId}
                    )
            
                    and (
                        coalesce(:fromDate, null) is null
                        or date(r.register_date) >= :fromDate
                    )
            
                    and (
                        coalesce(:toDate, null) is null
                        or date(r.register_date) <= :toDate
                    )
                    and (coalesce(:#{#searchModel.keyword}, null) is null 
                        or unaccent(s.name) ilike concat('%',unaccent(:#{#searchModel.keyword}),'%'))

        GROUP BY
                sg.id,
                sg.name,
                s.id,
                s.name,
                r.register_date,
                r.id
                
                HAVING (
                    coalesce(:#{#searchModel.serviceGroupId}, null) is null
                    OR BOOL_OR(
                        sg.id = CAST(:#{#searchModel.serviceGroupId} AS uuid)
                    )
                )

        union all

        SELECT
            sg.id                                       AS serviceGroupId,
            sg.name                                     AS serviceGroupName,
            s.id                                        AS serviceId,
            s.name                                      AS serviceName,
            r.id as  registerId,
            r.register_date as registerDate,
            COUNT(register_service.service_id)                AS quantity,
            COALESCE(SUM(fee_detail.fee_total_revenue), 0)    AS revenue,

                            SUM(COUNT(register_service.service_id)) OVER (PARTITION BY DATE(r.register_date))
        AS totalQuantity,


    SUM(COALESCE(SUM(fee_detail.fee_total_revenue), 0)) OVER (PARTITION BY DATE(r.register_date))
        AS totalRevenue

        FROM hms.register r

        JOIN hms.patient p
            ON r.patient_id = p.id

        LEFT JOIN system.sys_site site
            ON site.id = r.site_id
            AND site.is_deleted = false
            AND site.is_active = true

         JOIN hms.fee
            ON fee.register_id = r.id
            AND fee.is_deleted = false
            AND fee.is_active = true

        JOIN hms.fee_detail
            ON fee_detail.fee_id = fee.id
            AND fee_detail.is_deleted = false
            AND fee_detail.is_active = true

        JOIN hms.register_order
            ON register_order.register_order_number = fee_detail.register_order_number
            AND register_order.register_id = r.id
            AND register_order.is_deleted = false
            AND register_order.is_active = true

        JOIN hms.exam exam
            ON exam.id = register_order.exam_id
            AND exam.is_deleted = false
            AND exam.is_active = true

        LEFT JOIN system.sys_employee doctor
            ON exam.doctor_id = doctor.id
            AND doctor.is_deleted = false
            AND doctor.is_active = true

        JOIN hms.register_service
            ON register_service.id = fee_detail.fee_item_id

        LEFT JOIN system.sys_service s
            ON s.id = register_service.service_id
            AND s.is_deleted = false
            AND s.is_active = true
            
        LEFT JOIN system.sys_service_group sg
            ON sg.id = s.service_group_id
            AND sg.is_deleted = false
            AND sg.is_active = true

        where r.is_deleted = false
            and r.is_active = true
            and p.is_deleted = false
            and p.is_active = true
            AND :#{#searchModel.checkRunQueryHasExam} = true
            and exam.doctor_id in (:#{#searchModel.listDoctorId})
            
                    and (
                        coalesce(:#{#searchModel.siteId}, null) is null
                        or site.id = :#{#searchModel.siteId}
                    )
            
                    and (
                        coalesce(:fromDate, null) is null
                        or date(r.register_date) >= :fromDate
                    )
            
                    and (
                        coalesce(:toDate, null) is null
                        or date(r.register_date) <= :toDate
                    )
                    and (coalesce(:#{#searchModel.keyword}, null) is null 
                        or unaccent(s.name) ilike concat('%',unaccent(:#{#searchModel.keyword}),'%'))

        GROUP BY
                sg.id,
                sg.name,
                s.id,
                s.name,
                r.register_date,
                r.id
                
                HAVING (
                    coalesce(:#{#searchModel.serviceGroupId}, null) is null
                    OR BOOL_OR(
                        sg.id = CAST(:#{#searchModel.serviceGroupId} AS uuid)
                    )
                )
            
            ) t   
            
    """,
        nativeQuery = true
    )
    fun searchForSaleLineService(
        fromDate: LocalDateTime?,
        toDate: LocalDateTime?,
        searchModel: RegisterSaleLineSearch,
        pageable: Pageable,
    ): Page<RegisterSaleLineServiceProjection>
}