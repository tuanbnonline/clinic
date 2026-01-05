package vn.vietlife.reportservice.paraclinical.dto.serviceresult

import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*


class LabResultHeaderProjection {
    var siteName: String? = null
    var siteAddress: String? = null
    var sitePhone: String? = null
    var website: String? = null
    var siteEmail: String? = null

    var resultHeaderId: UUID? = null
    var resultHeaderCode: String? = null
    var serviceGroupCode: String? = null
    var registerOrderId: UUID? = null
    var customerCode: String? = null
    var pid: String? = null
    var patientFullName: String? = null
    var patientFullNameUnaccent: String? = null

    var patientDateOfBirth: LocalDate? = null
    var patientGender: String? = null
    var patientAddress: String? = null
    var diagnosis: String? = null//chuan doan
    var registerCode: String? = null

    var userOrderName: String? = null //bs chi dinh
    var orderAt: LocalDateTime? = null //thoi gian chi dinh
    var registerOrderNumber: String? = null //so phieu chi dinh
    var isOutService: Boolean? = null //so phieu chi dinh

    var collectedByName: String? = null //nguoi lay mau
    var sid: String? = null //nguoi lay mau
    var collectedAt: LocalDateTime? = null
    var samplingSite: String? = null

    var signedByName: String? = null
    var signedAt: LocalDateTime? = null
    var reportedByName: String? = null
    var reportedAt: LocalDateTime? = null
    var note: String? = null
}


