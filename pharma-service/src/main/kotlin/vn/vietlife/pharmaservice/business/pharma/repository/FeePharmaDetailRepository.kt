package vn.vietlife.pharmaservice.business.pharma.repository

import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.pharmaservice.business.pharma.dto.response.FeePharmaDetailResponse
import vn.vietlife.pharmaservice.business.pharma.entity.FeePharmaDetail
import java.util.*

interface FeePharmaDetailRepository : JpaRepository<FeePharmaDetail, UUID> {
    fun deleteAllByFeeId(feeId: UUID)

    @Query(
        """
SELECT fpd.id                   AS feeDetailId,
       fpd.fee_id               AS feeId,
       sp.name                  AS serviceName,
       sp.code                  AS serviceCode,
       fpd.pharma_id            AS serviceId,
       fpd.fee_price_base * fpd.quantity AS intoMoney,
       fpd.quantity             AS quantity,
       fpd.fee_price_base       AS price,
       sc.name                  AS unit
FROM hms.fee_pharma_detail fpd
LEFT JOIN system.sys_pharma sp ON fpd.pharma_id = sp.id
LEFT JOIN system.sys_category sc ON fpd.unit_id = sc.id
WHERE fpd.is_deleted = FALSE
  AND fpd.is_active = TRUE
  AND fpd.fee_id IN (:lstFeeId)
    """,
        nativeQuery = true
    )
    fun findAllByStatusAndFeeIdsIn(
        lstFeeId: List<UUID>, pageable: Pageable
    ): List<FeePharmaDetailResponse>
}