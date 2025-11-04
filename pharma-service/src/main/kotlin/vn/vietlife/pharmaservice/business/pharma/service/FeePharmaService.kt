package vn.vietlife.pharmaservice.business.pharma.service

import org.springframework.stereotype.Service
import vn.vietlife.pharmaservice.business.pharma.entity.FeePharma
import vn.vietlife.pharmaservice.business.pharma.repository.FeePharmaRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.jpa.JpaUtils
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Service
class FeePharmaService(
    private val feePharmaRepository: FeePharmaRepository,
    private val requestUtils: RequestUtils,
    private val jpaUtils: JpaUtils,
) {
    fun saveFeePharma(feePharma: FeePharma): FeePharma {
        return feePharmaRepository.save(feePharma.apply {
            this.feeNumber = generateCode()
        })
    }

    fun generateCode(fixCode: String = "PP"): String {
        val now = LocalDate.now()
        val siteCode = requestUtils.getSiteCode()
        val dateCode = now.format(DateTimeFormatter.ofPattern("yyMMdd"))
        val seq: String = "${jpaUtils.getCurrentSeqByTableName("fee_pharma")}".padStart(5, '0')
        return "${fixCode}.${siteCode}.${dateCode}.${seq}".also {
            jpaUtils.increaseSeqByTableName("fee_pharma")
        }
    }
}