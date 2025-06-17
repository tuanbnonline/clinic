package vn.vietlife.paymentservice.business.payment.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.LocalDate

@Entity
@Table(name = "hms_fee_generate_seq")
class HmsFeeGenerateSeq(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var tableName: String? = null,
    var currentSeq: Int = 1,
    var date: LocalDate = LocalDate.now()
) {
}
