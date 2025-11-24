package vn.vietlife.paymentservice.business.payment.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.paymentservice.business.payment.entity.MembershipHistory
import java.util.*

interface MembershipHistoryRepository : JpaRepository<MembershipHistory, UUID> {

    fun findFirstByRegisterIdAndMembershipCardSerialId(
        registerId: UUID,
        membershipCardSerialId: UUID,
    ): MembershipHistory?
}