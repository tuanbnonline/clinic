package vn.vietlife.outpatientservice.business.register.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.core.constant.outpatient.RegisterTypePolicy
import vn.vietlife.outpatientservice.business.register.dto.request.SearchRegisterPoliciesRequest
import vn.vietlife.outpatientservice.business.register.dto.response.*
import vn.vietlife.outpatientservice.business.register.entity.RegisterPolicyEntity
import java.util.*

interface RegisterPolicyRepository : JpaRepository<RegisterPolicyEntity, UUID> {
    fun deleteAllByRegisterId(registerId: UUID)

    @Query(
        """
        select  rp.*,
                case when rp.type_policy = cast(:typePolicyCombo as register_type_policy) then rp.ref_id
                    else null
                end as comboId,
                case when rp.type_policy = cast(:typePolicyVoucher as register_type_policy) then rp.ref_id
                    else null
                end as voucherId,
                case when rp.type_policy = cast(:typePolicyCard as register_type_policy) then rp.ref_id
                    else null
                end as cardId,
                case when rp.type_policy = cast(:typePolicyProgram as register_type_policy) then rp.ref_id
                    else null
                end as promotionId,
                case when rp.type_policy = cast(:typePolicyPrice as register_type_policy) then rp.ref_id
                    else null
                end as pricePolicyId,
                case when rp.type_policy = cast(:typePolicyVoucher as register_type_policy) 
                        or rp.type_policy = cast(:typePolicyCard as register_type_policy) 
                    then rp.ref_value
                    else null
                end as serial
         from hms.register_policy rp
            left join hms.voucher_serial vs on rp.voucher_id = vs.id
            left join hms.membership_serial ms on rp.member_card_id = ms.id
         where rp.register_id = :registerId
    """, nativeQuery = true
    )
    fun findAllByRegisterId(
        registerId: UUID,
        typePolicyCombo: RegisterTypePolicy = RegisterTypePolicy.SERVICE_COMBO,
        typePolicyVoucher: RegisterTypePolicy = RegisterTypePolicy.VOUCHER,
        typePolicyCard: RegisterTypePolicy = RegisterTypePolicy.MEMBERSHIP_CARD,
        typePolicyProgram: RegisterTypePolicy = RegisterTypePolicy.PROMOTION_PROGRAM,
        typePolicyPrice: RegisterTypePolicy = RegisterTypePolicy.PRICE_POLICY,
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


}