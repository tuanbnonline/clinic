package vn.vietlife.scheduleservice.business.schedulecommon.seqGenerate.entity

import jakarta.persistence.*
import java.util.*

@Entity
@Table(schema = "hms", name = "seq_generate_table")
class SeqGenerateTable(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var tableName: String? = null,
    var currentSeq: Int = 0,
)