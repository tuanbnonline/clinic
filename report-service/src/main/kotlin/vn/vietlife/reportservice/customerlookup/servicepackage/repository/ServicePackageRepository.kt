package vn.vietlife.reportservice.customerlookup.servicepackage.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.reportservice.customerlookup.servicepackage.dto.request.ServicePackageSearchRequest
import vn.vietlife.reportservice.customerlookup.servicepackage.dto.response.ServicePackageProjection
import vn.vietlife.reportservice.form.entity.PrintReportEntity
import java.util.UUID

interface ServicePackageRepository: JpaRepository<PrintReportEntity, UUID> {

    @Query(
        value = """
        SELECT DISTINCT
            sc.name AS serviceComboName,
            COALESCE(scc.price_sell, 0) AS priceSell,
            se.name AS employeeName,
            scc.contract_time AS contractTime,
            scc.active_time as activeTime,
            scc.expire_time AS expireTime,
            CASE
                WHEN scc.expire_time IS NULL THEN 'Còn hiệu lực'
                WHEN scc.active_time > CURRENT_DATE THEN 'Chưa có hiệu lực'
                WHEN scc.expire_time < CURRENT_DATE THEN 'Hết hiệu lực'
                ELSE 'Còn hiệu lực'
            END AS status
        FROM hms.service_combo_customer scc
            LEFT JOIN hms.patient p on p.id = scc.customer_id
            LEFT JOIN hms.register reg ON reg.patient_id = p.id
            LEFT JOIN system.sys_service_combo sc on sc.id = scc.combo_id
            LEFT JOIN system.sys_employee se on se.id = scc.employee_id
            LEFT JOIN system.sys_category gender_cat ON gender_cat.id = p.gender
        WHERE p.is_deleted = FALSE
          AND p.is_active = TRUE
          AND scc.is_deleted = FALSE
          AND scc.is_active = TRUE
          AND (coalesce(:#{#searchParam.customerCode},null) is null or p.code ILIKE CONCAT('%', lower(:#{#searchParam.customerCode}), '%'))
          AND (coalesce(:#{#searchParam.customerName},null) is null or p.full_name ILIKE CONCAT('%', lower(:#{#searchParam.customerName}), '%'))
          AND (coalesce(:#{#searchParam.customerGender},null) is null or gender_cat.id = :#{#searchParam.customerGender})
          AND (coalesce(:#{#searchParam.customerDob},null) is null or p.date_of_birth = :#{#searchParam.customerDob})
          AND (coalesce(:#{#searchParam.customerPhone},null) is null or p.phone_number ILIKE CONCAT('%', lower(:#{#searchParam.customerPhone}), '%'))
          AND (coalesce(:#{#searchParam.customerAddress},null) is null or reg.address_detail ILIKE CONCAT('%', lower(:#{#searchParam.customerAddress}), '%'))
          AND (coalesce(:#{#searchParam.registerDateStart},null) is null or reg.register_date >= :#{#searchParam.registerDateStart})
          AND (coalesce(:#{#searchParam.registerDateEnd},null) is null or reg.register_date <= :#{#searchParam.registerDateEnd})
        ORDER BY scc.contract_time DESC
    """,
        countQuery = """
        SELECT COUNT(DISTINCT scc.id)
        FROM hms.service_combo_customer scc
            LEFT JOIN hms.patient p on p.id = scc.customer_id
            LEFT JOIN hms.register reg ON reg.patient_id = p.id
            LEFT JOIN system.sys_service_combo sc on sc.id = scc.combo_id
            LEFT JOIN system.sys_employee se on se.id = scc.employee_id
            LEFT JOIN system.sys_category gender_cat ON gender_cat.id = p.gender
        WHERE p.is_deleted = FALSE
          AND p.is_active = TRUE
          AND scc.is_deleted = FALSE
          AND scc.is_active = TRUE
          AND (coalesce(:#{#searchParam.customerCode},null) is null or p.code ILIKE CONCAT('%', lower(:#{#searchParam.customerCode}), '%'))
          AND (coalesce(:#{#searchParam.customerName},null) is null or p.full_name ILIKE CONCAT('%', lower(:#{#searchParam.customerName}), '%'))
          AND (coalesce(:#{#searchParam.customerGender},null) is null or gender_cat.id = :#{#searchParam.customerGender})
          AND (coalesce(:#{#searchParam.customerDob},null) is null or p.date_of_birth = :#{#searchParam.customerDob})
          AND (coalesce(:#{#searchParam.customerPhone},null) is null or p.phone_number ILIKE CONCAT('%', lower(:#{#searchParam.customerPhone}), '%'))
          AND (coalesce(:#{#searchParam.customerAddress},null) is null or reg.address_detail ILIKE CONCAT('%', lower(:#{#searchParam.customerAddress}), '%'))
          AND (coalesce(:#{#searchParam.registerDateStart},null) is null or reg.register_date >= :#{#searchParam.registerDateStart})
          AND (coalesce(:#{#searchParam.registerDateEnd},null) is null or reg.register_date <= :#{#searchParam.registerDateEnd})
    """,
        nativeQuery = true
    )
    fun servicePackageSearch(
        searchParam: ServicePackageSearchRequest,
        pageable: Pageable
    ): Page<ServicePackageProjection>

}