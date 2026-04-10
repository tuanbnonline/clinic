package vn.vietlife.outpatientservice.business.medicaldocument.entity

import com.fasterxml.jackson.databind.JsonNode
import io.hypersistence.utils.hibernate.type.json.JsonBinaryType
import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.MedicalDocumentStatusEnumType
import vn.vietlife.core.config.enum.MedicalDocumentTypeEnumType
import vn.vietlife.core.constant.outpatient.MedicalDocumentStatus
import vn.vietlife.core.constant.outpatient.MedicalDocumentType
import java.time.LocalDate
import java.util.*

@Entity
@Table(schema = "hms", name = "medical_document")
data class MedicalDocument(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID?,
    var siteId: UUID?,
    var patientId: UUID?,
    var registerId: UUID?,
    var doctorId1: UUID?,
    var startDate: LocalDate?,

    @Type(MedicalDocumentTypeEnumType::class)
    @Column(columnDefinition = "hms.register_type_policy")
    var type: MedicalDocumentType? = MedicalDocumentType.OUTPATIENT,

    @Type(MedicalDocumentStatusEnumType::class)
    @Column(columnDefinition = "hms.register_type_policy")
    var status: MedicalDocumentStatus? = MedicalDocumentStatus.INPROGESS,

    @Type(JsonBinaryType::class)
    @Column(columnDefinition = "jsonb")
    var content1: JsonNode? = null,

    @Type(JsonBinaryType::class)
    @Column(columnDefinition = "jsonb")
    var content2: JsonNode? = null,

    var doctorId2: UUID?,
    var endDate: LocalDate? = null
) {

}