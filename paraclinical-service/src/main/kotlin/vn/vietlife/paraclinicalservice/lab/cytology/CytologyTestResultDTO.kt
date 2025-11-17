package vn.vietlife.paraclinicalservice.lab.cytology

import com.fasterxml.jackson.annotation.JsonProperty
import vn.vietlife.paraclinicalservice.lab.shared.dto.ResultHeaderRequest
import vn.vietlife.paraclinicalservice.lab.shared.dto.ResultHeaderResponse

class CytologyServiceTestResultRequest(
    var note: String? = null,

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

    ) : ResultHeaderRequest()

class CytologyServiceTestResultResponse(
    var note: String? = null,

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

) : ResultHeaderResponse()