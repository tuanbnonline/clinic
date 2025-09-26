package vn.vietlife.outpatientservice.business.lis.cytology

import com.fasterxml.jackson.annotation.JsonProperty
import vn.vietlife.outpatientservice.business.cls.entity.ClsServiceResultHeaderStatus
import java.time.LocalDateTime
import java.util.*

class CytologyTestResultRequest(
    var reportedBy: UUID? = null,
    var signedBy: UUID? = null,
    var deptService: UUID? = null,
    var practiceMethod: UUID? = null,
    var note: String? = null,
    var conclusion: String? = null,
    var description: String? = null,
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
    var mild: Boolean? = false,//Viêm không đặc hiệu mức độ: nhẹ
    var moderate: Boolean? = false,//Viêm không đặc hiệu mức độ:  vừa
    var severe: Boolean? = false,//Viêm không đặc hiệu mức độ:  nặng

    var trichomonas: Boolean? = false, //Viêm do đặc hiệu Trichomonas,
    var fungus: Boolean? = false,//Viêm do đặc hiệu , Nấm,
    var chlamydia: Boolean? = false,//Viêm do đặc hiệu , ,Chlamydia

    @get:JsonProperty("HPV")
    var HPV: Boolean? = false,//Viêm do virus HPV,Herpes virus
    @get:JsonProperty("HERPES")
    var HERPES: Boolean? = false,

    var dysplasia: Boolean? = false, //Dị sản
    @get:JsonProperty("ASCUS")
    var ASCUS: Boolean? = false,
    @get:JsonProperty("CIN_I")
    var CIN_I: Boolean? = false,
    @get:JsonProperty("CIN_II_III")
    var CIN_II_III: Boolean? = false,
    var invasiveEpithelialCarcinoma: Boolean? = false,//Hình ảnh một cung thư biểu mô dạng biểu bì xâm nhập
    @get:JsonProperty("SCC")
    var SCC: Boolean? = false,//Hình ảnh một cung thư biểu mô tuyến
    @get:JsonProperty("AUGS")
    var AUGS: Boolean? = false,

    )

class CytologyTestResultResponse(
    var sid: String? = null,
    var reportedBy: UUID? = null,
    var signedBy: UUID? = null,
    var deptOrder: UUID? = null,
    var practiceMethod: UUID? = null,
    var note: String? = null,
    var conclusion: String? = null,
    var description: String? = null,
    var status: ClsServiceResultHeaderStatus? = null,
    var collectedAt: LocalDateTime? = null,
    var signedAt: LocalDateTime? = null,
    var attachments: List<CytologyAttachmentResponse> = listOf(),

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
    var mild: Boolean? = false,//Viêm không đặc hiệu mức độ: nhẹ
    var moderate: Boolean? = false,//Viêm không đặc hiệu mức độ:  vừa
    var severe: Boolean? = false,//Viêm không đặc hiệu mức độ:  nặng

    var trichomonas: Boolean? = false, //Viêm do đặc hiệu Trichomonas,
    var fungus: Boolean? = false,//Viêm do đặc hiệu , Nấm,
    var chlamydia: Boolean? = false,//Viêm do đặc hiệu , ,Chlamydia

    @get:JsonProperty("HPV")
    var HPV: Boolean? = false,//Viêm do virus HPV,Herpes virus
    @get:JsonProperty("HERPES")
    var HERPES: Boolean? = false,

    var dysplasia: Boolean? = false, //Dị sản
    var ASCUS: Boolean? = false,
    @get:JsonProperty("CIN_I")
    var CIN_I: Boolean? = false,
    @get:JsonProperty("CIN_II_III")
    var CIN_II_III: Boolean? = false,
    var invasiveEpithelialCarcinoma: Boolean? = false,//Hình ảnh một cung thư biểu mô dạng biểu bì xâm nhập
    @get:JsonProperty("SCC")
    var SCC: Boolean? = false,
    @get:JsonProperty("AUGS")
    var AUGS: Boolean? = false

)

class CytologyAttachmentResponse {
    var fileName: String? = null
    var fileUrl: String? = null
}