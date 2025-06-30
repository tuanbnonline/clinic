package vn.vietlife.paymentservice.business.payment.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.paymentservice.business.payment.dto.response.FeeDiscountResponseDTO
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeDiscountDetail

@Repository
interface FeeDiscountDetailRepository : JpaRepository<HmsFeeDiscountDetail, Long> {

    @Query(
        """
        SELECT fdd.id              AS patientDiscountDetailId,
                fd.discount_reason AS discountReason,
                fd.discount_ref_no AS discountRefNo,
                fd.discount_method AS discountMethod,
                fd.discount_total  AS discountTotal,
                fd.discount_type   AS discountType,
                fdd.cost_before    AS costBefore,
                fd.description     AS description,
                fd.employee_id     AS employeeId,
                fd.fee_return_time AS feeReturnTime
        FROM hms.hms_fee_discount fd
        LEFT JOIN
                hms.hms_fee_discount_detail fdd ON fd.id = fdd.discount_id
        WHERE fd.register_id = :registerId
    """, nativeQuery = true
    )
    fun getLstFeeDiscountByRegisterId(registerId: Long, pageable: Pageable): Page<FeeDiscountResponseDTO>
}