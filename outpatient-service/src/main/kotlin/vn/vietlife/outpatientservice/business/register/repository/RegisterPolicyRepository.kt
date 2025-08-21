package vn.vietlife.outpatientservice.business.register.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.outpatientservice.business.register.dto.request.SearchRegisterPoliciesRequest
import vn.vietlife.outpatientservice.business.register.dto.response.MembershipRegisterPolicyProjection
import vn.vietlife.outpatientservice.business.register.dto.response.PricePolicyRegisterPolicyProjection
import vn.vietlife.outpatientservice.business.register.dto.response.PromotionRegisterPolicyProjection
import vn.vietlife.outpatientservice.business.register.dto.response.RegisterPolicyProjection
import vn.vietlife.outpatientservice.business.register.dto.response.VoucherRegisterPolicyProjection
import vn.vietlife.outpatientservice.business.register.entity.RegisterPolicyEntity
import java.util.*

interface RegisterPolicyRepository : JpaRepository<RegisterPolicyEntity, UUID> {
    fun deleteAllByRegisterId(registerId: UUID)

    @Query(
        """
        SELECT rp.*,case when rp.voucher_id IS NOT NULL then vs.serial 
                        when rp.member_card_id IS NOT NULL then ms.serial
                        else null
                    end AS serial
         FROM hms.register_policy rp
            LEFT JOIN hms.voucher_serial vs ON rp.voucher_id = vs.id
            LEFT JOIN hms.membership_serial ms ON rp.member_card_id = ms.id
         WHERE rp.register_id = :registerId
    """, nativeQuery = true
    )
    fun findAllByRegisterId(registerId: UUID): MutableList<RegisterPolicyProjection>

    @Query(
        """
        SELECT 
            vs.id AS id,
            v.type AS type,
            voucherType.name AS typeName,
            v.code AS code,
            v.name AS name,
            vs.serial AS serial,
            v.discount_percent AS discountPercent,
            vs.valid_from AS validFrom,
            vs.valid_to AS validTo,
            vs.used AS used
        FROM hms.register_policy rp
            LEFT JOIN hms.voucher_serial vs ON rp.voucher_id = vs.id
            LEFT JOIN hms.voucher v ON vs.voucher_id = v.id
            LEFT JOIN system.sys_category voucherType ON v.type = voucherType.id AND voucherType.is_active = true AND voucherType.is_deleted = false
        WHERE rp.register_id = :#{#searchModel.registerId} AND rp.voucher_id is not null
    """, nativeQuery = true
    )
    fun searchVoucherDetail(searchModel: SearchRegisterPoliciesRequest): MutableList<VoucherRegisterPolicyProjection>

    @Query(
        """
        SELECT rp.*,cardType.name AS typeName,
            cs.issue_date AS issueDate,
            cs.expire_date AS expireDate
        FROM hms.register_policy rp
            LEFT JOIN hms.membership_serial cs ON rp.member_card_id = cs.id
            LEFT JOIN hms.membership_card c ON cs.card_type_id = c.id
            LEFT JOIN system.sys_category cardType ON c.type = cardType.id AND cardType.is_active = true AND cardType.is_deleted = false
        WHERE rp.register_id = :#{#searchModel.registerId} AND rp.member_card_id is not null
    """, nativeQuery = true
    )
    fun searchMembershipDetail(searchModel: SearchRegisterPoliciesRequest): MutableList<MembershipRegisterPolicyProjection>

    @Query(
        """
        SELECT rp.*,pp.name AS name,
        promitionType.name AS typeName,
        pp.expire_date AS expireDate,
        pp.effective_date AS effectiveDate
        FROM register_policy rp
            LEFT JOIN promotion_program pp ON rp.promotion_id = pp.id AND pp.is_deleted = false AND pp.is_active = true
            LEFT JOIN system.sys_category promitionType ON pp.type_id = promitionType.id AND promitionType.is_active = true AND promitionType.is_deleted = false
        WHERE rp.register_id = :#{#searchModel.registerId} AND rp.promotion_id is not null
    """, nativeQuery = true
    )
    fun searchPromotionDetail(searchModel: SearchRegisterPoliciesRequest): MutableList<PromotionRegisterPolicyProjection>

    @Query(
        """
        SELECT rp.*,pp.name AS name,
        pp.expire_date AS expireDate,
        pp.effective_date AS effectiveDate
        FROM register_policy rp
            LEFT JOIN price_policy pp ON rp.price_policy_id = pp.id AND pp.is_active = true AND pp.is_deleted = false
            
        WHERE rp.register_id = :#{#searchModel.registerId} AND rp.price_policy_id is not null
    """, nativeQuery = true
    )
    fun searchPricePoliciesDetail(searchModel: SearchRegisterPoliciesRequest): MutableList<PricePolicyRegisterPolicyProjection>


}