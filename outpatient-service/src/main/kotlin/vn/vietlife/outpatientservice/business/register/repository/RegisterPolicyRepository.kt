package vn.vietlife.outpatientservice.business.register.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.outpatientservice.business.register.dto.response.RegisterPolicyProjection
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
}