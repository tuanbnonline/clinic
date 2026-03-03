package vn.vietlife.lisservice.business.entity

import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.SoftDeletableEntity
import java.time.LocalDateTime
import java.util.*


@Entity
@Table(schema = "lis", name = "specimen")
class Specimen(
    @Id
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

    var status: String? = null,

    var labAnalyzerId: UUID? = null,

    var lisBatchId: UUID? = null,

    var resultReceivedAt: LocalDateTime? = null,

    var note: String? = null,
) : SoftDeletableEntity()