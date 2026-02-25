package vn.vietlife.reportservice.customerlookup.customercard.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import vn.vietlife.reportservice.customerlookup.customercard.dto.request.CustomerCardSearchRequest
import vn.vietlife.reportservice.customerlookup.customercard.dto.response.CustomerCardProjection
import vn.vietlife.reportservice.form.entity.PrintReportEntity
import java.time.LocalDateTime
import java.util.UUID

interface CustomerCardRepository: JpaRepository<PrintReportEntity, UUID> {

    @Query(
        value = """
           SELECT
                DISTINCT
                mh.serial AS serial,
                mc.name AS cardName,
                reg.code AS registerCode,
                COALESCE(mh.payment, 0) AS payment,
                COALESCE(mh.discount, 0) AS discount,
                mh.date AS usageDate
             FROM hms.membership_history mh
                LEFT JOIN hms.patient p on p.id = mh.patient_id
                LEFT JOIN hms.register reg ON reg.patient_id = p.id
                LEFT JOIN hms.membership_card mc ON mc.id = mh.membership_card_id
                LEFT JOIN system.sys_category gender_cat ON gender_cat.id = p.gender
             WHERE p.is_deleted = FALSE
              AND p.is_active = TRUE
              AND mc.is_active = FALSE
              AND mc.is_active = TRUE
              AND (coalesce(:#{#searchParam.customerCode},null) is null or p.code ILIKE CONCAT('%', lower(:#{#searchParam.customerCode}), '%'))
              AND (coalesce(:#{#searchParam.customerName},null) is null or p.full_name ILIKE CONCAT('%', lower(:#{#searchParam.customerName}), '%'))
              AND (coalesce(:#{#searchParam.customerGender},null) is null or gender_cat.id = :#{#searchParam.customerGender})
              AND (coalesce(:#{#searchParam.customerDob},null) is null or p.date_of_birth = :#{#searchParam.customerDob})
              AND (coalesce(:#{#searchParam.customerPhone},null) is null or p.phone_number ILIKE CONCAT('%', lower(:#{#searchParam.customerPhone}), '%'))
              AND (coalesce(:#{#searchParam.customerAddress},null) is null or reg.address_detail ILIKE CONCAT('%', lower(:#{#searchParam.customerAddress}), '%'))
              AND (coalesce(:#{#searchParam.registerDateStart},null) is null or reg.register_date >= :registerDateStart)
              AND (coalesce(:#{#searchParam.registerDateEnd},null) is null or reg.register_date <= :registerDateEnd)
            ORDER BY mh.date DESC
    """,
        countQuery = """
        SELECT COUNT(DISTINCT mh.id)
         FROM hms.membership_history mh
            LEFT JOIN hms.patient p on p.id = mh.patient_id
            LEFT JOIN hms.register reg ON reg.patient_id = p.id
            LEFT JOIN hms.membership_card mc ON mc.id = mh.membership_card_id
            LEFT JOIN system.sys_category gender_cat ON gender_cat.id = p.gender
         WHERE p.is_deleted = FALSE
          AND p.is_active = TRUE
          AND mc.is_active = FALSE
          AND mc.is_active = TRUE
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
    fun customerCardSearch(
        @Param("registerDateStart") registerDateStart: LocalDateTime?,
        @Param("registerDateEnd") registerDateEnd: LocalDateTime?,
        searchParam: CustomerCardSearchRequest,
        pageable: Pageable
    ): Page<CustomerCardProjection>

}