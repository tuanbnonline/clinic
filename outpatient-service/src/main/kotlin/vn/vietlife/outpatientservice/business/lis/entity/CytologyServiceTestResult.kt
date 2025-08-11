package vn.vietlife.outpatientservice.business.lis.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Table
import org.hibernate.annotations.SQLRestriction

@Entity
@Table(name = "cls_cytology_service_test_result")
@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
//XNTHB
class CytologyServiceTestResult(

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

    //TBH
    var mild: Boolean? = false,//Viêm không đặc hiệu mức độ: nhẹ
    var moderate: Boolean? = false,//Viêm không đặc hiệu mức độ:  vừa
    var severe: Boolean? = false,//Viêm không đặc hiệu mức độ:  nặng

    var trichomonas: Boolean? = false, //Viêm do đặc hiệu Trichomonas,
    var fungus: Boolean? = false,//Viêm do đặc hiệu , Nấm,
    var chlamydia: Boolean? = false,//Viêm do đặc hiệu , ,Chlamydia

    var HPV: Boolean? = false,//Viêm do virus HPV,Herpes virus
    var HERPES: Boolean? = false,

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


) : ServiceTestResult()

