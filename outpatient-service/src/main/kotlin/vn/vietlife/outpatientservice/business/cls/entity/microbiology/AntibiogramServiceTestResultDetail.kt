package vn.vietlife.outpatientservice.business.cls.entity.microbiology

import jakarta.persistence.*
import org.hibernate.annotations.SQLRestriction
import vn.vietlife.utils.audit.BaseEntity


@Entity
@Table(name = "cls_antibiogram_service_test_result_detail")
@SQLRestriction("is_deleted = FALSE AND AND is_active = true")
//XNVS Soi Tuoi/ Nhuom
class AntibiogramServiceTestResultDetail(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    var antibiogramId: Long? = null,

    var antibioticId: Long? = null,

    var result: String? = null,

    var zoneDiameter: Long? = null,

    var MIC_Value: String? = null,

    var IsManuallyEdited: Boolean? = true,

    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false
) : BaseEntity()