package vn.vietlife.paraclinicalservice.lab.shared

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.paraclinicalservice.lab.entity.ResultCancelReason
import java.util.UUID

@Repository
interface ResultCancelReasonRepository : JpaRepository<ResultCancelReason, UUID> {
}