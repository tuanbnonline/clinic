package vn.vietlife.reportservice.paraclinical.dto.serviceresult

import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID


interface ResultHeaderProjection {
    val resultHeaderId: UUID?
    val resultHeaderCode: String?
    val registerOrderId: UUID?
    val signedName: String?
    val signedAt: LocalDateTime?
    val reportedName: String?
    val reportedAt: LocalDateTime?

    val siteName: String?
    val siteAddress: String?
    val sitePhone: String?
    val website: String?
    val siteEmail: String?

    val registerCode: String?
    val address: String?

    val pid: String?
    val patientName: String?
    val dateOfBirth: LocalDate?
    val gender: String?
    val preliminaryDiagnosis: String?//chuan doan
}
