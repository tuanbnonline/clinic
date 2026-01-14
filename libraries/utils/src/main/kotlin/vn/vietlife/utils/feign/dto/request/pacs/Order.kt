package vn.vietlife.utils.feign.dto.request.pacs

import java.sql.Timestamp

data class OrderRequest(
    var bundle: Bundle?,
    var patient: Patient,
    var serviceRequest: ServiceRequest,
    var imagingStudy: ImagingStudy?,
    var encounter: Encounter,
    var practitioner: Practitioner,
)

data class Bundle(
    var id: String?,
    var timestamp: Timestamp?,
)

/* ===================== PATIENT ===================== */
data class Patient(
    var id: String?,
    var fullUrl: String?,
    var identifier: List<Identifier>?,
    var name: List<HumanName>?,
    var telecom: List<Telecom>?,
    var gender: String?,
    var birthDate: String?,
    var deceasedBoolean: Boolean?,
    var address: List<Address>?
)

data class ServiceRequest(
    var id: String?,
    var fullUrl: String?,
    var status: String?,
    var intent: String?,
    var code: CodeAbleConcept?,
    var authoredOn: Timestamp?,
    var subject: Reference?,
    var requester: Reference?,
    var priority: String?,
    var reasonCode: List<ReasonCode>?,
    var locationReference: List<LocationReference>?,
    var note: List<Note>?
)

data class ImagingStudy(
    var id: String?,
    var fullUrl: String?,
    var identifier: List<Identifier>?,
    var modality: List<Modality>?,
    var subject: Reference?,
    var basedOn: Reference?
)

/* ===================== ENCOUNTER ===================== */
data class Encounter(
    val id: String?,                    // mã vào viện
    val fullUrl: String?,               // URL resource trong hệ thống
    val identifier: List<Identifier>?,
    val period: Period?,
    val location: List<EncounterLocation>?
)


/* ===================== PRACTITIONER ===================== */
data class Practitioner(
    var id: String?,
    val fullUrl: String?,
    var identifier: List<Identifier>?,
    var name: List<HumanName>?
)

/* ===================== COMMON OBJECTS ===================== */
data class Identifier(
    var system: String?,
    var value: String?,
    var effectiveDate: String?,
    var expirationDate: String?
)

data class HumanName(
    var use: String?,
    var text: String?
)

data class Telecom(
    var system: String?,
    var value: String?
)

data class Address(
    var use: String?,
    var line: String?,
    var city: String?,
    var district: String?,
    var country: String?
)

data class Period(
    var start: String?
)

data class EncounterLocation(
    var location: Reference?
)

data class CodeAbleConcept(
    var coding: List<Coding>?,
    var text: String?
)

data class Coding(
    var system: String?,
    var code: String?
)

data class ReasonCode(
    var text: String?
)

data class LocationReference(
    var identifier: Identifier?,
    var display: String?
)

data class Note(
    var extension: List<Extension>?
)

data class Extension(
    var valueCodeableConcept: CodeAbleConcept?
)

data class Modality(
    var system: String?,
    var code: String?
)

data class Reference(
    var reference: String?
)