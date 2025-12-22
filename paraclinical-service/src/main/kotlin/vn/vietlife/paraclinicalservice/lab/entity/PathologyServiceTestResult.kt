package vn.vietlife.paraclinicalservice.lab.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Table
import org.hibernate.annotations.SQLRestriction
import java.util.*

@Entity
@Table(schema = "hms", name = "pathology_service_test_result")
@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
//XNGPB
class PathologyServiceTestResult(
    var stainingMethodId: UUID? = null,//Phương pháp nhuom

    @Column(columnDefinition = "TEXT")
    var grossDescription: String? = null, //dai the

    @Column(columnDefinition = "TEXT")
    var microscopicDescription: String? = null,//vi the

    @Column(columnDefinition = "TEXT")
    var histopathologicalDiagnosis: String? = null, // chan doan mo benh hoc

    @Column(columnDefinition = "TEXT")
    var interpretation: String? = null,//Bàn luận:
    @Column(columnDefinition = "TEXT")
    var recommendations: String? = null,//Khuyến nghị
    @Column(columnDefinition = "TEXT")
    var consultation: String? = null  // Hội chẩn
) : AbstractServiceTestResult()