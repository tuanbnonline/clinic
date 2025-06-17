package vn.vietlife.paymentservice.business.payment.service

import org.springframework.stereotype.Service
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeGenerateSeq
import vn.vietlife.paymentservice.business.payment.repository.HmsFeeGenerateSeqRepository
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Service
class HmsFeeGenerateSeqService(
    private val hmsFeeGenerateSeqRepository: HmsFeeGenerateSeqRepository
) {
    fun getByTableNameAndDate(tableName: String, date: LocalDate): HmsFeeGenerateSeq {
        return hmsFeeGenerateSeqRepository.findFirstByTableNameAndDate(tableName, date)
            ?: hmsFeeGenerateSeqRepository.save(
                HmsFeeGenerateSeq(
                    id = null,
                    tableName = tableName,
                    currentSeq = 1,
                    date = date
                )
            )
    }

    fun getByTableName(tableName: String): HmsFeeGenerateSeq {
        return hmsFeeGenerateSeqRepository.findFirstByTableName(tableName)
            ?: hmsFeeGenerateSeqRepository.save(
                HmsFeeGenerateSeq(
                    id = null,
                    tableName = tableName,
                    currentSeq = 1,
                    date = LocalDate.now()
                )
            )
    }


    fun saveHmsFeeGenerateSeq(hmsFeeGenerateSeq: HmsFeeGenerateSeq): HmsFeeGenerateSeq {
        return hmsFeeGenerateSeqRepository.save(hmsFeeGenerateSeq)
    }

    fun generateCodeByTableName(siteCode: String, tableName: String): String {
        val date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"))
        val seq = getByTableName(tableName)

        val current = seq.currentSeq.toString().padStart(5, '0')
        saveHmsFeeGenerateSeq(seq.apply { currentSeq++ })
        return "$siteCode.$date.$current";
    }

    fun generateCodeByTableNameAndDate(siteCode: String, tableName: String): String {
        val sysDate = LocalDate.now()
        val date = sysDate.format(DateTimeFormatter.ofPattern("yyMMdd"))
        val seq = getByTableNameAndDate(tableName, sysDate)

        val current = seq.currentSeq.toString().padStart(5, '0')
        saveHmsFeeGenerateSeq(seq.apply { currentSeq++ })
        return "$siteCode.$date.$current";
    }
}