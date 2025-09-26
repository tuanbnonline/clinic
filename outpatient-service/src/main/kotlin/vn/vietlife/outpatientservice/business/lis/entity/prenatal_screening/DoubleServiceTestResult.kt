package vn.vietlife.outpatientservice.business.lis.entity.prenatal_screening

import jakarta.persistence.Entity
import jakarta.persistence.Table
import org.hibernate.annotations.SQLRestriction
import vn.vietlife.outpatientservice.business.lis.entity.ServiceTestResult

@Entity
//@Immutable
@Table(name = "double_service_test_result")
@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
class DoubleServiceTestResult(
    var FbHCG: String? = null, //kết quả chất Fb-HCG
    var PAPPA: String? = null, //kết quả chất PAPP-A
    var NT: String? = null, //kết quả độ mờ da gays
    var GA: String? = null, // Tuổi thai (theo siêu âm)
) : ServiceTestResult()