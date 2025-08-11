package vn.vietlife.pharmaservice.business.pharma.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.pharmaservice.business.pharma.entity.PharmaTransactionLog

interface PharmaTransactionLogRepository : JpaRepository<PharmaTransactionLog, String> {
}