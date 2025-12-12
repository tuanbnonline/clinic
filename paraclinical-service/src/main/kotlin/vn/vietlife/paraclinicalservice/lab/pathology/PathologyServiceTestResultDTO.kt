package vn.vietlife.paraclinicalservice.lab.pathology

import vn.vietlife.paraclinicalservice.lab.shared.dto.ResultHeaderRequest
import vn.vietlife.paraclinicalservice.lab.shared.dto.ResultHeaderResponse
import java.util.UUID

class PathologyServiceTestResultRequest(
    var note: String? = null,
    var stainingMethodId: UUID? = null,
    var grossDescription: String? = null,//mô tả đại thể
    var microscopicDescription: String? = null,//mô tả vi thể
    var histopathologicalDiagnosis: String? = null,//Chẩn đoán mô bệnh học
    var interpretation: String? = null,//Bàn luận:
    var recommendations: String? = null,//Khuyến nghị
    var consultation: String? = null  // Hội chẩn
) : ResultHeaderRequest()

class PathologyServiceTestResultResponse(
    var note: String? = null,
    var stainingMethodId: UUID? = null,
    var grossDescription: String? = null,//mô tả đại thể
    var microscopicDescription: String? = null,//mô tả vi thể
    var histopathologicalDiagnosis: String? = null,//Chẩn đoán mô bệnh học
    var interpretation: String? = null,//Bàn luận:
    var recommendations: String? = null,//Khuyến nghị
    var consultation: String? = null  // Hội chẩn
) : ResultHeaderResponse()

