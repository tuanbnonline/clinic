package vn.vietlife.customerservice.business.promotion.service

import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import vn.vietlife.customerservice.business.promotion.repository.MembershipCardRepository

@Service
@Transactional
class MembershipCardService(
    private val membershipCardRepository: MembershipCardRepository
) {
}