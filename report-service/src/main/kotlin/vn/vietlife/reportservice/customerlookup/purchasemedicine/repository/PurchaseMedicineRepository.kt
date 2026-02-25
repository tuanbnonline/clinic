package vn.vietlife.reportservice.customerlookup.purchasemedicine.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import vn.vietlife.reportservice.customerlookup.purchasemedicine.dto.request.PurchaseMedicineSearchRequest
import vn.vietlife.reportservice.customerlookup.purchasemedicine.dto.response.PurchaseMedicineProjection
import vn.vietlife.reportservice.form.entity.PrintReportEntity
import java.time.LocalDateTime
import java.util.UUID

interface PurchaseMedicineRepository: JpaRepository<PrintReportEntity, UUID> {

    @Query(
        value = """
            SELECT
                fp.fee_number AS feeNumber,
                sp.name AS pharmaName,
                unit.name AS unitName,
                COALESCE(fpd.quantity, 0) AS quantity,
                COALESCE(fpd.fee_price_base, 0) AS feePriceBase,
                COALESCE(fpd.fee_total_revenue, 0) AS feeTotalRevenue,
                COALESCE(fpd.fee_discount, 0) AS feeDiscount,
                COALESCE(fpd.fee_paid, 0) AS feePaid
             FROM hms.fee_pharma_detail fpd
                LEFT JOIN hms.fee_pharma fp on fp.id = fpd.fee_id
                LEFT JOIN hms.patient p on p.id = fp.pid
                LEFT JOIN hms.register reg ON  reg.patient_id = p.id
                LEFT JOIN system.sys_pharma sp on sp.id = fpd.pharma_id
                LEFT JOIN system.sys_category unit ON unit.id = fpd.unit_id
                LEFT JOIN system.sys_category gender_cat ON gender_cat.id = p.gender
             WHERE fp.is_deleted = FALSE
              AND fp.is_active = TRUE
              AND fpd.is_deleted = FALSE
              AND fpd.is_active = TRUE
              AND p.is_deleted = FALSE
              AND p.is_active = TRUE
              AND (coalesce(:#{#searchParam.customerCode},null) is null or p.code ILIKE CONCAT('%', lower(:#{#searchParam.customerCode}), '%'))
              AND (coalesce(:#{#searchParam.customerName},null) is null or p.full_name ILIKE CONCAT('%', lower(:#{#searchParam.customerName}), '%'))
              AND (coalesce(:#{#searchParam.customerGender},null) is null or gender_cat.id = :#{#searchParam.customerGender})
              AND (coalesce(:#{#searchParam.customerDob},null) is null or p.date_of_birth = :#{#searchParam.customerDob})
              AND (coalesce(:#{#searchParam.customerPhone},null) is null or p.phone_number ILIKE CONCAT('%', lower(:#{#searchParam.customerPhone}), '%'))
              AND (coalesce(:#{#searchParam.customerAddress},null) is null or reg.address_detail ILIKE CONCAT('%', lower(:#{#searchParam.customerAddress}), '%'))
              AND (coalesce(:#{#searchParam.registerDateStart},null) is null or reg.register_date >= :registerDateStart)
              AND (coalesce(:#{#searchParam.registerDateEnd},null) is null or reg.register_date <= :registerDateEnd)
            ORDER BY fp.created_at DESC
    """,
        nativeQuery = true
    )
    fun purchaseMedicineSearch(
        @Param("registerDateStart") registerDateStart: LocalDateTime?,
        @Param("registerDateEnd") registerDateEnd: LocalDateTime?,
        searchParam: PurchaseMedicineSearchRequest,
        pageable: Pageable
    ): Page<PurchaseMedicineProjection>

}