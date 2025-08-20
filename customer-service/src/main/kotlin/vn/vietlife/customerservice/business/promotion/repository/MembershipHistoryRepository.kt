package vn.vietlife.customerservice.business.promotion.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.customerservice.business.promotion.entity.MembershipHistory
import java.util.UUID

interface MembershipHistoryRepository: JpaRepository<MembershipHistory, UUID> {
}