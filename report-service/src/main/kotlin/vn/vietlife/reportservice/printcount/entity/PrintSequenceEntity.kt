package vn.vietlife.reportservice.printcount.entity

import com.fasterxml.jackson.databind.JsonNode
import jakarta.persistence.*
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import vn.vietlife.utils.audit.BaseEntity
import java.util.UUID

@Entity
@Table(
    schema = "hms",
    name = "print_sequence",
    uniqueConstraints = [
        UniqueConstraint(
            columnNames = ["table_id", "table_name", "schema_name"]
        )
    ]
)
class PrintSequenceEntity (

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var tableId: UUID,
    var schemaName: String,
    var tableName: String,
    var printCount: Int = 1,
    @Column(columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    var data: JsonNode? = null, //printTableName, printDate
): BaseEntity()