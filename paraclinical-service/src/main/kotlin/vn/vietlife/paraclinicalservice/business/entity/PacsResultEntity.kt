package vn.vietlife.paraclinicalservice.business.entity

import com.fasterxml.jackson.databind.JsonNode
import io.hypersistence.utils.hibernate.type.json.JsonBinaryType
import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.utils.abac.ResourceDef
import java.util.*

@ResourceDef(code = "PACS_RESULT", name = "Kết quả Pacs của dịch vụ")
@Entity
@Table(schema = "hms", name = "pacs_result")
class PacsResultEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var pacsCode: String? = null,

    @Type(JsonBinaryType::class)
    @Column(columnDefinition = "jsonb")
    var result: JsonNode? = null,
)