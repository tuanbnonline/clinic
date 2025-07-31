package vn.vietlife.outpatientservice.business.lis.entity.microbiology

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.SQLRestriction
import vn.vietlife.outpatientservice.business.lis.entity.ServiceResultTestStatus
import vn.vietlife.outpatientservice.business.lis.entity.ServiceTestResult
import vn.vietlife.utils.audit.BaseEntity


@Entity
@Table(name = "cls_antibiogram_service_test_result")
@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
//XNVS Soi Tuoi/ Nhuom
class AntibiogramServiceTestResult(
    var cultivationId: Long? = null,

    var methodId: Long? = null,

): ServiceTestResult()