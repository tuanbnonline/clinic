package vn.vietlife.reportservice.customerlookup.history.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.reportservice.customerlookup.history.dto.request.CustomerRegisterHistorySearchRequest
import vn.vietlife.reportservice.customerlookup.history.dto.response.CustomerRegisterHistoryProjection
import vn.vietlife.reportservice.form.entity.PrintReportEntity
import java.util.UUID

interface CustomerRegisterHistoryRepository: JpaRepository<PrintReportEntity, UUID> {

    @Query(
        """      
             SELECT
                site.name AS siteName,
                reg.code AS registerCode,
                p.code AS customerCode,
                p.full_name AS customerName,
                gender_cat.name AS customerGender,
                p.date_of_birth AS customerDob,
                p.phone_number AS customerPhone,
                p.full_address AS customerAddress,
                reg.register_date AS registerDate,
                svc_agg.service_names as serviceNames,
                reason_cat.name AS serviceReason
            FROM hms.register reg
            LEFT JOIN hms.patient p ON p.id = reg.patient_id
            LEFT JOIN system.sys_site site ON site.id = reg.site_id
            LEFT JOIN system.sys_category gender_cat ON gender_cat.id = p.gender
            LEFT JOIN system.sys_category reason_cat ON reason_cat.id = reg.reason
            
            LEFT JOIN LATERAL (
                SELECT STRING_AGG(DISTINCT svc.name, E'\n') AS service_names
                FROM hms.register_service reg_svc
                JOIN system.sys_service svc ON svc.id = reg_svc.service_id
                LEFT JOIN system.sys_service_group ssg ON ssg.id = reg_svc.service_group_id
                LEFT JOIN system.sys_category cate_resource_service_type ON cate_resource_service_type.id = ssg.type_id
                WHERE reg_svc.register_id = reg.id
                  AND cate_resource_service_type.code IN (:#{#searchParam.serviceTypeCodes})
            ) svc_agg ON TRUE
            
            WHERE
                  reg.is_deleted = FALSE
              AND reg.is_active = TRUE
              AND (coalesce(:#{#searchParam.customerCode},null) is null or p.code ILIKE CONCAT('%', lower(:#{#searchParam.customerCode}), '%'))
              AND (coalesce(:#{#searchParam.customerName},null) is null or p.full_name ILIKE CONCAT('%', lower(:#{#searchParam.customerName}), '%'))
              AND (coalesce(:#{#searchParam.customerGender},null) is null or gender_cat.id = :#{#searchParam.customerGender})
              AND (coalesce(:#{#searchParam.customerDob},null) is null or p.date_of_birth = :#{#searchParam.customerDob})
              AND (coalesce(:#{#searchParam.customerPhone},null) is null or p.phone_number ILIKE CONCAT('%', lower(:#{#searchParam.customerPhone}), '%'))
              AND (coalesce(:#{#searchParam.customerAddress},null) is null or reg.address_detail ILIKE CONCAT('%', lower(:#{#searchParam.customerAddress}), '%'))
              AND (coalesce(:#{#searchParam.registerDateStart},null) is null or reg.register_date >= :#{#searchParam.registerDateStart})
              AND (coalesce(:#{#searchParam.registerDateEnd},null) is null or reg.register_date <= :#{#searchParam.registerDateEnd})
              AND EXISTS (
                  SELECT 1
                  FROM hms.register_service rs
                  LEFT JOIN system.sys_service_group ssg ON ssg.id = rs.service_group_id
                  LEFT JOIN system.sys_category cate_resource_service_type ON cate_resource_service_type.id = ssg.type_id
                  WHERE rs.register_id = reg.id
                  AND cate_resource_service_type.code IN (:#{#searchParam.serviceTypeCodes})
              )
            ORDER BY reg.register_date DESC
        """,
        nativeQuery = true
    )
    fun customerRegisterHistorySearch(
        searchParam: CustomerRegisterHistorySearchRequest,
        pageable: Pageable
    ): Page<CustomerRegisterHistoryProjection>
}