package vn.vietlife.paymentservice.business.payment.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.paymentservice.business.payment.dto.request.paymenttransaction.PaymentTransactionSearchModel
import vn.vietlife.paymentservice.business.payment.dto.response.PaymentTransactionProjection
import vn.vietlife.paymentservice.business.payment.entity.PaymentTransaction
import java.util.*

interface PaymentTransactionRepository : JpaRepository<PaymentTransaction, UUID> {
    fun findByCode(code: String): Optional<PaymentTransaction>
    fun findByStockDocumentIdOrderByCreatedAtDesc(stockDocumentId: UUID): PaymentTransaction?


    @Query(
        """
        SELECT pt.id                          AS paymentTransactionId,
        hr.id                                 AS registerId,
       hr.code                                AS registerCode,
       hp.id                                  AS patientId,
       hp.full_name                           AS patientName,
       pt.code                                AS paymentTransactionCode,
       to_char(pt.time, 'DD-MM-YYYY HH24:MI') AS paymentTransactionTime,
       pt.status                              AS status

FROM hms.payment_transaction pt
         LEFT JOIN hms.register hr ON pt.register_id = hr.id AND hr.is_deleted = FALSE AND hr.is_active = TRUE
         LEFT JOIN hms.patient hp ON hr.patient_id = hp.id AND hp.is_deleted = FALSE AND hp.is_active = TRUE
WHERE 
   (coalesce(:#{#searchModel.status}, null) is null or pt.status = cast(:#{#searchModel.status?.name} as hms.payment_transaction_status ))
    AND (coalesce(:#{#searchModel.type}, null) is null or pt.type = cast(:#{#searchModel.type?.name} as hms.payment_transaction_type ))
    AND (coalesce(:#{#searchModel.registerCode},null) is null or
       lower(hr.code) like concat('%', lower(:#{#searchModel.registerCode}), '%'))
    AND (coalesce(:#{#searchModel.patientName},null) is null or
       lower(hp.full_name) like concat('%', lower(:#{#searchModel.patientName}), '%'))
    AND (
            coalesce(:#{#searchModel.fromDateTime}, null) IS NULL
            OR pt.time >= TO_TIMESTAMP(:#{#searchModel.fromDateTime}, 'YYYY-MM-DD')  
            )
            AND (
            coalesce(:#{#searchModel.toDateTime}, null) IS NULL
            OR pt.time < TO_TIMESTAMP(:#{#searchModel.toDateTime}, 'YYYY-MM-DD') + interval '1 day'
            )
    ORDER BY pt.time DESC
    """, nativeQuery = true
    )
    fun findAllByTypeAndStatus(
        searchModel: PaymentTransactionSearchModel,
        pageable: Pageable
    ): Page<PaymentTransactionProjection>
}