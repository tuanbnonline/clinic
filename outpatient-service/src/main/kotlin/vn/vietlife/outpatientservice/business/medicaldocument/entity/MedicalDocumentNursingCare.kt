package vn.vietlife.outpatientservice.business.medicaldocument.entity

import com.fasterxml.jackson.databind.JsonNode
import jakarta.persistence.*
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.time.LocalDate
import java.time.LocalTime
import java.util.*

@Entity
@Table(schema = "hms", name = "medical_document_nursing_care")
data class MedicalDocumentNursingCare(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID?,
    val medicalDocumentId: UUID,
    val registerId: UUID,
    val careDate: LocalDate,
    val cateTime: LocalTime,
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    val vitalSign: JsonNode?,
    val description: String?,

) {

}