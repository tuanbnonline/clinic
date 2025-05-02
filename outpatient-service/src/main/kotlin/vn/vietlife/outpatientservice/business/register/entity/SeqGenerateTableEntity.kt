package vn.vietlife.outpatientservice.business.register.entity

import jakarta.persistence.*

@Entity
@Table(name = "his_seq_generate_table")
class SeqGenerateTableEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var tableName: String? = null,
    var currentSeq: Int = 0

) {
    enum class Table {
        PATIENT,
        REGISTER,
    }
}