package vn.vietlife.paraclinicalservice.lab.entity.prenatal_screening

import jakarta.persistence.*
import org.hibernate.annotations.SQLRestriction
import vn.vietlife.utils.audit.SoftDeletableEntity
import java.util.*

@Entity
//@Immutable
@Table(schema = "hms", name = "risk_test_result")
@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
class RiskTestResult : SoftDeletableEntity() {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null
    var tripleDoubleTestId: UUID? = null //khoa ngoại tới hai bảng double & triple
    var riskId: UUID? =
        null //id nguy cơ lấy từ danh mục Nguy cơ thai Douple Test, groupcode= TRIPLE_DOUPLE_RISK
    var riskValue: String? = null //giá trị nguy cơ
}
