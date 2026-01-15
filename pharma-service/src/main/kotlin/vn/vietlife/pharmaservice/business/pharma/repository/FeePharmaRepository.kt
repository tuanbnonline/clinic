package vn.vietlife.pharmaservice.business.pharma.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.pharmaservice.business.pharma.dto.request.FeePharmaSearchModel
import vn.vietlife.pharmaservice.business.pharma.dto.response.FeePharmaResponse
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.FeePharmaProjection
import vn.vietlife.pharmaservice.business.pharma.entity.FeePharma
import java.time.LocalDate
import java.util.*

interface FeePharmaRepository : JpaRepository<FeePharma, UUID> {

    @Query(
        """
        select fp.*
        from hms.fee_pharma fp
        where fp.is_active = TRUE
            AND fp.is_deleted = FALSE
            AND fp.is_cancel = FALSE
            AND (
                  CAST(:#{#search?.feeNumber} AS TEXT) IS NULL
                  OR fp.fee_number ILIKE CONCAT('%', CAST(:#{#search?.feeNumber} AS TEXT), '%')
            )
    """, nativeQuery = true
    )
    fun search(search: FeePharmaSearchModel, pageable: Pageable): Page<FeePharmaProjection>

    @Query(
        """
    SELECT f.id AS feeId,
    f.fee_number AS feeNumber,
    f.fee_payment_total AS feePaymentTotal,
    f.fee_discount AS feeDiscount,
    r.code AS registerCode,
    p.full_name AS patientName
FROM hms.fee_pharma f
LEFT JOIN hms.register r ON f.register_id = r.id
LEFT JOIN hms.patient p ON f.pid = p.id
WHERE f.is_active = TRUE
  AND f.is_deleted = false
  AND (f.fee_status is null or f.fee_status = :feeStatus)
  AND f.fee_date = :feeDate
  AND f.site_id = :siteId
    """, nativeQuery = true
    )
    fun getAllFeeCompleteByFeeStatusAndFeeDate(
        feeStatus: Int?,
        feeDate: LocalDate?,
        siteId: UUID?
    ): List<FeePharmaResponse>

    fun findAllByIdIn(ids: MutableCollection<UUID>): MutableList<FeePharma>
}