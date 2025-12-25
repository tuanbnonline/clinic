package vn.vietlife.paraclinicalservice.lab.entity.microbiology

import jakarta.persistence.*
import org.hibernate.annotations.Comment
import org.hibernate.annotations.SQLRestriction
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.DoiTuongXNViSinhVatEnumType
import vn.vietlife.core.constant.paraclinical.DoiTuongXNViSinhVat
import vn.vietlife.utils.audit.SoftDeletableEntity
import java.util.*

@Comment("Lưu kết quả soi nhuộm")
@Entity
@Table(schema = "hms", name = "microbio_biochemical _service_test_result_detail")
@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
class MicroBiochemicalServiceTestResultDetail() : SoftDeletableEntity() {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null

    @Comment("")
    var microBiochemicalId: UUID? = null

    @Comment("Đặc điểm ")
    var description: String? = null

    @Comment("Lấy từ enum đối tượng : 1,2 ")
    @Type(DoiTuongXNViSinhVatEnumType::class)
    @Column(columnDefinition = "hms.doi_tuong_xn_vi_sinh_vat")
    var objectId: DoiTuongXNViSinhVat? = null

    @Comment("Có tính chất 1 hay không ")
    var checkbox1: Boolean? = false

    @Comment("Có tính chất 2 hay không ")
    var checkbox2: Boolean? = false

    @Comment("Có tính chất 3 hay không ")
    var checkbox3: Boolean? = false

    @Comment("Có tính chất 4 hay không ")
    var checkbox4: Boolean? = false

    @Comment("Có tính chất 5 hay không ")
    var checkbox5: Boolean? = false

    @Comment("Có tính chất 6 hay không ")
    var checkbox6: Boolean? = false

    @Comment("Có tính chất 7 hay không ")
    var checkbox7: Boolean? = false

    @Comment("Có tính chất 8 hay không ")
    var checkbox8: Boolean? = false

    @Comment("Có tính chất 9 hay không ")
    var checkbox9: Boolean? = false

    @Comment("Có tính chất 10 hay không ")
    var checkbox10: Boolean? = false

    @Comment("Có tính chất 11 hay không ")
    var checkbox11: Boolean? = false

}
