package vn.vietlife.paraclinicalservice.lab.entity

import io.hypersistence.utils.hibernate.type.json.JsonType
import jakarta.persistence.*
import org.hibernate.annotations.SQLRestriction
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.SpecimenStatusEnumType
import vn.vietlife.core.constant.outpatient.SpecimenStatus
import vn.vietlife.utils.audit.SoftDeletableEntity
import java.time.LocalDateTime
import java.util.*


@Entity
//@Immutable
@Table(schema = "hms", name = "specimen")
@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
class Specimen(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,

    var sid: String? = null,

    var registerOrderId: UUID? = null,

    var patientId: UUID? = null,

    var registerId: UUID? = null,

    // id loại mẫu bệnh phẩm trong danh mục dùng chung SAMPLE_TYPE
    // tiep nhan mau nguoi dung se chon tren UI
    var sampleType: UUID? = null,
//
    // id loại vị trí lấy mẫu trong danh mục dùng chung SAMPLING_SITE
    // tiep nhan mau nguoi dung se chon tren UI
    var samplingSite: UUID? = null,

    var orderBy: UUID? = null,
    var orderAt: LocalDateTime? = null,

    var collectedAt: LocalDateTime? = null,
    var collectedBy: UUID? = null,

    var estimateAt: LocalDateTime? = null, // Thời gian dự kiến nhận kết quả của dịch vụ: Tính bằng phút

    var receivedBy: UUID? = null, //nguoi nhan mau
    var receivedAt: LocalDateTime? = null,

//    @Column(columnDefinition = "jsonb")
//    @Type(JsonType::class)
//    var barcode: MutableList<String>? = mutableListOf(),

    @Type(SpecimenStatusEnumType::class)
    @Column(columnDefinition = "hms.specimen_status")
    var status: SpecimenStatus? = null,

    var labAnalyzerId: UUID? = null,

    var lisBatchId: UUID? = null,

    var resultReceivedAt: LocalDateTime? = null,

    var note: String? = null,
) : SoftDeletableEntity()