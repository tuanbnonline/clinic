package vn.vietlife.reportservice.customerlookup.payment.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import vn.vietlife.reportservice.customerlookup.payment.dto.request.PaymentSearchRequest
import vn.vietlife.reportservice.customerlookup.payment.dto.response.PaymentProjection
import vn.vietlife.reportservice.form.entity.PrintReportEntity
import java.time.LocalDateTime
import java.util.UUID

@Repository("customerLookupPaymentRepository")
interface PaymentRepository: JpaRepository<PrintReportEntity, UUID> {

    @Query(
        value = """
              SELECT
                DISTINCT on (reg.code, rs.id)
                f.created_at,
                reg.code AS registerCode,
                s.name AS serviceName,
                priceType.name as priceTypeName,
                CASE 
                    WHEN fd.is_combo = TRUE THEN 'Có'
                    ELSE 'Không'
                END AS isCombo,
                COALESCE(fd.fee_price_base, 0)        AS feePriceBase,
                COALESCE(fd.quantity, 0)              AS quantity,
                COALESCE(fd.fee_total_revenue, 0)     AS feeTotalRevenue,
                COALESCE(fd.fee_discount, 0)          AS feeDiscount,
                COALESCE(fd.fee_total_amount, 0)      AS feeTotalAmount,
                COALESCE(fd.fee_insurance_amount, 0)  AS feeInsuranceAmount,
                COALESCE(fd.fee_paid, 0)              AS feePaid,
                fd.fee_status AS feeStatus
              FROM hms.fee_detail fd
                LEFT JOIN hms.fee f on f.id = fd.fee_id
                LEFT JOIN hms.patient p on p.id = f.pid
                LEFT JOIN hms.register reg ON  reg.patient_id = p.id
                LEFT JOIN hms.register_service rs ON rs.register_id = reg.id
                LEFT JOIN system.sys_service s ON s.id = rs.service_id
                LEFT JOIN system.sys_category priceType ON priceType.id = fd.fee_item_price_type
                LEFT JOIN system.sys_category gender_cat ON gender_cat.id = p.gender
             WHERE p.is_deleted = FALSE
              AND p.is_active = TRUE
              AND f.is_deleted = FALSE
              AND f.is_active = TRUE
              AND f.is_cancel = FALSE
              AND fd.is_deleted = FALSE
              AND fd.is_active = TRUE
              AND rs.is_deleted = FALSE
              AND rs.is_active = TRUE
              AND rs.service_id is not null
              AND (coalesce(:#{#searchParam.customerCode},null) is null or p.code ILIKE CONCAT('%', lower(:#{#searchParam.customerCode}), '%'))
              AND (coalesce(:#{#searchParam.customerName},null) is null or p.full_name ILIKE CONCAT('%', lower(:#{#searchParam.customerName}), '%'))
              AND (coalesce(:#{#searchParam.customerGender},null) is null or gender_cat.id = :#{#searchParam.customerGender})
              AND (coalesce(:#{#searchParam.customerDob},null) is null or p.date_of_birth = :#{#searchParam.customerDob})
              AND (coalesce(:#{#searchParam.customerPhone},null) is null or p.phone_number ILIKE CONCAT('%', lower(:#{#searchParam.customerPhone}), '%'))
              AND (coalesce(:#{#searchParam.customerAddress},null) is null or reg.address_detail ILIKE CONCAT('%', lower(:#{#searchParam.customerAddress}), '%'))
              AND (coalesce(:#{#searchParam.registerDateStart},null) is null or reg.register_date >= :registerDateStart)
              AND (coalesce(:#{#searchParam.registerDateEnd},null) is null or reg.register_date <= :registerDateEnd)
                ORDER BY
                  reg.code DESC,
                  rs.id,
                  rs.created_at DESC
        """,
        countQuery = """
            SELECT COUNT(*) AS totalRecords
            FROM (
                SELECT DISTINCT on (rs.id)
                    f.created_at,
                    reg.code AS registerCode,
                    s.name AS serviceName,
                    priceType.name AS priceTypeName,
                    fd.is_combo AS isCombo,
                    fd.fee_price_base AS feePriceBase,
                    fd.quantity AS quantity,
                    fd.fee_total_revenue AS feeTotalRevenue,
                    fd.fee_discount AS feeDiscount,
                    fd.fee_total_amount AS feeTotalAmount,
                    fd.fee_insurance_amount AS feeInsuranceAmount,
                    fd.fee_paid AS feePaid,
                    fd.fee_status AS feeStatus
                FROM hms.fee_detail fd
                LEFT JOIN hms.fee f on f.id = fd.fee_id
                LEFT JOIN hms.patient p on p.id = f.pid
                LEFT JOIN hms.register reg ON reg.patient_id = p.id
                LEFT JOIN hms.register_service rs ON rs.register_id = reg.id
                LEFT JOIN system.sys_service s ON s.id = rs.service_id
                LEFT JOIN system.sys_category priceType ON priceType.id = fd.fee_item_price_type
                LEFT JOIN system.sys_category gender_cat ON gender_cat.id = p.gender
                WHERE p.is_deleted = FALSE
                  AND p.is_active = TRUE
                  AND f.is_deleted = FALSE
                  AND f.is_active = TRUE
                  AND f.is_cancel = FALSE
                  AND fd.is_deleted = FALSE
                  AND fd.is_active = TRUE
                  AND rs.is_deleted = FALSE
                  AND rs.is_active = TRUE
                  AND rs.service_id is not null
                  AND (coalesce(:#{#searchParam.customerCode},null) is null or p.code ILIKE CONCAT('%', lower(:#{#searchParam.customerCode}), '%'))
                  AND (coalesce(:#{#searchParam.customerName},null) is null or p.full_name ILIKE CONCAT('%', lower(:#{#searchParam.customerName}), '%'))
                  AND (coalesce(:#{#searchParam.customerGender},null) is null or gender_cat.id = :#{#searchParam.customerGender})
                  AND (coalesce(:#{#searchParam.customerDob},null) is null or p.date_of_birth = :#{#searchParam.customerDob})
                  AND (coalesce(:#{#searchParam.customerPhone},null) is null or p.phone_number ILIKE CONCAT('%', lower(:#{#searchParam.customerPhone}), '%'))
                  AND (coalesce(:#{#searchParam.customerAddress},null) is null or reg.address_detail ILIKE CONCAT('%', lower(:#{#searchParam.customerAddress}), '%'))
                  AND (coalesce(:#{#searchParam.registerDateStart},null) is null or reg.register_date >= :registerDateStart)
                  AND (coalesce(:#{#searchParam.registerDateEnd},null) is null or reg.register_date <= :registerDateEnd)
            ) t
    """,
        nativeQuery = true
    )
    fun paymentSearch(
        @Param("registerDateStart") registerDateStart: LocalDateTime?,
        @Param("registerDateEnd") registerDateEnd: LocalDateTime?,
        searchParam: PaymentSearchRequest,
        pageable: Pageable
    ): Page<PaymentProjection>

}