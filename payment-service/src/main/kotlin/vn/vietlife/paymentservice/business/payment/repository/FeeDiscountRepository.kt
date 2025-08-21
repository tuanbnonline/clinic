package vn.vietlife.paymentservice.business.payment.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.paymentservice.business.payment.dto.request.DiscountSearchModel
import vn.vietlife.paymentservice.business.payment.dto.response.FeeDiscountRes
import vn.vietlife.paymentservice.business.payment.dto.response.FeeDiscountResponseDTO
import vn.vietlife.paymentservice.business.payment.dto.response.FeeDiscountSearchDataModel
import vn.vietlife.paymentservice.business.payment.dto.response.RegisterPolicyResponse
import vn.vietlife.paymentservice.business.payment.dto.response.RegisterServiceDTO
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeDiscount
import java.math.BigDecimal
import java.util.*

@Repository
interface FeeDiscountRepository : JpaRepository<HmsFeeDiscount, UUID> {

    @Query(
        """
        SELECT hrs.id                      as registerServiceId,
            ss.name                        as serviceName,
            sc.name                        as priceType,
            hrs.is_combo                   as isCombo,
            hrs.price                      as price,
            hrs.quantity                   as quantity,
            hrs.price * hrs.quantity       as intoMoney,
            0                              AS discount,
            0                              AS discountAmount,
            (hrs.price * hrs.quantity) - 0 AS realRevenue,
            hrs.reg_num                    AS regNum,
            hrs.patient_id                 AS patientId,
            hrs.register_id                AS registerId,
            hrs.exam_id                    AS examId,
            hrs.register_order_number            AS serviceDocNum,
            hrs.service_type_id            AS serviceTypeId,
            hrs.service_id                 AS serviceId,
            hrs.type_price_id              AS typePriceId,
            hrs.price_id                   AS priceId,
            hrs.cost                       AS cost,
            hrs.is_pay_before              AS payBefore,
            hrs.is_combo                   AS combo,
            hrs.combo_id                   AS comboId,
            hrs.combo_price                AS comboPrice,
            hrs.is_cancel                  AS cancel,
            hrs.is_vn_ins                  AS vnIns,
            hrs.vn_ins_rate                AS vnInsRate,
            hrs.vn_ins_pay                 AS vnInsPay,
            hrs.pay                        AS pay,
            hrs.dept_order                 AS deptOrder,
            hrs.user_order                 AS userOrder,
            hrs.area_id                    AS areaId,
            hrs.dept_service               AS deptService,
            hrs.user_service               AS userService,
            hrs.fee_id                     AS feeId

        FROM hms.register_service hrs
        LEFT JOIN
            hms.register hr ON hrs.register_id = hr.id
        LEFT JOIN
            hms.patient hp ON hrs.patient_id = hp.id
        LEFT JOIN
            system.sys_service ss ON hrs.service_id = ss.id
        LEFT JOIN
            system.sys_category sc ON hrs.type_price_id = sc.id
        WHERE hrs.register_id = :registerId
            AND hp.is_deleted = false
            AND hp.is_active = true
            AND hrs.is_active = true
            AND hrs.is_deleted = false
    """, nativeQuery = true
    )
    fun getLstRegisterServiceByRegisterId(registerId: UUID): List<RegisterServiceDTO>

    @Query(
        """
        SELECT hrp.id             AS id,
       hrp.register_id    AS registerId,
       hrp.combo_id       AS comboId,
       hrp.voucher_id     AS voucherSerialId,
       hrp.promotion_id   AS promotionId,
       hrp.member_card_id AS memberCardId,
       vs.serial          AS voucherSerial

FROM hms.register_policy hrp
          LEFT JOIN
     hms.voucher_serial vs ON hrp.voucher_id = vs.id AND vs.used = FALSE
WHERE hrp.register_id = :registerId
    """, nativeQuery = true
    )
    fun getLstRegisterPolicyByRegisterId(registerId: UUID): List<RegisterPolicyResponse>

    @Query(
        value = """
       SELECT fd.id              AS discountId,
       hp.full_name       AS customerName,
       fd.description     AS description,
       fd.discount_total  AS discountTotal,
       fd.discount_reason AS discountReason,
       sc.name            AS discountReasonName,
       fd.discount_type   AS discountType,
       se.full_name       AS employee

FROM hms.fee_discount fd
         LEFT JOIN hms.patient hp ON fd.patient_id = hp.id
         LEFT JOIN hms.register hr ON fd.register_id = hr.id
         LEFT JOIN
     system.sys_category sc ON fd.discount_reason = sc.id
         LEFT JOIN
     system.sys_user su ON fd.employee_id = su.id
         LEFT JOIN
     system.sys_employee se ON su.employee_id = se.id
WHERE fd.is_active = TRUE
  AND fd.is_deleted = FALSE
  AND hp.is_deleted = FALSE
    AND
(COALESCE(:#{#searchModel.discountNo}, NULL) IS NULL OR LOWER(UNACCENT(fd.discount_no)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#searchModel.discountNo}, '%')))
    AND
(COALESCE(:#{#searchModel.discountFromDate}, NULL) IS NULL OR fd.created_at >= TO_TIMESTAMP(:#{#searchModel.discountFromDate}, 'YYYY-MM-DD HH24:MI:SS'))
AND
(COALESCE(:#{#searchModel.discountToDate}, NULL) IS NULL OR fd.created_at <= TO_TIMESTAMP(:#{#searchModel.discountToDate}, 'YYYY-MM-DD HH24:MI:SS'))
  AND
(COALESCE(:#{#searchModel.customerCode}, NULL) IS NULL OR LOWER(UNACCENT(hp.code)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#searchModel.customerCode}, '%')))
AND
(COALESCE(:#{#searchModel.customerName}, NULL) IS NULL OR LOWER(UNACCENT(hp.full_name)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#searchModel.customerName}, '%')))
AND (COALESCE(:#{#searchModel.discountType}, NULL) IS NULL OR fd.discount_type = :#{#searchModel.discountType}) 
AND (COALESCE(:#{#searchModel.requestType}, NULL) IS NULL OR hr.request_type = :#{#searchModel.requestType}) 
ORDER BY fd.fee_discount_time DESC;
    """,
        nativeQuery = true
    )
    fun search(searchModel: DiscountSearchModel?, pageable: Pageable): Page<FeeDiscountSearchDataModel>

    @Query(
        value = """
       SELECT
    SUM(price * quantity)
FROM
    hms.register_service
WHERE
    register_id = :registerId
    AND patient_id = :patientId
    AND is_deleted = FALSE
    """,
        nativeQuery = true
    )
    fun getTotalAmountByRegisterIdAndPatientId(registerId: UUID?, patientId: UUID?): BigDecimal

    @Query(
        """
        SELECT fd.discount_no                  AS discountNo,
       fd.discount_reason              AS discountReason,
       fd.discount_ref_no              AS discountRefNo,
       fd.discount_method              AS discountMethod,
       fd.discount_total               AS discountTotal,
       fd.discount_type                AS discountType,
       fd.description                  AS description,
       se.full_name                    AS employee,
       fd.fee_discount_time            AS feeDiscountTime,
       fd.id                           AS discountId,
       (SELECT array_agg(hdd.discount_item)
        FROM hms.hms_fee_discount_detail hdd
        WHERE hdd.discount_id = fd.id) AS lstDiscountItem
FROM hms.hms_fee_discount fd
         LEFT JOIN
     system.sys_user su ON fd.employee_id = su.id
         LEFT JOIN
     system.sys_employee se ON su.employee_id = se.id
WHERE fd.register_id = :registerId
  AND (:isPayment = TRUE OR fd.pay_id IS NULL)
  AND fd.discount_type = 2
  AND fd.is_active = TRUE
  AND fd.is_deleted = FALSE
    """, nativeQuery = true
    )
    fun getLstFeeDiscountByRegisterId(
        registerId: UUID,
        isPayment: Boolean,
        pageable: Pageable
    ): Page<FeeDiscountResponseDTO>

    @Query(
        """
        SELECT  fd.discount_no     AS discountNo,
                fd.discount_reason AS discountReason,
                fd.discount_ref    AS discountRef,
                fd.discount_ref_no AS discountRefNo,
                sc.code            AS discountReasonCode
        FROM hms.fee_discount fd
        LEFT JOIN
     system.sys_category sc ON fd.discount_reason = sc.id 
        WHERE fd.id = :discountId
    """, nativeQuery = true
    )
    fun getDiscountRefByDiscountId(discountId: UUID): FeeDiscountRes

    @Query(
        """
        SELECT  fd.discount_no     AS discountNo,
                fd.discount_reason AS discountReason,
                fd.discount_ref    AS discountRef,
                fd.discount_ref_no AS discountRefNo
        FROM hms.fee_discount fd
        WHERE fd.id = :discountId
    """, nativeQuery = true
    )
    fun getDetailDiscountItem(discountId: UUID): FeeDiscountRes
}