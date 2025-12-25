package vn.vietlife.paraclinicalservice.lab.entity.microbiology

import jakarta.persistence.*
import org.hibernate.annotations.Comment
import org.hibernate.annotations.SQLRestriction
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.DoiTuongXNSoiTrucTiepEnumType
import vn.vietlife.core.constant.paraclinical.DoiTuongXNSoiTrucTiep
import vn.vietlife.utils.audit.SoftDeletableEntity
import java.util.*

@Comment("Lưu thông tin phương pháp thực hiện xét nghiệm vi sinh ")
@Entity
@Table(schema = "hms", name = "microbiology_test_method")
@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
class MicrobiologyTestMethod(): SoftDeletableEntity() {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null

    @Comment("Id kết quả soi nhuộm ")
    var microStainId : UUID? = null

    @Comment("Lấy từ enum Đối tượng xét nghiệm vi sinh: VK ái khí, VK kỵ khí, Nấm ")
    @Type(DoiTuongXNSoiTrucTiepEnumType::class)
    @Column(columnDefinition = "hms.doi_tuong_xn_soi_truc_tiep")
    var objectId  : DoiTuongXNSoiTrucTiep? = null

    @Comment("Nuôi cấy ")
    var cultivation  : Boolean? = false

    @Comment("Định danh thông thường ")
    var normalIdentify  : Boolean? = false

    @Comment("Định danh Phoenix ")
    var phoenixIdentify :Boolean? = false

    @Comment("Kháng sinh đồ thông thường ")
    var normalAntibiogram :Boolean? = false

    @Comment("Kháng sinh đồ phoenix ")
    var phoenixAntibiogram :Boolean? = false

    @Comment("Kháng sinh đồ mic ")
    var micAntibiogram :Boolean? = false

    @Comment("Đặc điểm ")
    var description  : String? = null
}

