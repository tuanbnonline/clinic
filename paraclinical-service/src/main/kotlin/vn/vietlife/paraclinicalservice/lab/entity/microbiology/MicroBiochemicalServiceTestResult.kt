package vn.vietlife.paraclinicalservice.lab.entity.microbiology

import jakarta.persistence.Entity
import jakarta.persistence.Table
import org.hibernate.annotations.Comment
import org.hibernate.annotations.SQLRestriction
import vn.vietlife.paraclinicalservice.lab.entity.AbstractServiceTestResult

@Comment("Lưu kết quả soi nhuộm")
@Entity
@Table(schema = "hms", name = "micro_biochemical _service_test_result")
@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
class MicroBiochemicalServiceTestResult() : AbstractServiceTestResult() {
    @Comment("Tính chất 1")
    var col1: String? = null

    @Comment("Tính chất 2")
    var col2: String? = null

    @Comment("Tính chất 3")
    var col3: String? = null

    @Comment("Tính chất 4")
    var col4: String? = null

    @Comment("Tính chất 5")
    var col5: String? = null

    @Comment("Tính chất 6")
    var col6: String? = null

    @Comment("Tính chất 7")
    var col7: String? = null

    @Comment("Tính chất 8")
    var col8: String? = null

    @Comment("Tính chất 9")
    var col9: String? = null

    @Comment("Tính chất 10")
    var col10: String? = null

    @Comment("Tính chất 11")
    var col11: String? = null
}
