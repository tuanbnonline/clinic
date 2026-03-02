package vn.vietlife.paymentservice.business.workingshiftcash.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.paymentservice.business.workingshiftcash.entity.WorkingShiftCashLog
import java.util.UUID

@Repository
interface WorkingShiftCashLogRepository : JpaRepository<WorkingShiftCashLog, UUID> {
}