package vn.vietlife.paraclinicalservice.lab.entity.microbiology

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Table
import org.hibernate.annotations.Comment
import org.hibernate.annotations.SQLRestriction
import vn.vietlife.paraclinicalservice.lab.entity.AbstractServiceTestResult
import java.util.*

@Comment("Lưu thông tin kết quả quan sát ")
@Entity
@Table(schema = "hms", name = "micro_observation_service_test_result")
@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
//XNVS Soi Tuoi/ Nhuom
    class MicroObservationServiceTestResult : AbstractServiceTestResult() {
    @Comment("Vi sinh vật quan sát")
    var objectName: String? = null

    @Comment("Rất ít")
    var veryLittle: Boolean? = false

    @Comment("Ít")
    var little : Boolean? = false

    @Comment("Vừa")
    var normal  : Boolean? = false

    @Comment("Nhiều")
    var much : Boolean? = false

    @Comment("Rất nhiều")
    var veryMuch: Boolean? = false

    @Comment("Mật độ, số vk/ ml ")
    var vkMl : String? = null
}