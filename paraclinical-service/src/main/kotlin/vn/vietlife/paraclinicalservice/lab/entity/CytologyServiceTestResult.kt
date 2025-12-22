package vn.vietlife.paraclinicalservice.lab.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Table
import org.hibernate.annotations.SQLRestriction

@Entity
@Table(schema = "hms", name = "cytology_service_test_result")
@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
//XNTHB
class CytologyServiceTestResult(


    @Column(name = "is_vaginal_discharge")
    var isClsVaginalDischarge: Boolean? = false, //Khí hư

    @Column(name = "is_ulcer")
    var isClsUlcer: Boolean? = false,//Loét

    @Column(name = "is_cervicitis")
    var isClsCervicitis: Boolean? = false,//Viêm cổ tử cung

    @Column(name = "is_cervical_erosion")
    var isClsCervicalErosion: Boolean? = false,//Lộ tuyến

    @Column(name = "is_polyp")
    var isClsPolyp: Boolean? = false,//Polyp

    @Column(name = "is_vaginitis")
    var isClsVaginitis: Boolean? = false,//Viêm âm đạo

    @Column(name = "is_lesion")
    var isClsLesion: Boolean? = false,//Tổn thương U

    @Column(name = "is_hemorrhage")
    var isClsHemorrhage: Boolean? = false,//Chảy máu

    @Column(name = "is_specific_inflammation")
    var isClsSpecificInflammation: Boolean? = false,//Viêm đặc hiệu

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

    @Column(name = "tbh_augs")
    var AUGS: Boolean? = false,//AUGS (Tế bào tuyến không điển hình ý nghĩa chưa xác định)

    @Column(name = "tbh_scc")
    var SCC: Boolean? = false//Hình ảnh một cung thư biểu mô tuyến


) : AbstractServiceTestResult()

