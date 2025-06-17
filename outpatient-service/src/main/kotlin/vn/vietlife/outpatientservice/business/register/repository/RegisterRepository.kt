package vn.vietlife.outpatientservice.business.register.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.outpatientservice.business.examination.dto.response.projecttion.FeeHistoryProjection
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterSearchModel
import vn.vietlife.outpatientservice.business.register.dto.response.IOutpatientVisit
import vn.vietlife.outpatientservice.business.register.dto.response.RegisterCategoryDTO
import vn.vietlife.outpatientservice.business.register.dto.response.RegisterProjection
import vn.vietlife.outpatientservice.business.register.entity.RegisterEntity


interface RegisterRepository : JpaRepository<RegisterEntity, Long> {

    @Query(
        """
        select 
            r.id as id,
            r.code as registerCode,
            p.code as patientCode,
            p.full_name as fullName,
            c.name as gender,
            p.date_of_birth as dateOfBirth,
            r.register_date as registerDate,
            p.address as address,
            r.create_by as createBy
        from hms.his_register r
            join hms.his_patient p on r.patient_id = p.id
            left join system.sys_category c on p.gender = c.id and c.is_deleted = false and c.is_active = true
        where 
            (coalesce(:#{#searchModel.fullName},null) is null or lower(p.full_name) like concat('%',lower(:#{#searchModel.fullName}),'%') )
        and (coalesce(:#{#searchModel.registerCode},null) is null or lower(r.code) like concat('%',lower(:#{#searchModel.registerCode}),'%') )
        and (coalesce(:#{#searchModel.patientCode},null) is null or lower(p.code) like concat('%',lower(:#{#searchModel.patientCode}),'%') )
        and (coalesce(:#{#searchModel.dateOfBirth},null) is null or p.date_of_birth = :#{#searchModel.dateOfBirth} )
        and (coalesce(:#{#searchModel.gender},null) is null or p.gender = :#{#searchModel.gender} )
        and (coalesce(:#{#searchModel.phoneNumber},null) is null or lower(p.phone_number) like concat('%',lower(:#{#searchModel.phoneNumber}),'%')  )
        and (coalesce(:#{#searchModel.createdBy},null) is null or r.create_by = :#{#searchModel.createdBy} )
        and (coalesce(:#{#searchModel.requestType},null) is null or r.request_type = :#{#searchModel.requestType} )
        and (coalesce(:#{#searchModel.registerDateFromDate},null) is null or r.register_date >= :#{#searchModel.registerDateFromDate} )
        and (coalesce(:#{#searchModel.registerDateToDate},null) is null or r.register_date <= :#{#searchModel.registerDateToDate} )
        and (coalesce(:#{#searchModel.statusId},null) is null or r.status_id = :#{#searchModel.statusId} )
        and r.is_deleted = false
        and r.is_active = true
        and p.is_deleted = false
        and p.is_active = true
    """, nativeQuery = true
    )
    fun search(
        searchModel: RegisterSearchModel,
        pageable: Pageable
    ): Page<RegisterProjection>

    fun findByCodeLikeIgnoreCase(code: String): List<RegisterCategoryDTO>
    fun findByCode(code: String): RegisterCategoryDTO

    @Query(
        """
            SELECT r.id            AS registerId,
               r.code          AS registerCode,
               p.id            AS patientId,
               p.code          AS pid,
               p.full_name     AS fullName,
               p.gender        AS genderId,
               gender.name     AS genderName,
               p.phone_number  AS phoneNumber,
               p.full_address  AS address,
               p.date_of_birth AS dateOfBirth,
               p.year_of_birth AS yearOfBirth,
               p.id_num        AS citizenId,
               r.prioritize    AS priority,
               r.priority_type AS priorityId,
               priority.name   AS priorityName,
               ''              AS diagnosis,
               0               AS treatmentPlanId,
               ''              AS treatmentPlanName,
               r.status        AS examinationStatus,
               0               AS serviceId,
               ''              AS serviceName,
               0               AS doctorId,
               ''              AS doctorName,
               r.create_at     AS createdAt,
               r.register_type AS registerType
        FROM hms.his_register r
                 LEFT JOIN hms.his_patient p ON r.patient_id = p.id
                 LEFT JOIN system.sys_category gender ON p.gender = gender.id
                 LEFT JOIN system.sys_category priority ON r.priority_type = priority.id
        WHERE r.code = :registerCode
    """, nativeQuery = true
    )
    fun findOutpatientVisitByCode(registerCode: String): IOutpatientVisit

    @Query("""
        SELECT f.fee_type          AS feeType,
                   CASE
                       WHEN fd.fee_request_doc IS NOT NULL AND fd.fee_request_doc <> '' THEN s.name
                       WHEN fd.is_combo = TRUE THEN sc.name
                       END             AS name,
                   CASE
                       WHEN fd.fee_request_doc IS NOT NULL AND fd.fee_request_doc <> '' THEN rs.created_at
                       WHEN fd.is_combo = TRUE THEN scc.contract_time
                       END             AS prescribeTime,
                   CASE
                       WHEN fd.fee_request_doc IS NOT NULL AND fd.fee_request_doc <> '' THEN emp_service.full_name
                       WHEN fd.is_combo = TRUE THEN emp_combo.full_name
                       END             AS prescriber,
                   fd.quantity         AS quantity,
                   fd.fee_price_cash   AS price,
                   fd.fee_total_amount AS totalAmount,
                   fd.fee_discount     AS discountAmount,
                   fd.fee_paid         AS paymentAmount,
                   fd.fee_status       AS paymentStatus,
                   f.fee_number        AS feeNumber,
                   f.fee_time          AS paymentTime,
                   fd.usage_status     AS usageStatus
            FROM hms.hms_fee_detail fd
                     LEFT JOIN hms.hms_fee f ON f.id = fd.fee_id
                     LEFT JOIN hms.his_register r ON r.id = f.register_id
                     LEFT JOIN system.sys_service s
                               ON s.id = fd.fee_item_id AND fd.fee_request_doc IS NOT NULL AND fd.fee_request_doc <> ''
                     LEFT JOIN hms.his_register_service rs ON rs.service_id = s.id AND rs.register_id = r.id
                     LEFT JOIN system.sys_employee emp_service ON emp_service.id = rs.created_by
                     LEFT JOIN system.sys_service_combo sc ON sc.id = fd.fee_item_id AND fd.is_combo = TRUE
                     LEFT JOIN hms.service_customer_combo scc ON scc.id = fd.fee_item_id AND fd.is_combo = TRUE
                     LEFT JOIN system.sys_employee emp_combo ON emp_combo.id = scc.employee_id
            WHERE r.id = :registerId
    """, nativeQuery = true)
    fun getFeeHistories(registerId: Long): List<FeeHistoryProjection>
}