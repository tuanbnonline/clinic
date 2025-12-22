package vn.vietlife.paraclinicalservice.lab.entity.microbiology

import jakarta.persistence.Entity
import jakarta.persistence.Table
import org.hibernate.annotations.SQLRestriction
import vn.vietlife.paraclinicalservice.lab.entity.AbstractServiceTestResult
import java.util.*


@Entity
@Table(schema = "hms", name = "antibiogram_service_test_result")
@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
//XNVS Khan Sinh Do
class AntibiogramServiceTestResult(
    var cultivationId: UUID? = null,

    var methodId: UUID? = null,

    ) : AbstractServiceTestResult()