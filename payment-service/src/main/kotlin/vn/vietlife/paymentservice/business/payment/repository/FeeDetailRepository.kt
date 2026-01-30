package vn.vietlife.paymentservice.business.payment.repository

import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import vn.vietlife.paymentservice.business.payment.dto.response.FeeDetailResponse
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeDetail
import java.util.*

@Repository
interface FeeDetailRepository : JpaRepository<HmsFeeDetail, UUID> {

    @Query(
        """
SELECT hfd.id                   AS feeDetailId,
       hfd.fee_id               AS feeId,
       ss.name                  AS serviceName,
       ss.id                    AS serviceId,
       hrs.price * hrs.quantity AS intoMoney,
       hfd.fee_total_amount     AS feeTotalAmount,
       hfd.fee_item_id          AS feeItemId,
       hrs.quantity             AS quantity,
       hrs.price                AS price
FROM hms.fee_detail hfd

INNER JOIN hms.register_service hrs ON hfd.fee_item_id = hrs.id
LEFT JOIN system.sys_service ss ON hrs.service_id = ss.id
WHERE hfd.is_deleted = FALSE
  AND hfd.is_active = TRUE
  AND hfd.fee_id = :feeId
  AND (
       coalesce(:#{#status}, null) IS NULL
       OR hrs.status = cast(:#{#status?.name} AS hms.register_service_status)
    )

    """, nativeQuery = true
    )
    fun findAllByFeeId(feeId: UUID, status: RegisterServiceStatus?): List<FeeDetailResponse>

    @Query(
        """
SELECT hfd.id                   AS feeDetailId,
       hfd.fee_id               AS feeId,
       ss.name                  AS serviceName,
       ss.id                    AS serviceId,
       hrs.price * hrs.quantity AS intoMoney,
       hfd.fee_item_id          AS feeItemId,
       hrs.quantity             AS quantity,
       hrs.price                AS price
FROM hms.fee_detail hfd
INNER JOIN hms.register_service hrs ON hfd.fee_item_id = hrs.id
LEFT JOIN system.sys_service ss ON hrs.service_id = ss.id
WHERE hfd.is_deleted = FALSE
  AND hfd.is_active = TRUE
  AND hfd.fee_id IN (:lstFeeId)
  AND (
       coalesce(:#{#status}, null) IS NULL
       OR hrs.status = cast(:#{#status?.name} AS hms.register_service_status)
  )
    """,
        nativeQuery = true
    )
    fun findAllByStatusAndFeeIdsIn(
        lstFeeId: List<UUID>, status: RegisterServiceStatus?, pageable: Pageable
    ): List<FeeDetailResponse>

    fun findAllByIdIn(lstFeeDetailId: List<UUID>): List<HmsFeeDetail>

    @Query(
        """
        SELECT fd.*
        FROM hms.fee_detail fd
        JOIN hms.fee_cancel_detail fcd
            ON fd.fee_item_id = fcd.cancel_item
        WHERE fcd.cancel_item = :registerServiceId
        ORDER BY fd.created_at DESC
        LIMIT 1
    """,
        nativeQuery = true
    )
    fun getServiceCancelRecently(registerServiceId: UUID): HmsFeeDetail?

}