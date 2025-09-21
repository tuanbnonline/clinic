package vn.vietlife.outpatientservice.business.lis.entity.prenatal_screening

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.SQLRestriction
import vn.vietlife.utils.audit.SoftDeletableEntity
import java.util.UUID

@Entity
//@Immutable
@Table(name = "risk_test_result")
@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
class RiskTestResult() : SoftDeletableEntity() {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null
    var tripleDoubleTestId: UUID? = null //khoa ngoại tới hai bảng double & triple
    var riskId: UUID? =
        null //id nguy cơ lấy từ danh mục Nguy cơ thai Douple Test, groupcode= TRIPLE_DOUPLE_RISK
    var riskValue: String? = null //giá trị nguy cơ
}
