package vn.vietlife.outpatientservice.business.register.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.outpatientservice.business.register.dto.request.SearchRegisterPoliciesRequest
import vn.vietlife.outpatientservice.business.register.dto.response.*
import vn.vietlife.outpatientservice.business.register.entity.RegisterPolicyEntity

interface RegisterPolicyRepository : JpaRepository<RegisterPolicyEntity, Long> {
    fun deleteAllByRegisterId(registerId: Long)

    @Query(
        """
        select rp.*,case when rp.voucher_id is not null then vs.serial 
                        when rp.member_card_id is not null then ms.serial
                        else null
                    end as serial
         from hms_register_policy rp
            left join voucher_serial vs on rp.voucher_id = vs.id
            left join membership_serial ms on rp.member_card_id = ms.id
         where rp.register_id = :registerId
    """, nativeQuery = true
    )
    fun findAllByRegisterId(registerId: Long): MutableList<RegisterPolicyProjection>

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
        from hms_register_policy rp
            left join voucher_serial vs on rp.voucher_id = vs.serial
            left join voucher v on vs.voucher_id = v.id
            left join system.sys_category voucherType on v.type = voucherType.id and voucherType.is_active = true and voucherType.is_deleted = false
        where rp.register_id = :#{#searchModel.registerId} and rp.voucher_id is not null
    """, nativeQuery = true
    )
    fun searchVoucherDetail(searchModel: SearchRegisterPoliciesRequest): MutableList<VoucherRegisterPolicyProjection>

    @Query(
        """
        select rp.*
        from hms_register_policy rp
        where rp.register_id = :#{#searchModel.registerId}
    """, nativeQuery = true
    )
    fun searchMembershipDetail(searchModel: SearchRegisterPoliciesRequest): MutableList<MembershipRegisterPolicyProjection>

    @Query(
        """
        select rp.*
        from hms_register_policy rp
        where rp.register_id = :#{#searchModel.registerId}
    """, nativeQuery = true
    )
    fun searchPromotionDetail(searchModel: SearchRegisterPoliciesRequest): MutableList<PromotionRegisterPolicyProjection>

    @Query(
        """
        select rp.*
        from hms_register_policy rp
        where rp.register_id = :#{#searchModel.registerId}
    """, nativeQuery = true
    )
    fun searchPricePoliciesDetail(searchModel: SearchRegisterPoliciesRequest): MutableList<PricePolicyRegisterPolicyProjection>


}