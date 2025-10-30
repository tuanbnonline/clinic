package vn.vietlife.reportservice.paraclinical.dto.serviceresult

import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID


class LabResultHeaderProjection {
    var siteName: String? = null
    var siteAddress: String? = null
    var sitePhone: String? = null
    var website: String? = null
    var siteEmail: String? = null

    var resultHeaderId: UUID? = null
    var resultHeaderCode: String? = null
    var registerOrderId: UUID? = null

    var pid: String? = null
    var patientName: String? = null
    var dateOfBirth: LocalDate? = null
    var gender: String? = null
    var address: String? = null
    var preliminaryDiagnosis: String? = null//chuan doan
    var registerCode: String? = null

    var userOrderName: String? = null //bs chi dinh
    var orderAt: LocalDateTime? = null //thoi gian chi dinh
    var registerOrderNumber: String? = null //so phieu chi dinh

    var collectedByName: String? = null //nguoi lay mau
    var collectedAt: LocalDateTime? = null

    var signedByName: String? = null
    var signedAt: LocalDateTime? = null
    var reportedByName: String? = null
    var reportedAt: LocalDateTime? = null
}


