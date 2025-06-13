package vn.vietlife.paymentservice.business.payment.service

import org.springframework.stereotype.Service
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeGenerateSeq
import vn.vietlife.paymentservice.business.payment.repository.HmsFeeGenerateSeqRepository
import java.time.LocalDate

@Service
class HmsFeeGenerateSeqService(
    private val hmsFeeGenerateSeqRepository: HmsFeeGenerateSeqRepository
) {
    fun getByTableNameAndDate(tableName: String, date: LocalDate): HmsFeeGenerateSeq? {
        return hmsFeeGenerateSeqRepository.findFirstByTableNameAndDate(tableName, date)
    }

    fun saveHmsFeeGenerateSeq(hmsFeeGenerateSeq: HmsFeeGenerateSeq): HmsFeeGenerateSeq {
        return hmsFeeGenerateSeqRepository.save(hmsFeeGenerateSeq)
    }
}