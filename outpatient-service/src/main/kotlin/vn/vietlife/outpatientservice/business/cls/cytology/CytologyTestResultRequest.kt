package vn.vietlife.outpatientservice.business.cls.cytology

import vn.vietlife.outpatientservice.business.cls.entity.NonspecificInflammationLevel
import vn.vietlife.outpatientservice.business.cls.entity.SpecificInflammationType
import vn.vietlife.outpatientservice.business.cls.entity.ViralInflammationType
import java.time.LocalDateTime

<<<<<<<< HEAD:outpatient-service/src/main/kotlin/vn/vietlife/outpatientservice/business/cls/cytology/ClsCytologyTestResultRequest.kt
class ClsCytologyTestResultRequest(
========
class CytologyTestResultRequest(
>>>>>>>> vld/dev:outpatient-service/src/main/kotlin/vn/vietlife/outpatientservice/business/cls/cytology/CytologyTestResultRequest.kt
    var reportedBy: Long? = null,
    var signedBy: Long? = null,
    var deptOrder: Long? = null,
    var practiceMethod: Long? = null,
    var note: String? = null,
    var conclusion: String? = null,
    var description: String? = null,
    var status: String? = null,
    var collectedAt: LocalDateTime? = null,
    var signedAt: LocalDateTime? = null,

    //CLS
    var isClsVaginalDischarge: Boolean? = false, //Khí hư
    var isClsUlcer: Boolean? = false,//Loét
    var isClsCervicitis: Boolean? = false,//Viêm cổ tử cung
    var isClsCervicalErosion: Boolean? = false,//Lộ tuyến
    var isClsPolyp: Boolean? = false,//Polyp
    var isClsVaginitis: Boolean? = false,//Viêm âm đạo
    var isClsLesion: Boolean? = false,//Tổn thương
    var isClsHemorrhage: Boolean? = false,//Chảy máu
    var isClsSpecificInflammation: Boolean? = false,//Viêm đặc hiệu

    //TBH
    var nonspecificInflammation: NonspecificInflammationLevel? = null,//Viêm không đặc hiệu mức độ: nhẹ vừa nặng
    var specificInflammation: SpecificInflammationType? = null,//Viêm do đặc hiệu Trichomonas, Nấm,Chlamydia
    var viralInflammation: ViralInflammationType? = null,//Viêm do virus HPV,Herpes virus

    var dysplasia: Boolean? = false, //Dị sản
    var ASCUS: Boolean? = false,
    var CIN_I: Boolean? = false,
    var CIN_II_III: Boolean? = false,
    var invasiveEpithelialCarcinoma: Boolean? = false,//Hình ảnh một cung thư biểu mô dạng biểu bì xâm nhập
    var SCC: Boolean? = false,
    var AUGS: Boolean? = false

) {
}