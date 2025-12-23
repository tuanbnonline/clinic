package vn.vietlife.paymentservice.business.payment.entity

import jakarta.persistence.*
import java.time.LocalDate
import java.util.*

@Entity
@Table(schema = "hms", name = "fee_generate_seq")
class HmsFeeGenerateSeq(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var tableName: String? = null,
    var currentSeq: Int = 1,
    var date: LocalDate = LocalDate.now(),
)
