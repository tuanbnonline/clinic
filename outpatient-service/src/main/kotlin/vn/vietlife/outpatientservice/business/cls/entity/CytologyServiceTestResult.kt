package vn.vietlife.outpatientservice.business.cls.entity

import jakarta.persistence.*
import org.hibernate.annotations.SQLRestriction
import vn.vietlife.utils.audit.BaseEntity

@Entity
<<<<<<<< HEAD:outpatient-service/src/main/kotlin/vn/vietlife/outpatientservice/business/cls/entity/ClsCytologyServiceTest.kt
@Table(name = "cls_cytology_service_test_gyn")
class ClsCytologyServiceTest(
========
@Table(name = "cls_cytology_service_test_result")
@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
//XNTHB
class CytologyServiceTestResult(
>>>>>>>> vld/dev:outpatient-service/src/main/kotlin/vn/vietlife/outpatientservice/business/cls/entity/CytologyServiceTestResult.kt
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    var serviceHeaderId: Long? = null,

    var serviceId: Long? = null,

<<<<<<<< HEAD:outpatient-service/src/main/kotlin/vn/vietlife/outpatientservice/business/cls/entity/ClsCytologyServiceTest.kt
========
    @Enumerated(EnumType.STRING)
    var status: ServiceResultTestStatus? = null,

>>>>>>>> vld/dev:outpatient-service/src/main/kotlin/vn/vietlife/outpatientservice/business/cls/entity/CytologyServiceTestResult.kt
    @Column(length = 5000)
    var note: String? = null,

    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,

    @Column(name = "is_cls_vaginal_discharge")
    var isClsVaginalDischarge: Boolean? = false,

    @Column(name = "is_cls_ulcer")
    var isClsUlcer: Boolean? = false,

    @Column(name = "is_cls_cervicitis")
    var isClsCervicitis: Boolean? = false,

    @Column(name = "is_cls_cervical_erosion")
    var isClsCervicalErosion: Boolean? = false,

    @Column(name = "is_cls_polyp")
    var isClsPolyp: Boolean? = false,

    @Column(name = "is_cls_vaginitis")
    var isClsVaginitis: Boolean? = false,

    @Column(name = "is_cls_lesion")
    var isClsLesion: Boolean? = false,

    @Column(name = "is_cls_hemorrhage")
    var isClsHemorrhage: Boolean? = false,

    @Column(name = "is_cls_specific_inflammation")
    var isClsSpecificInflammation: Boolean? = false,

    @Enumerated(EnumType.STRING)
    @Column(name = "tbh_nonspecific_inflammation")
    var nonspecificInflammation: NonspecificInflammationLevel? = null,

    @Enumerated(EnumType.STRING)
    @Column(name = "tbh_specific_inflammation")
    var specificInflammation: SpecificInflammationType? = null,

    @Enumerated(EnumType.STRING)
    @Column(name = "tbh_viral_inflammation")
    var viralInflammation: ViralInflammationType? = null,

    @Column(name = "tbh_dysplasia")
    var dysplasia: Boolean? = false, //Dị sản

    @Column(name = "tbh_ascus")
    var ASCUS: Boolean? = false,

    @Column(name = "tbh_cin_i")
    var CIN_I: Boolean? = false,

    @Column(name = "tbh_cin_ii_iii")
    var CIN_II_III: Boolean? = false,

    @Column(name = "tbh_invasive_epithelial_carcinoma")
    var invasiveEpithelialCarcinoma: Boolean? = false,

    @Column(name = "tbh_scc")
    var SCC: Boolean? = false,

    @Column(name = "tbh_augs")
    var AUGS: Boolean? = false


) : BaseEntity()

enum class NonspecificInflammationLevel {
    MILD, MODERATE, SEVERE
}

enum class SpecificInflammationType {
    TRICHOMONAS, FUNGUS, CHLAMYDIA
}

enum class ViralInflammationType {
    HPV, HERPES
}