package vn.vietlife.outpatientservice.business.lis.entity.microbiology

import jakarta.persistence.Entity
import jakarta.persistence.Table
import org.hibernate.annotations.SQLRestriction
import vn.vietlife.outpatientservice.business.lis.entity.ServiceTestResult
import java.util.*


@Entity
@Table(name = "cls_antibiogram_service_test_result")
@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
//XNVS Soi Tuoi/ Nhuom
class AntibiogramServiceTestResult(
    var cultivationId: UUID? = null,

    var methodId: UUID? = null,

    ) : ServiceTestResult()