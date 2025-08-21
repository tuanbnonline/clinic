package vn.vietlife.paymentservice.business.payment.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeGenerateSeq
import java.time.LocalDate
import java.util.*

@Repository
interface HmsFeeGenerateSeqRepository : JpaRepository<HmsFeeGenerateSeq, UUID> {
    fun findFirstByTableName(tableName: String): HmsFeeGenerateSeq?
    fun findFirstByTableNameAndDate(tableName: String, date: LocalDate): HmsFeeGenerateSeq?
}