package vn.vietlife.customerservice.business.promotion.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.customerservice.business.promotion.dto.request.MembershipCardPublishRequest
import vn.vietlife.customerservice.business.promotion.dto.response.MembershipCardPublishProjection
import vn.vietlife.customerservice.business.promotion.entity.MembershipCard
import vn.vietlife.customerservice.business.promotion.entity.MembershipPublish
import vn.vietlife.customerservice.business.promotion.repository.MembershipPublishRepository
import java.util.*

@Service
@Transactional
class MembershipCardPublishService(
    private val membershipPublishRepository: MembershipPublishRepository,
    private val membershipSerialService: MembershipCardSerialService,
) {
    fun getAllByMembershipCardId(membershipId: UUID): MutableList<MembershipCardPublishProjection> {
        return membershipPublishRepository.findAllByMembershipCardId(membershipId = membershipId)
    }

    fun publish(request: MembershipCardPublishRequest, membershipCard: MembershipCard): MembershipPublish {
        val currentVersion = membershipPublishRepository.getCurrentVersionByMembershipCardId(request)
        val membershipPublish = membershipPublishRepository.save(
            MembershipPublish(
                membershipId = request.membershipId,
                quantity = request.quantity,
                docNum = request.docNum,
                issuedDate = request.issuedDate,
                version = currentVersion + 1
            )
        )
        membershipSerialService.createByMembershipPublish(membershipPublish, membershipCard)

        return membershipPublish
    }
}