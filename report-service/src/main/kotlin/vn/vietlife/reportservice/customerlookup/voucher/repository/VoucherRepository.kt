package vn.vietlife.reportservice.customerlookup.voucher.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import vn.vietlife.reportservice.customerlookup.voucher.dto.request.VoucherSearchRequest
import vn.vietlife.reportservice.customerlookup.voucher.dto.response.VoucherProjection
import vn.vietlife.reportservice.form.entity.PrintReportEntity
import java.time.LocalDateTime
import java.util.UUID

interface VoucherRepository: JpaRepository<PrintReportEntity, UUID> {

    @Query(
        value = """
            SELECT
                DISTINCT
                vh.serial AS serial,
                v.name AS voucherName,
                vh.date AS usageDate,
                COALESCE(vh.payment, 0) AS usagePayment,
                COALESCE(vh.discount, 0) AS discount,
                COALESCE(vh.total, 0) AS total,
                reg.code AS registerCode
             FROM hms.voucher_history vh
                LEFT JOIN hms.patient p on p.id = vh.patient_id
                LEFT JOIN hms.register reg ON  reg.patient_id = p.id
                LEFT JOIN hms.voucher v ON v.id = vh.voucher_id
                LEFT JOIN system.sys_category gender_cat ON gender_cat.id = p.gender
             WHERE p.is_deleted = FALSE
              AND p.is_active = TRUE
              AND v.is_deleted = FALSE
              AND v.is_active = TRUE
              AND (coalesce(:#{#searchParam.customerCode},null) is null or p.code ILIKE CONCAT('%', lower(:#{#searchParam.customerCode}), '%'))
              AND (coalesce(:#{#searchParam.customerName},null) is null or p.full_name ILIKE CONCAT('%', lower(:#{#searchParam.customerName}), '%'))
              AND (coalesce(:#{#searchParam.customerGender},null) is null or gender_cat.id = :#{#searchParam.customerGender})
              AND (coalesce(:#{#searchParam.customerDob},null) is null or p.date_of_birth = :#{#searchParam.customerDob})
              AND (coalesce(:#{#searchParam.customerPhone},null) is null or p.phone_number ILIKE CONCAT('%', lower(:#{#searchParam.customerPhone}), '%'))
              AND (coalesce(:#{#searchParam.customerAddress},null) is null or reg.address_detail ILIKE CONCAT('%', lower(:#{#searchParam.customerAddress}), '%'))
              AND (coalesce(:#{#searchParam.registerDateStart},null) is null or reg.register_date >= :registerDateStart)
              AND (coalesce(:#{#searchParam.registerDateEnd},null) is null or reg.register_date <= :registerDateEnd)
            ORDER BY vh.date DESC
    """,
        countQuery = """
        SELECT COUNT(DISTINCT vh.id)
         FROM hms.voucher_history vh
            LEFT JOIN hms.patient p on p.id = vh.patient_id
            LEFT JOIN hms.register reg ON  reg.patient_id = p.id
            LEFT JOIN hms.voucher v ON v.id = vh.voucher_id
            LEFT JOIN system.sys_category gender_cat ON gender_cat.id = p.gender
         WHERE p.is_deleted = FALSE
          AND p.is_active = TRUE
          AND v.is_deleted = FALSE
          AND v.is_active = TRUE
          AND (coalesce(:#{#searchParam.customerCode},null) is null or p.code ILIKE CONCAT('%', lower(:#{#searchParam.customerCode}), '%'))
          AND (coalesce(:#{#searchParam.customerName},null) is null or p.full_name ILIKE CONCAT('%', lower(:#{#searchParam.customerName}), '%'))
          AND (coalesce(:#{#searchParam.customerGender},null) is null or gender_cat.id = :#{#searchParam.customerGender})
          AND (coalesce(:#{#searchParam.customerDob},null) is null or p.date_of_birth = :#{#searchParam.customerDob})
          AND (coalesce(:#{#searchParam.customerPhone},null) is null or p.phone_number ILIKE CONCAT('%', lower(:#{#searchParam.customerPhone}), '%'))
          AND (coalesce(:#{#searchParam.customerAddress},null) is null or reg.address_detail ILIKE CONCAT('%', lower(:#{#searchParam.customerAddress}), '%'))
          AND (coalesce(:#{#searchParam.registerDateStart},null) is null or reg.register_date >= :registerDateStart)
          AND (coalesce(:#{#searchParam.registerDateEnd},null) is null or reg.register_date <= :registerDateEnd)
    """,
        nativeQuery = true
    )
    fun voucherSearch(
        @Param("registerDateStart") registerDateStart: LocalDateTime?,
        @Param("registerDateEnd") registerDateEnd: LocalDateTime?,
        searchParam: VoucherSearchRequest,
        pageable: Pageable
    ): Page<VoucherProjection>

}