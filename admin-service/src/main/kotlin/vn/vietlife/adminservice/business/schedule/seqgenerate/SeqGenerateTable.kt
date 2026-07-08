package vn.vietlife.adminservice.business.schedule.seqgenerate

import jakarta.persistence.*
import java.util.*

// P1: chuyển từ schedule-service (đã giải thể) vào admin-service
@Entity
@Table(schema = "hms", name = "seq_generate_table")
class SeqGenerateTable(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var tableName: String? = null,
    var currentSeq: Int = 0,
)
