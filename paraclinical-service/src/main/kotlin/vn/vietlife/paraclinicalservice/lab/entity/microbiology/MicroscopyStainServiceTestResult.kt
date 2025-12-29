package vn.vietlife.paraclinicalservice.lab.entity.microbiology

import jakarta.persistence.Entity
import jakarta.persistence.Table
import org.hibernate.annotations.Comment
import org.hibernate.annotations.SQLRestriction
import vn.vietlife.paraclinicalservice.lab.entity.AbstractServiceTestResult

@Comment("Lưu kết quả soi nhuộm")
@Entity
@Table(schema = "hms", name = "microscopy_stain_service_test_result")
@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
class MicroscopyStainServiceTestResult() : AbstractServiceTestResult() {
    var directMicroscopy: String? = null //        Nấm: (-)      KST:           AFB
    var gramStain: String? = null //Nhuộm Gram:
    var otherRequirements: String? = null //YÊU CẦU KHÁC
}
