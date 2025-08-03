package vn.vietlife.outpatientservice.business.lis.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.SQLRestriction

@Entity
@Table(name = "cls_pathology_service_test_result")
@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
//XNGPB
class PathologyServiceTestResult(
    @Column(columnDefinition = "TEXT")
    var grossDescription: String? = null,

    @Column(columnDefinition = "TEXT")
    var microscopicDescription: String? = null,

    @Column(columnDefinition = "TEXT")
    var histopathologicalDiagnosis: String? = null,
) : ServiceTestResult()