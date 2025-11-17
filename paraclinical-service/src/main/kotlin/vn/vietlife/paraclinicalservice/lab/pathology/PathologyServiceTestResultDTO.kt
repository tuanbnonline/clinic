package vn.vietlife.paraclinicalservice.lab.pathology

import vn.vietlife.paraclinicalservice.lab.shared.dto.ResultHeaderRequest
import vn.vietlife.paraclinicalservice.lab.shared.dto.ResultHeaderResponse

class PathologyServiceTestResultRequest(
    var note: String? = null,
    var grossDescription: String? = null,
    var microscopicDescription: String? = null,
    var histopathologicalDiagnosis: String? = null,
): ResultHeaderRequest()

class PathologyServiceTestResultResponse(
    var note: String? = null,
    var grossDescription: String? = null,//mô tả đại thể
    var microscopicDescription: String? = null,//mô tả vi thể
    var histopathologicalDiagnosis: String? = null,//Chẩn đoán mô bệnh học
): ResultHeaderResponse()

