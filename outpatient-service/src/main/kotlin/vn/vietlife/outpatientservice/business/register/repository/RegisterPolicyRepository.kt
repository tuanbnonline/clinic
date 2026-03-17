package vn.vietlife.outpatientservice.business.register.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.core.constant.customer.CustomerPaymentStatus
import vn.vietlife.core.constant.outpatient.RegisterTypePolicy
import vn.vietlife.outpatientservice.business.register.dto.request.SearchRegisterPoliciesRequest
import vn.vietlife.outpatientservice.business.register.dto.response.*
import vn.vietlife.outpatientservice.business.register.entity.RegisterPolicyEntity
import java.util.*

interface RegisterPolicyRepository : JpaRepository<RegisterPolicyEntity, UUID> {
    fun deleteAllByRegisterId(registerId: UUID)

    @Query(
        """
        select  
                case when rp.type_policy = cast(:typePolicyCombo as hms.register_type_policy) then rp.ref_id
                    else null
                end as comboId,
                case when rp.type_policy = cast(:typePolicyVoucher as hms.register_type_policy) then rp.ref_id
                    else null
                end as voucherId,
                case when rp.type_policy = cast(:typePolicyCard as hms.register_type_policy) then rp.ref_id
                    else null
                end as memberCardId,
                case when rp.type_policy = cast(:typePolicyProgram as hms.register_type_policy) then rp.ref_id
                    else null
                end as promotionId,
                case when rp.type_policy = cast(:typePolicyPrice as hms.register_type_policy) then rp.ref_id
                    else null
                end as pricePolicyId,
                case when rp.type_policy = cast(:typePolicyVoucher as hms.register_type_policy) 
                        then vs.serial
                    when rp.type_policy = cast(:typePolicyCard as hms.register_type_policy) 
                    then ms.serial
                    else null
                end as refValue
         from hms.register_policy rp
            left join hms.voucher_serial vs on rp.ref_id = vs.id
            left join hms.membership_serial ms on rp.ref_id = ms.id
         where rp.register_id = :registerId
    """, nativeQuery = true
    )
    fun findAllByRegisterId(
        registerId: UUID,
        typePolicyCombo: String = RegisterTypePolicy.SERVICE_COMBO.name,
        typePolicyVoucher: String = RegisterTypePolicy.VOUCHER.name,
        typePolicyCard: String = RegisterTypePolicy.MEMBERSHIP_CARD.name,
        typePolicyProgram: String = RegisterTypePolicy.PROMOTION_PROGRAM.name,
        typePolicyPrice: String = RegisterTypePolicy.PRICE_POLICY.name,
    ): MutableList<RegisterPolicyProjection>

    @Query(
        """
        select 
            vs.id as id,
            v.type as type,
            voucherType.name as typeName,
            v.code as code,
            v.name as name,
            vs.serial as serial,
            v.discount_percent as discountPercent,
            vs.valid_from as validFrom,
            vs.valid_to as validTo,
            vs.used as used
        from hms.register_policy rp
            left join hms.voucher_serial vs on rp.voucher_id = vs.id
            left join hms.voucher v on vs.voucher_id = v.id
            left join system.sys_category voucherType on v.type = voucherType.id and voucherType.is_active = true and voucherType.is_deleted = false
        where rp.register_id = :#{#searchModel.registerId} and rp.voucher_id is not null
    """, nativeQuery = true
    )
    fun searchVoucherDetail(searchModel: SearchRegisterPoliciesRequest): MutableList<VoucherRegisterPolicyProjection>

    @Query(
        """
        select rp.*,cardType.name as typeName,
            cs.issue_date as issueDate,
            cs.expire_date as expireDate
        from hms.register_policy rp
            left join hms.membership_serial cs on rp.member_card_id = cs.id
            left join hms.membership_card c on cs.card_type_id = c.id
            left join system.sys_category cardType on c.type = cardType.id and cardType.is_active = true and cardType.is_deleted = false
        where rp.register_id = :#{#searchModel.registerId} and rp.member_card_id is not null
    """, nativeQuery = true
    )
    fun searchMembershipDetail(searchModel: SearchRegisterPoliciesRequest): MutableList<MembershipRegisterPolicyProjection>

    @Query(
        """
        select rp.*,pp.name as name,
        promitionType.name as typeName,
        pp.expire_date as expireDate,
        pp.effective_date as effectiveDate
        from register_policy rp
            left join promotion_program pp on rp.promotion_id = pp.id and pp.is_deleted = false and pp.is_active = true
            left join system.sys_category promitionType on pp.type_id = promitionType.id and promitionType.is_active = true and promitionType.is_deleted = false
        where rp.register_id = :#{#searchModel.registerId} and rp.promotion_id is not null
    """, nativeQuery = true
    )
    fun searchPromotionDetail(searchModel: SearchRegisterPoliciesRequest): MutableList<PromotionRegisterPolicyProjection>

    @Query(
        """
        select rp.*,pp.name as name,
        pp.expire_date as expireDate,
        pp.effective_date as effectiveDate
        from register_policy rp
            left join price_policy pp on rp.price_policy_id = pp.id and pp.is_active = true and pp.is_deleted = false
            
        where rp.register_id = :#{#searchModel.registerId} and rp.price_policy_id is not null
    """, nativeQuery = true
    )
    fun searchPricePoliciesDetail(searchModel: SearchRegisterPoliciesRequest): MutableList<PricePolicyRegisterPolicyProjection>

    @Query(
        """
        SELECT rp.*
FROM hms.register_policy rp
         INNER JOIN hms.service_combo_customer scc ON rp.ref_id = scc.id
WHERE rp.register_id = :registerId
  AND scc.customer_id = :patientId
  AND (COALESCE(:typePolicy, NULL) IS NULL
    OR rp.type_policy = cast(:typePolicy as hms.register_type_policy))
  AND scc.active_time <= CURRENT_TIMESTAMP
  AND scc.expire_time >= CURRENT_TIMESTAMP
  AND scc.payment_status = cast(:#{#paymentStatus.name} as hms.customer_payment_status)
  AND (COALESCE(:siteId, NULL) IS NULL
    OR scc.site_id = :siteId)
    """, nativeQuery = true
    )
    fun findAllByRegisterIdAndTypePolicy(
        patientId: UUID?,
        registerId: UUID?,
        typePolicy: String?,
        siteId: UUID?,
        paymentStatus: CustomerPaymentStatus = CustomerPaymentStatus.PAID
    ): List<RegisterPolicyEntity>

    @Query(
        """
        select  
                case when rp.type_policy = cast(:typePolicyCombo as hms.register_type_policy) then rp.ref_id
                    else null
                end as comboId,
                case when rp.type_policy = cast(:typePolicyVoucher as hms.register_type_policy) then rp.ref_id
                    else null
                end as voucherId,
                case when rp.type_policy = cast(:typePolicyCard as hms.register_type_policy) then rp.ref_id
                    else null
                end as memberCardId,
                case when rp.type_policy = cast(:typePolicyProgram as hms.register_type_policy) then rp.ref_id
                    else null
                end as promotionId,
                case when rp.type_policy = cast(:typePolicyPrice as hms.register_type_policy) then rp.ref_id
                    else null
                end as pricePolicyId,
                case when rp.type_policy = cast(:typePolicyVoucher as hms.register_type_policy) 
                        then vs.serial
                    when rp.type_policy = cast(:typePolicyCard as hms.register_type_policy) 
                    then ms.serial
                    else null
                end as refValue
         from hms.register_policy rp
            left join hms.voucher_serial vs on rp.ref_id = vs.id
            left join hms.membership_serial ms on rp.ref_id = ms.id
         where rp.appointment_id = :appointmentId
    """, nativeQuery = true
    )
    fun findAllByAppointmentId(
        appointmentId: UUID,
        typePolicyCombo: String = RegisterTypePolicy.SERVICE_COMBO.name,
        typePolicyVoucher: String = RegisterTypePolicy.VOUCHER.name,
        typePolicyCard: String = RegisterTypePolicy.MEMBERSHIP_CARD.name,
        typePolicyProgram: String = RegisterTypePolicy.PROMOTION_PROGRAM.name,
        typePolicyPrice: String = RegisterTypePolicy.PRICE_POLICY.name,
    ): MutableList<RegisterPolicyProjection>

    fun deleteAllByAppointmentId(appointmentId: UUID)

    @Query("""
        SELECT 
            ps.id AS id,
            ps.program_id AS programId,
            ps.service_group_id AS serviceGroupId,
            ps.service_id AS serviceId,
            ps.discount_rate AS discountRate,
            ps.discount_value AS discountValue,
            pg.code AS programCode
        FROM hms.register_policy rp
                 JOIN hms.promotion_program pg ON rp.ref_id = pg.id
                 JOIN hms.promotion_service ps ON pg.id = ps.program_id
        WHERE rp.register_id = :registerId
          AND rp.type_policy = cast(:typePolicy as hms.register_type_policy)
    """, nativeQuery = true)
    fun registerPromotionServices(registerId: UUID, typePolicy: String): List<RegisterPromotionService>

    @Query("""
        SELECT 
            pdt.id AS id,
            pdt.promotion_id AS promotionId,
            pdt.service_group_id AS serviceGroupId,
            pdt.from_item_index AS fromItemIndex,
            pdt.to_item_index AS toItemIndex,
            pdt.discount_percent AS discountPercent,
            pg.code AS programCode
        FROM hms.register_policy rp
                 JOIN hms.promotion_program pg ON rp.ref_id = pg.id
                 JOIN hms.promotion_discount_tier pdt ON pg.id = pdt.promotion_id
        WHERE rp.register_id = :registerId
          AND rp.type_policy = cast(:typePolicy as hms.register_type_policy)
    """, nativeQuery = true)
    fun registerPromotionTiers(registerId: UUID, typePolicy: String): List<RegisterPromotionTier>

}