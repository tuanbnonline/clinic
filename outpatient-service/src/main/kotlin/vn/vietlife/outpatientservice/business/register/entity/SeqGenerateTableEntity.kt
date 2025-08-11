package vn.vietlife.outpatientservice.business.register.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.util.*

@Entity
@Table(name = "his_seq_generate_table")
class SeqGenerateTableEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var tableName: String? = null,
    var currentSeq: Int = 0

) {
    enum class Table {
        PATIENT,
        REGISTER,
    }
}