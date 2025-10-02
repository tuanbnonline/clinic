package vn.vietlife.reportservice.form.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.reportservice.form.entity.PrintReportEntity
import java.util.*

interface StockReportRepository : JpaRepository<PrintReportEntity, UUID> {
}