package vn.vietlife.outpatientservice.business.register.entity

import jakarta.persistence.*
import java.util.*

@Entity
@Table(schema = "hms", name = "seq_generate_table")
class SeqGenerateTableEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var tableName: String? = null,
    var currentSeq: Int = 0

) {
}