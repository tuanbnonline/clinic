package vn.vietlife.scheduleservice.business.schedulecommon.seqGenerate.entity

import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.util.*

@Entity
@Table(name = "seq_generate_table")
class SeqGenerateTable(
    @Id
    var id: UUID? = null,
    var tableName: String? = null,
    var currentSeq: Int = 0,
) {
}