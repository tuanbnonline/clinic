package vn.vietlife.paymentservice.business.payment.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.paymentservice.business.payment.dto.response.FeeDetailResponse
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeDetail
import java.util.*

@Repository
interface FeeDetailRepository : JpaRepository<HmsFeeDetail, UUID> {

    @Query(
        """
SELECT hfd.id                   AS feeDetailId,
       hfd.fee_id               AS feeId,
       sc.name                  AS serviceName,
       sc.id                    AS serviceId,
       hrs.price * hrs.quantity AS intoMoney
FROM hms.hms_fee_detail hfd

LEFT JOIN hms.his_register_service hrs ON hfd.fee_item_id = hrs.id
LEFT JOIN system.sys_category sc ON hrs.service_id = sc.id
WHERE hfd.is_deleted = FALSE
  AND hfd.is_active = TRUE
  AND hfd.fee_id = :feeId;
    """, nativeQuery = true
    )
    fun findByFeeId(feeId: UUID): List<FeeDetailResponse>
}