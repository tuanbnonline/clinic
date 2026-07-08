package vn.vietlife.outpatientservice.business.register.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import vn.vietlife.core.constant.ServiceType
import vn.vietlife.core.constant.outpatient.ExamIcdType
import vn.vietlife.core.constant.outpatient.ExaminationDocType
import vn.vietlife.core.constant.outpatient.RegisterServiceSource
import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import vn.vietlife.core.constant.paraclinical.ClsServiceResultHeaderStatus
import vn.vietlife.core.constant.payment.FeeStatus
import vn.vietlife.outpatientservice.business.examination.dto.response.projection.PrescribedServicesProjection
import vn.vietlife.outpatientservice.business.register.dto.PatientInfoToPacs
import vn.vietlife.outpatientservice.business.register.dto.request.registerservice.*
import vn.vietlife.outpatientservice.business.register.dto.response.PatientWaitingServiceProjection
import vn.vietlife.outpatientservice.business.register.dto.response.SysServiceProjection
import vn.vietlife.outpatientservice.business.register.dto.response.projection.PrescribedServiceProjection
import vn.vietlife.outpatientservice.business.register.dto.response.projection.UnregisteredConsumableRegisterServices
import vn.vietlife.outpatientservice.business.register.dto.response.registerservice.*
import vn.vietlife.outpatientservice.business.register.entity.RegisterServiceEntity
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

interface RegisterServiceRepository : JpaRepository<RegisterServiceEntity, UUID>, RegisterServiceRepositoryCustom {
    fun findByIdInAndIsDeletedFalseAndIsActiveTrue(ids: List<UUID>): List<RegisterServiceEntity>
    fun findByRegisterOrderIdInAndIsDeletedFalseAndIsActiveTrue(ids: List<UUID>): List<RegisterServiceEntity>

    @Query(
        """
            SELECT rs.id                                              AS registerServiceId,
                   rs.status                                          AS registerServiceStatus,
                   rs.register_order_id                               AS registerOrderId,
                   rs.register_order_number                           AS registerOrderNumber,
                   s.id                                               AS serviceId,
                   s.code                                             AS serviceCode,
                   s.name                                             AS serviceName,
                   s.service_group_id                                 AS serviceGroupId,
                   rs.type_price_id                                   AS priceTypeId,
                   rs.price                                           AS price,
                   rs.quantity                                        AS quantity,
                   rs.is_combo                                        AS isCombo,
                   rs.dept_service                                    AS departmentId,
                   d.name                                             AS departmentName,
                   rs.additional_fee                                 AS additionalFee,
                   array_remove(array_agg(DISTINCT sd.dept_id), NULL) AS departmentIds,
                   jsonb_agg(DISTINCT jsonb_build_object('priceTypeId', spd.type_price_id, 'price', spd.price, 'priceId', spd.csp_id)) 
                        FILTER (WHERE spd.type_price_id IS NOT NULL)  AS prices,
                   EXISTS (SELECT 1
                           FROM hms.register_service hrs
                           WHERE hrs.register_id = :registerId
                             AND hrs.exam_id = :examId
                             AND hrs.service_id = rs.service_id
                             AND (hrs.status = ANY(string_to_array(:executeStatuses, ',')::hms.register_service_status[]) 
                                OR (hrs.status = CAST(:servicePendingStatus AS hms.register_service_status) AND hrs.fee_status = CAST(:feeStatus AS hms.fee_status)))
                             AND hrs.is_deleted = false) OR rs.user_order <> :currentEmployeeId AS execute,
                    jsonb_agg(DISTINCT jsonb_build_object('step', saf.step, 'additionalFee', saf.additional_fee)) 
                        FILTER (WHERE saf.step IS NOT NULL AND saf.additional_fee IS NOT NULL)  AS additionalFees,
                    coalesce(s.max_quantity, 1)                                       AS maxQuantity,
                                       case 
                     when rs.status = CAST(:servicePendingStatus AS hms.register_service_status) then true else false
                    end AS allowCancel,
                    coalesce(rs.request_cancel, false)            AS requestCancel
            FROM hms.register_service rs
                     LEFT JOIN system.sys_service s ON rs.service_id = s.id AND s.is_active = true AND s.is_deleted = false
                     LEFT JOIN system.sys_department d ON d.id = rs.dept_service AND d.is_active = true AND d.is_deleted = false
                     LEFT JOIN system.sys_service_dept sd ON sd.service_id = s.id AND sd.is_active = true AND sd.is_deleted = false
                     LEFT JOIN system.sys_service_price_detail spd ON s.id = spd.service_id AND spd.site_id = :siteId
                     LEFT JOIN system.sys_service_additional_fee saf ON s.id = saf.service_id AND saf.is_deleted = false AND saf.is_active = true
            WHERE rs.register_id = :registerId
              AND rs.exam_id = :examId
              AND rs.is_deleted = false
            GROUP BY rs.id, rs.register_order_id, s.id, s.code, s.name, s.service_group_id,
                     rs.type_price_id, rs.price, rs.quantity, rs.dept_service, d.name, rs.additional_fee
    """, nativeQuery = true
    )
    fun findByRegisterIdAndExamId(
        siteId: UUID,
        registerId: UUID,
        examId: UUID,
        executeStatuses: String,
        servicePendingStatus: String,
        feeStatus: String,
        currentEmployeeId: UUID,
    ): List<PrescribedServicesProjection>

    @Query(
        """
            SELECT rs.id                                              AS registerServiceId,
                   rs.status                                          AS registerServiceStatus,
                   rs.register_order_id                               AS registerOrderId,
                   rs.register_order_number                           AS registerOrderNumber,
                   s.id                                               AS serviceId,
                   s.code                                             AS serviceCode,
                   s.name                                             AS serviceName,
                   s.service_group_id                                 AS serviceGroupId,
                   rs.type_price_id                                   AS priceTypeId,
                   rs.price                                           AS price,
                   rs.quantity                                        AS quantity,
                   rs.is_combo                                        AS isCombo,
                   rs.dept_service                                    AS departmentId,
                   d.name                                             AS departmentName,
                   rs.additional_fee                                 AS additionalFee,
                   array_remove(array_agg(DISTINCT sd.dept_id), NULL) AS departmentIds,
                   jsonb_agg(DISTINCT jsonb_build_object('priceTypeId', spd.type_price_id, 'price', spd.price, 'priceId', spd.csp_id)) 
                        FILTER (WHERE spd.type_price_id IS NOT NULL)  AS prices,
                   EXISTS (SELECT 1
                           FROM hms.register_service hrs
                           WHERE hrs.register_id = :registerId
                             AND hrs.service_id = rs.service_id
                             AND (hrs.status = ANY(string_to_array(:executeStatuses, ',')::hms.register_service_status[]) 
                                OR (hrs.status = CAST(:servicePendingStatus AS hms.register_service_status) AND hrs.fee_status = CAST(:feeStatus AS hms.fee_status)))
                             AND hrs.is_deleted = false) OR rs.user_order <> :currentEmployeeId AS execute,
                    jsonb_agg(DISTINCT jsonb_build_object('step', saf.step, 'additionalFee', saf.additional_fee)) 
                        FILTER (WHERE saf.step IS NOT NULL AND saf.additional_fee IS NOT NULL) AS additionalFees,
                   coalesce(s.max_quantity, 1)                                       AS maxQuantity,
                   case 
                     when rs.status = CAST(:servicePendingStatus AS hms.register_service_status) then true else false
                    end AS allowCancel,
                    coalesce(rs.request_cancel, false)            AS requestCancel
            FROM hms.register_service rs
                     LEFT JOIN system.sys_service s ON rs.service_id = s.id AND s.is_active = true AND s.is_deleted = false
                     LEFT JOIN system.sys_department d ON d.id = rs.dept_service AND d.is_active = true AND d.is_deleted = false
                     LEFT JOIN system.sys_service_dept sd ON sd.service_id = s.id AND sd.is_active = true AND sd.is_deleted = false
                     LEFT JOIN system.sys_service_price_detail spd ON s.id = spd.service_id AND spd.site_id = :siteId
                     LEFT JOIN system.sys_service_additional_fee saf ON s.id = saf.service_id AND saf.is_deleted = false AND saf.is_active = true
            WHERE rs.register_id = :registerId
              AND rs.is_deleted = false
            GROUP BY rs.id, rs.register_order_id, s.id, s.code, s.name, s.service_group_id,
                     rs.type_price_id, rs.price, rs.quantity, rs.dept_service, d.name, rs.additional_fee
    """, nativeQuery = true
    )
    fun findAllPrescribedServiceByRegisterId(
        siteId: UUID,
        registerId: UUID,
        executeStatuses: String,
        servicePendingStatus: String,
        feeStatus: String,
        currentEmployeeId: UUID,
    ): List<PrescribedServicesProjection>

    fun findAllByRegisterIdAndIsDeletedFalseAndIsActiveTrue(registerId: UUID): List<RegisterServiceEntity>

    fun findByRegisterIdAndExamIdAndIsDeletedFalseAndIsActiveTrue(
        registerId: UUID,
        examId: UUID?,
    ): List<RegisterServiceEntity>

    fun findFirstByRegisterIdOrderByCreatedAtDesc(registerId: UUID): RegisterServiceEntity?

    @Query(
        """
        select rs.*, priceType.name as priceTypeName,
            service.name as serviceName,
            dept.name as deptServiceName,
            serviceType.name as serviceTypeName,
            serviceType.code as serviceTypeCode,
            service.unit_name as unitName,
            serviceGroup.name as serviceGroupName,
            serviceGroup.code as serviceGroupCode,
            case when ex.exam_doc_type = cast(:#{#examDocTypePrimary?.name} as hms.examination_doc_type )
                    and serviceType.code = :#{#serviceTypeKb}
                then true else false 
            end as isPrimaryExamination,
            rs.user_service as userService,
            emp.full_name as userServiceName,
            rs.additional_fee as additionalFee,
            rs.is_film as isFilm,
            rs.dept_type as deptType,
            deptType.name as deptTypeName,
            ex.id as examId,
            rs.request_cancel as requestCancel,
            case when rs.status = CAST(:servicePendingStatus AS hms.register_service_status) then true else false end AS allowCancel
        from hms.register_service rs
        left join system.sys_category priceType on rs.type_price_id = priceType.id and priceType.is_deleted = false
        left join system.sys_category serviceType on serviceType.id = rs.service_type_id and serviceType.is_deleted = false
        left join system.sys_service_group serviceGroup on serviceGroup.id = rs.service_group_id and serviceGroup.is_deleted = false
        left join system.sys_service service on service.id = rs.service_id and service.is_deleted = false
        left join system.sys_department dept on rs.dept_service = dept.id and dept.is_deleted = false
        left join system.sys_employee emp on rs.user_service = emp.id and emp.is_deleted = false
        left join hms.register_order ro on rs.register_order_id = ro.id and ro.is_deleted = false 
        left join hms.exam ex on ex.id = ro.exam_id and ex.is_deleted = false
        left join system.sys_department deptType on deptType.id = rs.dept_type and deptType.is_deleted = false
        where rs.register_id = :registerId
        and rs.is_deleted = false
    """, nativeQuery = true
    )
    fun findByRegisterIdOrderByCreatedAtDesc(
        registerId: UUID,
        examDocTypePrimary: ExaminationDocType = ExaminationDocType.PRIMARY,
        registerServiceSource: RegisterServiceSource = RegisterServiceSource.REGISTER,
        servicePendingStatus: String = RegisterServiceStatus.PENDING_EXECUTION.name,
        serviceTypeKb: String = ServiceType.KB.name,
    ): List<RegisterServiceProjection>?

    @Query(
        """
        select ssd.service_id                                   AS serviceId,
                sd.name                                         as deptName,
               ssd.dept_id                                     as deptId,
               sum(case when hrs.status = cast(:#{#pendingExecutionStatus.name} as hms.register_service_status) 
                    and (date(hrs.created_at) = :localDateNow
                    and hrs.is_deleted = false and hrs.is_active = true
                    )
                    then 1 else 0 end
                    ) as waitingPatient,
               sum(case when (date(hrs.created_at) = :localDateNow
                            and hrs.is_deleted = false and hrs.is_active = true
                        )
                    then 1 else 0 end)        as totalPatient
        from system.sys_service_dept ssd
                 left join hms.register_service hrs
                      on hrs.service_id = ssd.service_id and hrs.dept_service = ssd.dept_id and ssd.is_active = true and ssd.is_deleted = false
                 left join system.sys_department sd on ssd.dept_id = sd.id and sd.is_active = true and sd.is_deleted = false
        where ssd.service_id IN (:serviceIds)
        and ssd.site_id = :siteId
        group by ssd.dept_id, sd.id, ssd.service_id
    """, nativeQuery = true
    )
    fun findAllWaitingPatientService(
        serviceIds: List<UUID>,
        deptType: UUID? = null,
        localDateNow: LocalDate = LocalDate.now(),
        pendingExecutionStatus: RegisterServiceStatus = RegisterServiceStatus.PENDING_EXECUTION,
        siteId: UUID? = null,
    ): List<PatientWaitingServiceProjection>

    @Query(
        """
        select count(rs) > 0
        from RegisterServiceEntity rs
        where rs.isActive = true and rs.isDeleted = false
        and rs.feeStatus = :#{#feeStatusPaid}
        and rs.registerId = :registerId
    """
    )
    fun isRegisterIdPaid(registerId: UUID, feeStatusPaid: FeeStatus = FeeStatus.PAID): Boolean

    @Query(
        """
        select count(rs) > 0
        from RegisterServiceEntity rs
        where rs.isActive = true and rs.isDeleted = false
        and rs.feeStatus = :#{#feeStatusPaid}
        and rs.registerId = :registerId
        AND rs.examId = :examId
    """
    )
    fun isExamPaid(registerId: UUID, examId: UUID, feeStatusPaid: FeeStatus = FeeStatus.PAID): Boolean

    @Query(
        """
       SELECT rs.id                    AS registerServiceId,
       r.code                   AS registerCode,
       ro.register_order_number AS registerOrderNumber,
       p.full_name              AS customerName,
       gender.name              AS gender,
       p.year_of_birth          AS yearOfBirth,
       s.name                   AS serviceName,
       r.register_date          AS registerDate,
       rs.dept_service          AS departmentId,
       r.prioritize             AS prioritize,
       case when r.no_fees = true then 
                EXTRACT(EPOCH FROM (current_timestamp - rs.created_at))
            else EXTRACT(EPOCH FROM (current_timestamp - f.created_at))
        end as waitingTime
FROM hms.register_service rs
         left join hms.fee f on rs.fee_id = f.id and f.is_deleted = false and f.is_active = true
         LEFT JOIN hms.register r ON r.id = rs.register_id
         LEFT JOIN hms.patient p ON rs.patient_id = p.id
         LEFT JOIN hms.register_order ro
                   ON rs.register_order_id = ro.id AND rs.register_id = ro.register_id AND p.id = ro.patient_id AND
                      ro.is_active = TRUE AND ro.is_deleted = FALSE
         LEFT JOIN system.sys_service s ON rs.service_id = s.id
         LEFT JOIN system.sys_category gender ON p.gender = gender.id AND gender.is_deleted = FALSE AND gender.is_active = TRUE
WHERE rs.is_active = TRUE
  AND rs.is_deleted = FALSE
  AND (coalesce(:#{#request.status}, null) IS NULL OR rs.status = cast(:#{#request.status.name} as hms.register_service_status))
  AND r.is_active = TRUE
  AND r.is_deleted = FALSE
  AND p.is_active = TRUE
  AND p.is_deleted = FALSE
  AND r.register_date::date = CURRENT_DATE
  AND (coalesce(:#{#request.siteId}, null) IS NULL OR rs.site_id = :#{#request.siteId})
  AND (coalesce(:#{#request.serviceGroupId}, null) IS NULL OR rs.service_group_id = :#{#request.serviceGroupId})
  AND (coalesce(:#{#request.areaId}, null) IS NULL OR rs.area_id = :#{#request.areaId})
  ORDER BY waitingTime desc
    """, nativeQuery = true
    )
    fun getLstRSCoordination(
        request: RegisterServiceCoordinationRequest,
        pageable: Pageable,
    ): List<RegisterServiceCoordination>

    @Query(
        """
        SELECT sd.name                               AS departmentName,
               sd.id                                 AS departmentId,
           COUNT(*) FILTER (WHERE rs.status = cast(:#{#status.name} as hms.register_service_status)) AS registerServiceWaiting,
           COUNT(*)                              AS totalRegisterService
        FROM hms.register_service rs
                 LEFT JOIN system.sys_department sd ON rs.dept_service = sd.id
                 LEFT JOIN hms.register r ON rs.register_id = r.id
        where rs.is_active = TRUE
          AND rs.is_deleted = FALSE
          AND r.register_date::date = CURRENT_DATE
          AND (coalesce(:#{#request.siteId}, null) IS NULL OR rs.site_id = :#{#request.siteId})
          AND (coalesce(:#{#request.serviceGroupId}, null) IS NULL OR rs.service_group_id = :#{#request.serviceGroupId})
          AND (coalesce(:#{#request.areaId}, null) IS NULL OR rs.area_id = :#{#request.areaId})
        GROUP BY departmentName, departmentId
    """, nativeQuery = true
    )
    fun statisticsRegisterService(
        request: RegisterServiceCoordinationRequest,
        pageable: Pageable,
        status: RegisterServiceStatus = RegisterServiceStatus.PENDING_EXECUTION,
    ): List<RegisterServiceStatistics>

    @Modifying
    @Query(
        """
        UPDATE RegisterServiceEntity SET isDeleted = TRUE
        WHERE registerId = :registerId AND examId = :examId
    """
    )
    fun softDeleteAllByRegisterIdAndExamId(registerId: UUID, examId: UUID)

    @Modifying
    @Query(
        """
        UPDATE RegisterServiceEntity SET isDeleted = TRUE
        WHERE registerId = :registerId
    """
    )
    fun softDeleteAllByRegisterId(registerId: UUID)

    fun findAllByRegisterOrderId(registerOrderId: UUID): List<RegisterServiceEntity>
    fun findAllByRegisterOrderIdAndIsDeletedFalseAndIsActiveTrue(registerOrderId: UUID): List<RegisterServiceEntity>

    @Query(
        value = """
        SELECT rs.* 
        FROM hms.register_service rs
        JOIN system.sys_category sc ON rs.service_type_id = sc.id
        WHERE rs.id IN (:ids)
          AND sc.code = 'KB'
    """,
        nativeQuery = true
    )
    fun findByIdsAndServiceTypeId(ids: List<UUID>): List<RegisterServiceEntity>
    fun findFirstByRegisterIdAndServiceId(registerId: UUID, serviceId: UUID): Optional<RegisterServiceEntity>
    fun findAllByExamIdAndIsDeletedFalseAndIsActiveTrue(examId: UUID): List<RegisterServiceEntity>

    @Modifying
    @Query(
        """
        UPDATE RegisterServiceEntity SET isDeleted = TRUE
        WHERE id = :id
    """
    )
    fun softDeleteAllById(id: UUID?)
    fun countAllByRegisterOrderId(registerOrderId: UUID): Long

    @Query(
        """
       SELECT rs.id                                 AS registerServiceId,
       rs.register_order_number              AS registerOrderNumber,
       r.code                                AS registerCode,
       r.emergency                           AS emergency,
       p.full_name                           AS patientName,
       gender.name                           AS gender,
       p.date_of_birth                       AS dateOfBirth,
       dept_order.name                       AS deptOrder,
       rs.created_at                         AS createdAt,
       g.name                                AS groupService,
       s.name                                AS serviceName,
       request_type.name                     AS requestType,
       dept_service.name                     AS deptService,
       COALESCE(resource_visit.name, 'Khác') AS resourceVisit,
       COALESCE(e.full_name, '')             AS resourceUser,
       rs.status                             AS status,
       rs.fee_status                         AS feeStatus,
       rs.is_film                            AS film,
       (CASE 
           WHEN cmu.register_service_id IS NOT NULL THEN TRUE 
           ELSE FALSE 
       END)                                  AS hasMaterialsUsed,
               case 
                     when rs.status = CAST(:servicePendingStatus AS hms.register_service_status) then true else false
                    end AS allowCancel,
                    coalesce(rs.request_cancel, false)            AS requestCancel

FROM hms.register_service rs
         LEFT JOIN hms.register r ON r.id = rs.register_id
         LEFT JOIN hms.patient p ON rs.patient_id = p.id
         LEFT JOIN system.sys_service s ON rs.service_id = s.id
         LEFT JOIN system.sys_service_group g ON rs.service_group_id = g.id
         LEFT JOIN system.sys_category sc ON rs.service_type_id = sc.id
         LEFT JOIN system.sys_category request_type ON r.request_type = request_type.id
         LEFT JOIN system.sys_category gender
                   ON p.gender = gender.id AND gender.is_deleted = FALSE AND gender.is_active = TRUE
         LEFT JOIN system.sys_department dept_order ON rs.dept_order = dept_order.id
         LEFT JOIN system.sys_department dept_service ON rs.dept_service = dept_service.id
         LEFT JOIN system.sys_category resource_visit
                   ON r.resource_visit = resource_visit.id AND resource_visit.code = 'CR03'
         LEFT JOIN system.sys_employee e ON r.resource_user = e.id AND r.resource_visit = resource_visit.id AND resource_visit.code = 'CR03'
         LEFT JOIN hms.cls_materials_used cmu ON cmu.register_service_id = rs.id
WHERE rs.is_active = TRUE
  AND rs.is_deleted = FALSE
  AND r.is_active = TRUE
  AND r.is_deleted = FALSE
  AND p.is_active = TRUE
  AND p.is_deleted = FALSE
  AND r.site_id = :siteId
  AND (
    COALESCE(:#{#request.statuses}, NULL) IS NULL 
    OR rs.status::text IN (:#{#request.statuses})
    )
  AND (coalesce(:#{#request.status}, NULL) IS NULL OR rs.status = cast(:#{#request.status?.name} as hms.register_service_status))
  AND sc.code = :#{#serviceTypeCode}
  AND (coalesce(:#{#request.registerCode}, null) IS NULL OR LOWER(r.code) like CONCAT('%',LOWER(:#{#request.registerCode}),'%'))
  AND (coalesce(:#{#request.registerOrderNumber}, null) IS NULL OR LOWER(rs.register_order_number) like CONCAT('%',LOWER(:#{#request.registerOrderNumber}),'%'))
  AND (coalesce(:#{#request.patientName}, null) IS NULL OR LOWER(p.full_name) like CONCAT('%',LOWER(:#{#request.patientName}),'%'))
  AND (coalesce(:#{#request.deptOrder}, null) IS NULL OR rs.dept_order = :#{#request.deptOrder})
    AND (
            coalesce(:#{#request.fromDateOfBirth}, null) IS NULL
            OR p.date_of_birth >= TO_TIMESTAMP(:#{#request.fromDateOfBirth}, 'YYYY-MM-DD')  
            )
  AND (
            coalesce(:#{#request.toDateOfBirth}, null) IS NULL
            OR p.date_of_birth < TO_TIMESTAMP(:#{#request.toDateOfBirth}, 'YYYY-MM-DD') + interval '1 day'
            )
    AND (
            coalesce(:#{#request.fromDateOrder}, null) IS NULL
            OR rs.created_at >= TO_TIMESTAMP(:#{#request.fromDateOrder}, 'YYYY-MM-DD')  
            )
  AND (
            coalesce(:#{#request.toDateOrder}, null) IS NULL
            OR rs.created_at <= TO_TIMESTAMP(:#{#request.toDateOrder}, 'YYYY-MM-DD') + interval '1 day'
            )
  AND (coalesce(:#{#request.requestType}, null) IS NULL OR r.request_type = :#{#request.requestType})
  AND (coalesce(:#{#request.deptService}, null) IS NULL OR rs.dept_service = :#{#request.deptService})
  AND (coalesce(:#{#request.serviceGroupId}, null) IS NULL OR rs.service_group_id = :#{#request.serviceGroupId})

ORDER BY rs.created_at DESC

    """, nativeQuery = true
    )
    fun findAllRSParaclinicalTest(
        serviceTypeCode: String?,
        request: RegisterServiceFunctionalTestRequest,
        servicePendingStatus: String,
        siteId: UUID,
        pageable: Pageable,
    ): Page<RegisterServiceFunctionalTestResponse>

    @Query(
        """
        select rs.*,gender.name as genderName,p.date_of_birth as dateOfBirth,s.name as serviceName,dept.name as deptName,
        p.code as patientCode,p.full_name as patientName,
        empOrder.full_name as userOrderName,
        srh.id as serviceResultId,
        srh.status as serviceResultStatus,
        srh.signed_at as serviceResultSignedAt,
        empSign.full_name as serviceResultSignedByName,
        serviceType.code as serviceTypeCode,
        sg.code as serviceGroupCode,
        e.exam_number as examNumber
        from hms.register_service rs
            left join hms.register r on rs.register_id = r.id and r.is_deleted = false and r.is_active = true
            left join hms.patient p on r.patient_id = p.id and p.is_deleted = false and p.is_active = true
            left join system.sys_service s on rs.service_id = s.id and s.is_deleted = false and s.is_active = true
            left join system.sys_service_group sg on s.service_group_id = sg.id and sg.is_deleted = false and sg.is_active = true
            left join system.sys_category gender on p.gender = gender.id and gender.is_active = true and gender.is_deleted = false
            left join system.sys_department dept on rs.dept_service = dept.id and dept.is_active = true and dept.is_deleted = false
            left join system.sys_employee emp on emp.id = rs.user_service and emp.is_active = true and emp.is_deleted = false
            left join system.sys_employee empOrder on empOrder.id = rs.user_order and empOrder.is_active = true and empOrder.is_deleted = false
            left join system.sys_category serviceType on rs.service_type_id = serviceType.id and serviceType.is_active = true and serviceType.is_deleted = false
            left join hms.service_result_header srh on srh.register_service_id = rs.id and srh.is_deleted = false and srh.is_active = true
            left join hms.exam e on e.id = rs.exam_id and e.is_deleted = false and e.is_active = true
            left join system.sys_employee empSign on empSign.id = srh.signed_by and empSign.is_active = true and empSign.is_deleted = false
        where rs.is_active = true and rs.is_deleted = false AND r.site_id = :siteId
        and (coalesce(:#{#search.specialtyId}, null) is null or s.speciality = :#{#search.specialtyId})
        and (coalesce(:#{#search.registerCode}, null) is null or unaccent(rs.reg_num) ilike concat('%',unaccent(:#{#search.registerCode}),'%')  )
        and (coalesce(:#{#search.registerId}, null) is null or rs.register_id = :#{#search.registerId} )
        and (coalesce(:#{#search.patientCode}, null) is null or unaccent(p.code) ilike concat('%',unaccent(:#{#search.patientCode}),'%')  )
        and (coalesce(:#{#search.patientName}, null) is null or unaccent(p.full_name) ilike concat('%',unaccent(:#{#search.patientName}),'%')  )
        and (coalesce(:#{#search.dateOfBirthFrom}, null) is null or p.date_of_birth >= :#{#search.dateOfBirthFrom})
        and (coalesce(:#{#search.dateOfBirthTo}, null) is null or p.date_of_birth <= :#{#search.dateOfBirthTo})
        and (coalesce(:#{#search.genderId}, null) is null or p.gender = :#{#search.genderId})
        and (coalesce(:#{#search.createdAtFrom}, null) is null or rs.created_at >= :#{#search.createdAtFrom})
        and (coalesce(:#{#search.createdAtTo}, null) is null or rs.created_at <= :#{#search.createdAtTo})
        and (coalesce(:#{#search.procSurTypeId}, null) is null or s.type_procedure_surgery =:#{#search.procSurTypeId})
        and (coalesce(:#{#search.status}, null) is null or rs.status = cast(:#{#search.status?.name} as hms.register_service_status))
        and (coalesce(:#{#search.departmentId}, null) is null or rs.dept_service =:#{#search.departmentId})
        and (coalesce(:#{#search.doctorExeName}, null) is null or unaccent(emp.name) ilike concat('%',unaccent(:#{#search.doctorExeName}),'%'))
        and (coalesce(:#{#search.serviceTypeId}, null) is null or rs.service_type_id = :#{#search.serviceTypeId})
        and (coalesce(:#{#search.serviceTypeCode}, null) is null or serviceType.code = :#{#search.serviceTypeCode})
        and (coalesce(:#{#search.serviceId}, null) is null or rs.service_id = :#{#search.serviceId})
        and (coalesce(:#{#search.serviceName}, null) is null or unaccent(s.name) ilike concat('%',unaccent(:#{#search.serviceName}),'%'))
        and (coalesce(:#{#search.date}, null) is null or true)
    """, nativeQuery = true
    )
    fun search(search: SearchRegisterServiceRequest, siteId: UUID, pageable: Pageable): Page<RegisterServiceProjection>

    @Query(
        """
            with cte as (
                select string_agg(e.full_name, ', ') FILTER (WHERE surgeryRole.code = 'BSC') AS bsc,
                string_agg(e.full_name, ', ') FILTER (WHERE surgeryRole.code = 'DDC') AS ddc,

                service_detail_id as registerServiceId
                from hms.service_result_proc_user procU
                    left join system.sys_employee e on procU.employee_id = e.id and e.is_active = true and e.is_deleted = false
                     left join system.sys_category surgeryRole on surgeryRole.id = procU.role_id and surgeryRole.is_deleted = false and surgeryRole.is_active = true
                group by procU.service_detail_id
            )
            
        select rs.*,gender.name as genderName,p.date_of_birth as dateOfBirth,s.name as serviceName,dept.name as deptName,
        p.code as patientCode,p.full_name as patientName,
        cte.bsc as primaryDoctorName,
        cte.ddc as primaryNurseName,
        userOrder.full_name as userOrderName,
        r.emergency as emergency,
        exists(
            select 1
            from hms.cls_materials_used mu
            where mu.register_service_id = rs.id
        ) as unregisteredConsumable,
        case 
                     when rs.status = CAST(:servicePendingStatus AS hms.register_service_status) then true else false
                    end AS allowCancel,
                    coalesce(rs.request_cancel, false)            AS requestCancel
        from hms.register_service rs
            left join hms.register r on rs.register_id = r.id and r.is_deleted = false and r.is_active = true
            left join hms.patient p on r.patient_id = p.id and p.is_deleted = false and p.is_active = true
            left join system.sys_service s on rs.service_id = s.id and s.is_deleted = false and s.is_active = true
            left join system.sys_category gender on p.gender = gender.id and gender.is_active = true and gender.is_deleted = false
            left join system.sys_department dept on rs.dept_service = dept.id and dept.is_active = true and dept.is_deleted = false
            left join system.sys_employee emp on emp.id = rs.user_service and emp.is_active = true and emp.is_deleted = false
            left join system.sys_employee userOrder on userOrder.id = rs.user_order and userOrder.is_active = true and userOrder.is_deleted = false
            left join system.sys_category serviceType on rs.service_type_id = serviceType.id and serviceType.is_active = true and serviceType.is_deleted = false
            left join cte on cte.registerServiceId = rs.id
        where rs.is_active = true and rs.is_deleted = false AND r.site_id = :siteId
        and (coalesce(:#{#search.specialtyId}, null) is null or s.speciality = :#{#search.specialtyId})
        and (coalesce(:#{#search.registerCode}, null) is null or unaccent(rs.reg_num) ilike concat('%',unaccent(:#{#search.registerCode}),'%')  )
        and (coalesce(:#{#search.patientCode}, null) is null or unaccent(p.code) ilike concat('%',unaccent(:#{#search.patientCode}),'%')  )
        and (coalesce(:#{#search.patientName}, null) is null or unaccent(p.full_name) ilike concat('%',unaccent(:#{#search.patientName}),'%')  )
        and (coalesce(:#{#search.dateOfBirthFrom}, null) is null or p.date_of_birth >= :#{#search.dateOfBirthFrom})
        and (coalesce(:#{#search.dateOfBirthTo}, null) is null or p.date_of_birth <= :#{#search.dateOfBirthTo})
        and (coalesce(:#{#search.genderId}, null) is null or p.gender = :#{#search.genderId})
        and (coalesce(:#{#search.createdAtFrom}, null) is null or date(rs.created_at) >= :#{#search.createdAtFrom})
        and (coalesce(:#{#search.createdAtTo}, null) is null or date(rs.created_at) <= :#{#search.createdAtTo})
        and (coalesce(:#{#search.procSurTypeId}, null) is null or s.type_procedure_surgery =:#{#search.procSurTypeId})
        and (coalesce(:#{#search.status}, null) is null or rs.status = cast(:#{#search.status?.name} as hms.register_service_status))
        and (coalesce(:#{#search.departmentId}, null) is null or rs.dept_service =:#{#search.departmentId})
        and (coalesce(:#{#search.doctorExeName}, null) is null or unaccent(emp.name) ilike concat('%',unaccent(:#{#search.doctorExeName}),'%'))
        and (coalesce(:#{#search.serviceTypeId}, null) is null or rs.service_type_id = :#{#search.serviceTypeId})
        and (coalesce(:#{#search.serviceTypeCode}, null) is null or serviceType.code = :#{#search.serviceTypeCode})
        and (coalesce(:#{#search.serviceId}, null) is null or rs.service_id = :#{#search.serviceId})
        and (coalesce(:#{#search.date}, null) is null or true)
    """, countQuery = """
        select count(1)
        from hms.register_service rs
            left join hms.register r on rs.register_id = r.id and r.is_deleted = false and r.is_active = true
            left join hms.patient p on r.patient_id = p.id and p.is_deleted = false and p.is_active = true
            left join system.sys_service s on rs.service_id = s.id and s.is_deleted = false and s.is_active = true
            left join system.sys_category gender on p.gender = gender.id and gender.is_active = true and gender.is_deleted = false
            left join system.sys_department dept on rs.dept_service = dept.id and dept.is_active = true and dept.is_deleted = false
            left join system.sys_employee emp on emp.id = rs.user_service and emp.is_active = true and emp.is_deleted = false
            left join system.sys_employee userOrder on userOrder.id = rs.user_order and userOrder.is_active = true and userOrder.is_deleted = false
            left join system.sys_category serviceType on rs.service_type_id = serviceType.id and serviceType.is_active = true and serviceType.is_deleted = false
        where rs.is_active = true and rs.is_deleted = false AND r.site_id = :siteId
        and (coalesce(:#{#search.specialtyId}, null) is null or s.speciality = :#{#search.specialtyId})
        and (coalesce(:#{#search.registerCode}, null) is null or unaccent(rs.reg_num) ilike concat('%',unaccent(:#{#search.registerCode}),'%')  )
        and (coalesce(:#{#search.patientCode}, null) is null or unaccent(p.code) ilike concat('%',unaccent(:#{#search.patientCode}),'%')  )
        and (coalesce(:#{#search.patientName}, null) is null or unaccent(p.full_name) ilike concat('%',unaccent(:#{#search.patientName}),'%')  )
        and (coalesce(:#{#search.dateOfBirthFrom}, null) is null or p.date_of_birth >= :#{#search.dateOfBirthFrom})
        and (coalesce(:#{#search.dateOfBirthTo}, null) is null or p.date_of_birth <= :#{#search.dateOfBirthTo})
        and (coalesce(:#{#search.genderId}, null) is null or p.gender = :#{#search.genderId})
        and (coalesce(:#{#search.createdAtFrom}, null) is null or date(rs.created_at) >= :#{#search.createdAtFrom})
        and (coalesce(:#{#search.createdAtTo}, null) is null or date(rs.created_at) <= :#{#search.createdAtTo})
        and (coalesce(:#{#search.procSurTypeId}, null) is null or s.type_procedure_surgery =:#{#search.procSurTypeId})
        and (coalesce(:#{#search.status}, null) is null or rs.status = cast(:#{#search.status?.name} as hms.register_service_status))
        and (coalesce(:#{#search.departmentId}, null) is null or rs.dept_service =:#{#search.departmentId})
        and (coalesce(:#{#search.doctorExeName}, null) is null or unaccent(emp.name) ilike concat('%',unaccent(:#{#search.doctorExeName}),'%'))
        and (coalesce(:#{#search.serviceTypeId}, null) is null or rs.service_type_id = :#{#search.serviceTypeId})
        and (coalesce(:#{#search.serviceTypeCode}, null) is null or serviceType.code = :#{#search.serviceTypeCode})
        and (coalesce(:#{#search.serviceId}, null) is null or rs.service_id = :#{#search.serviceId})
        and (coalesce(:#{#search.date}, null) is null or true)
    """, nativeQuery = true
    )
    fun searchSurgeryProcedure(
        search: SearchRegisterServiceRequest,
        servicePendingStatus: String,
        siteId: UUID,
        pageable: Pageable,
    ): Page<RegisterServiceProjection>

    @Query(
        """
       SELECT DISTINCT rs.id                AS registerServiceId,
       r.code                               AS registerCode,
       rs.register_order_number             AS registerOrderNumber,
       p.full_name                          AS customerName,
       gender.name                          AS gender,
       p.year_of_birth                      AS yearOfBirth,
       s.name                               AS serviceName,
       r.register_date                      AS registerDate,
       rs.dept_service                      AS departmentId,
       p.date_of_birth                      AS dateOfBirth,
       rs.created_at                        AS orderAt,
       e.full_name                          AS userOrder,
       s.service_group_id                   AS serviceGroupId,
       rs.register_order_id                 AS registerOrderId,
       rs.service_id                        AS serviceId,
       (eo.preliminary_diagnosis)           AS preliminaryDiagnosis,
       rs.status                            AS status,
       p.id                                 AS patientId,
       r.id                                 AS registerId,
       r.register_type                      AS registerType,
       registerType.name                    AS registerTypeName,
       rs.start_time                        AS startTime,
       rs.type_price_id                     AS priceType,
       priceType.name                       AS priceTypeName,
       s.is_pacs                            AS pacs,
       rs.pacs_code                         AS pacsCode,
       e.code                               AS userOrderCode,
       ep.note                              AS examPrescriptionNote,
       sd.name                              AS departmentName,
       sd.code                              AS departmentCode,
       CASE 
           WHEN pr.pacs_code IS NOT NULL THEN TRUE
           ELSE FALSE
       END AS flagCheckResultPacsToHis
FROM hms.register_service rs
         LEFT JOIN hms.register r
                   ON r.id = rs.register_id
         LEFT JOIN hms.patient p ON rs.patient_id = p.id
         LEFT JOIN hms.register_order ro
                   ON rs.register_order_id = ro.id AND rs.register_id = ro.register_id AND p.id = ro.patient_id AND
                      ro.is_active = TRUE AND ro.is_deleted = FALSE
         LEFT JOIN system.sys_service s ON rs.service_id = s.id
         LEFT JOIN system.sys_category gender
                   ON p.gender = gender.id AND gender.is_deleted = FALSE AND gender.is_active = TRUE
         LEFT JOIN system.sys_employee e ON rs.user_order = e.id
         LEFT JOIN hms.exam ex
                   ON rs.service_id = ex.service_id
                       AND rs.register_id = ex.register_id
                       AND ex.is_deleted = FALSE
         LEFT JOIN hms.exam_overview eo ON eo.exam_id = ex.id 
         LEFT JOIN hms.exam_prescription ep
                   ON ex.id = ep.exam_id AND ep.is_deleted = FALSE
         LEFT JOIN system.sys_category registerType ON r.register_type = registerType.id
         LEFT JOIN system.sys_category priceType ON r.register_type = priceType.id
         LEFT JOIN system.sys_department sd ON rs.dept_order = sd.id
         LEFT JOIN hms.pacs_result pr ON rs.pacs_code = pr.pacs_code
WHERE rs.is_active = TRUE
  AND rs.is_deleted = FALSE
  AND r.is_active = TRUE
  AND r.is_deleted = FALSE
  AND p.is_active = TRUE
  AND p.is_deleted = FALSE
  AND (coalesce(:#{#registerServiceId}, null) IS NULL OR rs.id = :#{#registerServiceId})
    """, nativeQuery = true
    )
    fun findInforRegisterServiceById(
        registerServiceId: UUID?,
        examIcdType: ExamIcdType = ExamIcdType.PRELIMINARY,
    ): RegisterServiceCoordination

    @Query(
        """
       select rs.id                    as id,
       r.code                   as registercode,
       rs.register_id                   as registerId,
       ro.register_order_number as registerordernumber,
       ro.id as registerorderid,
       p.id              as patientid,
       p.full_name              as patientname,
       p.code              as patientcode,
       r.address_id              as patientAddressid,
       ad.full_name              as patientAddressname,
       rs.service_type_id        as servicetypeid,
       servicetype.name         as servicetypename,
       gender.name              as gendername,
       p.date_of_birth          as dateofbirth,
       s.id                   as serviceId,
       s.name                   as servicename,
       r.register_date          as registerdate,
       rs.dept_service          as departmentid,
       rs.created_at            as createdat,
       rs.status               as status,
        typeProcedure.name as typeProcedureSurgeryName
from hms.register_service rs
         left join hms.register r
                   on r.id = rs.register_id
         left join hms.patient p on rs.patient_id = p.id
         left join hms.register_order ro
                   on rs.register_order_id = ro.id and rs.register_id = ro.register_id and p.id = ro.patient_id and
                      ro.is_active = true and ro.is_deleted = false
         left join system.sys_service s on rs.service_id = s.id
         left join system.sys_category gender
                   on p.gender = gender.id and gender.is_deleted = false and gender.is_active = true
         left join system.sys_category servicetype
                   on rs.service_type_id = servicetype.id and servicetype.is_deleted = false and servicetype.is_active = true
         left join system.sys_employee e on rs.user_order = e.id
         left join system.sys_administrative_division ad on r.address_id = ad.id and ad.is_deleted = false and ad.is_active = true
         left join system.sys_category typeProcedure  on s.type_procedure_surgery = typeProcedure.id and typeProcedure.is_deleted = false and typeProcedure.is_active = true
where rs.is_active = true
  and rs.is_deleted = false
  and r.is_active = true
  and r.is_deleted = false
  and p.is_active = true
  and p.is_deleted = false
  and rs.id = :#{#id}
    """, nativeQuery = true
    )
    fun findByIdDetail(id: UUID?): RegisterServiceProjection

    //    @Query(
//        """
//        SELECT rs.id AS registerServiceId,
//        s.id AS serviceId,
//        s.code AS serviceCode,
//        s.name AS serviceName,
//        srh.status AS resultHeaderStatus
//        FROM system.sys_service s
//                 JOIN hms.register_service rs ON s.id = rs.service_id AND rs.is_deleted = FALSE AND rs.is_active = TRUE
//                 JOIN hms.register_order ro ON rs.register_order_id = ro.id AND ro.is_deleted = FALSE AND ro.is_active = TRUE
//                 JOIN hms.service_result_header srh ON rs.id = srh.register_service_id AND ro.id = srh.register_order_id
//        WHERE ro.id = :registerOrderId
//    """, nativeQuery = true
//    )
    @Query(
        """
        SELECT srh.id AS resultHeaderId,	
  		srh.code AS resultHeaderCode,
		srh.status AS resultHeaderStatus,
        srh.service_group_id AS serviceGroupId, 
        sg.code AS serviceGroupCode,
         srh.dept_service AS departmentId,
         d.name AS departmentName,
         srh.signed_at  AS signedAt
		FROM hms.service_result_header srh
            LEFT JOIN system.sys_service_group sg ON srh.service_group_id =  sg.id AND sg.is_deleted = FALSE AND sg.is_active = TRUE
            LEFT JOIN hms.register_service rs ON srh.register_service_id =  rs.id AND rs.is_deleted = FALSE AND rs.is_active = TRUE
            LEFT JOIN system.sys_department d ON srh.dept_service = d.id AND d.is_active = true AND d.is_deleted = FALSE
        WHERE srh.register_order_id = :registerOrderId AND srh.is_deleted = FALSE AND srh.is_active = TRUE
            AND srh.status <> CAST(:resultHeaderCancelStatus AS hms.cls_service_result_header_status)
        
    """, nativeQuery = true
    )
//    AND srh.status = ANY(CAST(:resultHeaderStatuses AS hms.cls_service_result_header_status[]))
    fun findByRegisterOrder(
        registerOrderId: UUID,
        resultHeaderCancelStatus: String = ClsServiceResultHeaderStatus.CANCEL.name
    ): List<RegisterServiceInfo>

    @Query(
        """
        SELECT SUM(rs.price * rs.quantity)
        FROM RegisterServiceEntity rs
        WHERE rs.registerId = :registerId AND rs.status = :registerServiceStatus
    """
    )
    fun calculateRegisterPrice(registerId: UUID, registerServiceStatus: RegisterServiceStatus): BigDecimal?

    fun findByServiceIdAndRegisterId(serviceId: UUID, registerId: UUID): RegisterServiceEntity?

    @Query(
        """
        SELECT
            rs.id                    AS registerServiceId,
            rs.id||'_'||gs                    AS registerServiceIdTime,
            r.id                   AS registerId,
            r.code                   AS registerCode,
            rs.register_order_number AS registerOrderCode,
            p.id                   AS patientId,
            p.code                   AS patientCode,
            p.full_name              AS patientName,
            gender.name              AS patientGender,
            p.date_of_birth          AS patientDob,
            resource.name            AS requestType,
            e.full_name              AS userServiceName,
            rs.start_time            AS startTime,
            rs.service_id            AS serviceId,
            st.code                  AS serviceTypeCode,
            ex.id                    AS examId,
            gs AS item_no
        FROM hms.register_service rs
         LEFT JOIN hms.register r
                   ON rs.register_id = r.id AND r.is_deleted = FALSE
         LEFT JOIN hms.patient p
                   ON rs.patient_id = p.id AND p.is_deleted = FALSE
         LEFT JOIN system.sys_employee e
                   ON rs.user_service = e.id AND e.is_deleted = FALSE
         LEFT JOIN system.sys_category resource
                   ON resource.id = r.resource_visit AND resource.is_deleted = FALSE
         LEFT JOIN system.sys_category gender
                   ON p.gender = gender.id AND gender.is_deleted = FALSE
         LEFT JOIN hms.exam ex
                   ON rs.service_id = ex.service_id
                       AND rs.register_id = ex.register_id
                       AND ex.is_deleted = FALSE
         LEFT JOIN hms.exam_prescription ep
                   ON ex.id = ep.exam_id AND ep.is_deleted = FALSE
         LEFT JOIN hms.cls_materials_used mu
                   ON mu.register_service_id = rs.id
         LEFT JOIN system.sys_service s on rs.service_id = s.id and s.is_deleted = FALSE
         LEFT JOIN system.sys_service_group sg on sg.id = s.service_group_id and sg.is_deleted = FALSE
         LEFT JOIN system.sys_category st on sg.type_id = st.id and st.is_deleted = FALSE
         JOIN LATERAL generate_series(1, rs.quantity) AS gs ON TRUE
        WHERE
            (coalesce(:#{#search.serviceId}, null) is null or rs.service_id = :#{#search.serviceId})
            and (coalesce(:#{#search.date}, null) is null or date(rs.start_time) = :#{#search.date})        
            and rs.status IN (
                CAST(:#{#statusExecuted.name} AS hms.register_service_status),
                CAST(:#{#statusPendingConfirmation.name} AS hms.register_service_status),
                CAST(:#{#statusPendingResult.name} AS hms.register_service_status),
                CAST(:#{#statusReleaseResults.name} AS hms.register_service_status),
                CAST(:#{#statusExecuting.name} AS hms.register_service_status)
        )
              AND ep.id IS NULL
              AND mu.id IS NULL
    """, nativeQuery = true
    )
    fun getAllUnregisteredConsumableRegisterServices(
        search: SearchRegisterServiceRequest,
        pageable: Pageable,
        statusExecuted: RegisterServiceStatus = RegisterServiceStatus.EXECUTED,
        statusPendingConfirmation: RegisterServiceStatus = RegisterServiceStatus.PENDING_CONFIRMATION,
        statusPendingResult: RegisterServiceStatus = RegisterServiceStatus.PENDING_RESULT,
        statusReleaseResults: RegisterServiceStatus = RegisterServiceStatus.RELEASE_RESULTS,
        statusExecuting: RegisterServiceStatus = RegisterServiceStatus.EXECUTING,
    ): Page<UnregisteredConsumableRegisterServices>

    @Query(
        """
            SELECT COUNT(rs) FROM hms.register_service rs 
            WHERE rs.register_order_id = :registerOrderId
            AND rs.fee_status = cast(:#{#feeStatus.name} as hms.fee_status)
        """,
        nativeQuery = true
    )
    fun countRegisterServiceUnPaidByRegisterOrderId(registerOrderId: UUID, feeStatus: FeeStatus): Int

    @Query(
        """
        SELECT 
            rs.id as registerServiceId,
            r.code as registerCode,
            p.full_name as patientFullName,
            cate_gender.name as genderName,
            cate_register_type.name as registerTypeName,
            cate_resource_visit.name as resourceVisitName,
            p.phone_number as phoneNumber,
            sys_service.name as serviceName,
            rs.register_order_number as registerOrderNumber,
            emp_user_order.full_name as empUserOrderName,
            rs.created_at as registerServiceCreateAt,
            rs.status as registerServiceStatus,
            rs.fee_status AS registerServiceFeeStatus,
            fee.fee_number as feeNumber,
            rs.confirm_at as confirmAt,
            emp_user_confirm.full_name as userConfirmName,
            rs.fee_id as feeId,
            r.id as registerId,
            fee.service_combo_customer_id AS serviceComboCustomerId
        FROM hms.register_service rs
            LEFT JOIN hms.patient p ON p.id = rs.patient_id
            LEFT JOIN hms.register r ON r.id = rs.register_id
            LEFT JOIN system.sys_category cate_gender ON cate_gender.id = p.gender
            LEFT JOIN system.sys_category cate_register_type ON cate_register_type.id = r.register_type
            LEFT JOIN system.sys_category cate_resource_visit ON cate_resource_visit.id = r.resource_visit
            LEFT JOIN system.sys_service sys_service ON sys_service.id = rs.service_id
            LEFT JOIN system.sys_employee emp_user_order ON emp_user_order.id = rs.user_order
            LEFT JOIN hms.fee fee on fee.id = rs.fee_id
            LEFT JOIN system.sys_employee emp_user_confirm ON emp_user_confirm.id = rs.user_confirm
            LEFT JOIN system.sys_service_group ssg ON ssg.id = rs.service_group_id
            LEFT JOIN system.sys_category cate_resource_service_type ON cate_resource_service_type.id = ssg.type_id
        WHERE rs.is_active = TRUE
            AND rs.is_deleted = FALSE
            AND p.is_active = TRUE
            AND p.is_deleted = FALSE
            AND cate_resource_service_type.code NOT IN (:#{#search.serviceTypeCodes})
            AND (coalesce(:#{#search.patientCode}, null) is null or unaccent(p.code) ilike concat('%',unaccent(:#{#search.patientCode}),'%')  )
            AND (coalesce(:#{#search.registerCode}, null) is null or unaccent(r.code) ilike concat('%',unaccent(:#{#search.registerCode}),'%')  )
            AND (coalesce(:#{#search.patientFullName}, null) is null or unaccent(p.full_name) ilike concat('%',unaccent(:#{#search.patientFullName}),'%')  )
            AND (coalesce(:#{#search.serviceId}, null) is null or rs.service_id = :#{#search.serviceId})
            AND (coalesce(:#{#search.userOrderName}, null) is null or unaccent(emp_user_order.full_name) ilike concat('%',unaccent(:#{#search.userOrderName}),'%')  )
            AND (coalesce(:#{#search.feeStatus}, null) IS NULL OR rs.fee_status = cast(:#{#search.feeStatus?.name } as hms.fee_status))
            AND (coalesce(:#{#search.fromRegisterServiceCreatedAt},null) is null or rs.created_at >= :#{#search.fromRegisterServiceCreatedAt} )
            AND (coalesce(:#{#search.toRegisterServiceCreatedAt},null) is null or rs.created_at <= :#{#search.toRegisterServiceCreatedAt} )
            AND r.site_id = :siteIdLogin
    """, nativeQuery = true
    )
    fun searchOtherMedicalServiceOrdersList(siteIdLogin: UUID?, search: SearchOtherMedicalServiceOrdersListRequest, pageable: Pageable):
            Page<OtherMedicalServiceOrdersListProjection>

    fun findByExamIdAndServiceIdAndIsDeletedFalseAndIsActiveTrue(
        examId: UUID,
        serviceId: UUID,
    ): List<RegisterServiceEntity>

    fun findAllByRegisterIdAndIsDeletedAndIsActive(
        registerId: UUID,
        isDeleted: Boolean = false,
        isActive: Boolean = true,
    ): List<RegisterServiceEntity>

    @Query(
        """
            SELECT ss.is_pacs
            FROM system.sys_service ss 
            LEFT JOIN hms.register_service rs ON ss.id = rs.service_id
            WHERE rs.is_deleted = FALSE AND rs.is_active = TRUE
            AND rs.id = :registerServiceId
        """,
        nativeQuery = true
    )
    fun getIsPacsByRegisterServiceId(registerServiceId: UUID): Boolean

    @Query(
        """
            SELECT p.id                AS patientId,
       p.code              AS patientCode,
       p.id_num            AS idNum,
       p.full_name         AS patientName,
       CASE
           WHEN gender.name = 'Nam' THEN 'Female'
           ELSE 'Male' END AS gender,
       p.phone_number      AS patientPhoneNumber,
       p.date_of_birth     AS dateOfBirth,
       p.full_address      AS fullAddress
FROM hms.register_service rs
         LEFT JOIN hms.patient p ON rs.patient_id = p.id
         LEFT JOIN hms.register r ON rs.register_id = r.id
         LEFT JOIN system.sys_category gender ON p.gender = gender.id
where rs.id = :registerServiceId
        """,
        nativeQuery = true
    )
    fun getInfoPatientByRegisterServiceId(registerServiceId: UUID): PatientInfoToPacs

    @Query(
        """
            SELECT ss.*, sc.name AS groupMachineService
             FROM system.sys_service ss
            LEFT JOIN hms.register_service rs ON ss.id = rs.service_id
            LEFT JOIN system.service_machine sm ON ss.id = sm.service_id
            LEFT JOIN system.sys_category sc ON sm.machine_group_id = sc.id
            WHERE rs.id = :registerServiceId
        """,
        nativeQuery = true
    )
    fun getServiceByRegisterServiceId(registerServiceId: UUID): SysServiceProjection

    @Query(
        """
            SELECT rs.* FROM hms.register_service rs
            INNER JOIN system.sys_service ss ON rs.service_id = ss.id AND ss.is_pacs = TRUE
            WHERE rs.service_id IN (:lstServiceId);
        """,
        nativeQuery = true
    )
    fun getLstRegisterServiceIsPacs(lstServiceId: List<UUID>): List<RegisterServiceEntity>

    @Query(
        """
        SELECT rs.id AS registerServiceId,
        rs.register_order_id,
        rs.register_order_number,
        rs.service_id,
        rs.service_group_id,
        rs.dept_service,
        s.separate_print,
        s.code AS serviceCode,
        s.name AS serviceName,
        rs.fee_status,
        rs.status,
        rs.request_cancel,
        case when rs.status = CAST(:servicePendingStatus AS hms.register_service_status) then true else false end AS allowCancel
        FROM hms.register_service rs
        LEFT JOIN system.sys_service s ON s.id = rs.service_id AND s.is_deleted = FALSE AND s.is_active = TRUE
        WHERE rs.register_order_id = :registerOrderId AND rs.is_deleted = FALSE AND rs.is_active = TRUE
    """, nativeQuery = true
    )
    fun findAllPrescribedServiceByRegisterOrderId(
        registerOrderId: UUID,
        servicePendingStatus: String,
    ): List<PrescribedServiceProjection>

    fun getAllByIdInAndIsDeletedFalse(ids: List<UUID>): MutableList<RegisterServiceEntity>

    @Query(
        """
       SELECT rs.id              AS registerServiceId,
       rs.register_id     AS registerId,
       p.id               AS patientId,
       s.name             AS serviceName,
       p.full_name        AS patientName,
       f.fee_number       AS feeNumber,
       fc.cancel_no       AS cancelNo,
       userConfirmRequestCancel.full_name AS userConfirmRequestCancel,
       TO_CHAR(fc.fee_cancel_time, 'DD-MM-YYYY HH24:MI') AS confirmCancelDate,
       cancelUser.full_name AS cancelUserName,
       TO_CHAR(rs.cancel_at, 'DD-MM-YYYY HH24:MI')       AS cancelAt
FROM hms.register_service rs
         LEFT JOIN hms.fee f on rs.fee_id = f.id and f.is_deleted = false and f.is_active = true
         LEFT JOIN hms.fee_cancel fc ON f.id = fc.fee_cancel_ref
         LEFT JOIN hms.register r ON r.id = rs.register_id AND r.is_active = TRUE AND r.is_deleted = FALSE
         LEFT JOIN hms.patient p ON rs.patient_id = p.id AND p.is_active = TRUE AND p.is_deleted = FALSE
         LEFT JOIN system.sys_service s ON rs.service_id = s.id
         LEFT JOIN system.sys_employee cancelUser ON rs.cancel_user_id = cancelUser.id
         LEFT JOIN system.sys_employee userConfirmRequestCancel ON fc.employee_id = userConfirmRequestCancel.id
WHERE rs.is_active = TRUE
  AND rs.is_deleted = FALSE
  
  -- QC-CRUD #5: tham số null không cast làm Postgres báo "could not determine data type"
  AND (cast(:#{#request.siteId} as uuid) IS NULL OR rs.site_id = cast(:#{#request.siteId} as uuid))
  AND (cast(:#{#request.patientName} as text) IS NULL
     OR p.full_name ILIKE CONCAT('%', cast(:#{#request.patientName} as text), '%'))
     AND (cast(:#{#request.feeNumber} as text) IS NULL
     OR f.fee_number ILIKE CONCAT('%', cast(:#{#request.feeNumber} as text), '%'))
  AND (cast(:#{#request.requestCancel} as boolean) IS NULL OR rs.request_cancel = cast(:#{#request.requestCancel} as boolean))
  AND (
            cast(:#{#request.fromDateCancelAt} as text) IS NULL
            OR rs.cancel_at >= TO_TIMESTAMP(cast(:#{#request.fromDateCancelAt} as text), 'YYYY-MM-DD')
            )
  AND (
            cast(:#{#request.toDateCancelAt} as text) IS NULL
            OR rs.cancel_at <= TO_TIMESTAMP(cast(:#{#request.toDateCancelAt} as text), 'YYYY-MM-DD') + interval '1 day'
            )
  ORDER BY rs.cancel_at DESC
    """, nativeQuery = true
    )
    fun getLstRSRequestCancel(
        request: RegisterServiceRequestCancel,
        pageable: Pageable,
    ): List<RegisterServiceRequestCancelRes>

    fun getAllByIdIn(ids: List<UUID>): MutableList<RegisterServiceEntity>

    @Query(
        """
        select rs.* 
        from hms.register_service rs
        join system.sys_service s on rs.service_id = s.id and s.not_result = false
        where rs.register_id = :registerId
        and rs.is_deleted = false and rs.is_active = true
    """, nativeQuery = true
    )
    fun getAllIdByRegisterIdAndNotResultFalse(registerId: UUID): List<RegisterServiceProjection>

    @Query(
        """
        select rs.*,s.not_result as notResult
        from hms.register_service rs
        join system.sys_service s on rs.service_id = s.id
        where rs.is_deleted = false and rs.is_active = true
        and rs.id in (:newRegisterServiceIds)
    """, nativeQuery = true
    )
    fun getResgisterServicesMoreInfoByIds(newRegisterServiceIds: List<UUID>): List<RegisterServiceProjection>
}