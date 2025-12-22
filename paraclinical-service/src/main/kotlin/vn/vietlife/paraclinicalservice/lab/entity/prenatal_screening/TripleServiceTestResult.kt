package vn.vietlife.paraclinicalservice.lab.entity.prenatal_screening

import jakarta.persistence.Entity
import jakarta.persistence.Table
import org.hibernate.annotations.SQLRestriction
import vn.vietlife.paraclinicalservice.lab.entity.AbstractServiceTestResult

@Entity
//@Immutable
@Table(schema = "hms", name = "triple_service_test_result")
@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
class TripleServiceTestResult(
    var AFP: String? = null,  // kết quả chất AFP
    var hCG: String? = null,  // kết quả chất hCG
    var uE3: String? = null,  // kết quả uE3
    var GA: String? = null, // Tuổi thai (theo siêu âm)
) : AbstractServiceTestResult()