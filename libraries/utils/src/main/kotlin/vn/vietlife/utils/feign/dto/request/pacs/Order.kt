//package vn.vietlife.utils.feign.dto.request.pacs
//
//import vn.vietlife.utils.feign.pacs.PACS_BUNDLE
//import vn.vietlife.utils.feign.pacs.PACS_TYPE_COLLECTION
//import java.sql.Timestamp
//import java.time.Instant
//import java.time.OffsetDateTime
//
//data class OrderRequest(
//    var id: String = "",
//    var resourceType: String = PACS_BUNDLE,
//    var type: String = PACS_TYPE_COLLECTION,
//    var timestamp: Timestamp = Timestamp.from(Instant.now()),
//    var entry: MutableList<Any> = mutableListOf(),
////    var bundle: Bundle? = null,
////    var patient: Patient? = null,
////    var serviceRequest: ServiceRequest? = null,
////    var imagingStudy: ImagingStudy? = null,
////    var encounter: Encounter? = null,
////    var practitioner: Practitioner? = null,
//)
//
//data class Bundle(
//    var id: String?,
//    var timestamp: Timestamp?,
//)
//
///* ===================== PATIENT ===================== */
//data class Patient(
//    var fullUrl: String? = null,
//    var resource: PatientResource? = null,
//)
//
//data class PatientResource(
//    var resourceType: String? = "Patient",
//    var id: String? = null,
//    var identifier: MutableList<Identifier> = mutableListOf(),
//    var name: List<Name>? = null,
//    var telecom: List<Telecom>? = null,
//    var gender: String? = null,
//    var birthDate: String? = null,
//    var deceasedBoolean: Boolean? = null,
//    var address: List<Address>? = null,
//)
//
//data class ServiceRequest(
//    var fullUrl: String? = null,
//    var resource: ServiceRequestResource? = null,
//)
//
//data class ServiceRequestResource(
//    var resourceType: String? = "ServiceRequest",
//    var id: String? = null,
//    var fullUrl: String? = null,
//    var status: String? = null,
//    var intent: String? = null,
//    var priority: String? = null,
//    var code: CodeAbleConcept? = null,
//    var subject: Reference? = null,
//    var authoredOn: OffsetDateTime? = null,
//    var requester: Reference? = null,
//    var reasonCode: List<ReasonCode>? = null,
//    var locationReference: List<LocationReference>? = null,
//    var note: List<Note>? = null,
//)
//
//data class ImagingStudy(
//    var fullUrl: String? = null,
//    var resource: ImagingStudyResource? = null,
//)
//
//data class ImagingStudyResource(
//    var resourceType: String? = null,
//    var id: String? = null,
//    var identifier: List<Identifier>? = null,
//    var status: String? = null,
//    var modality: List<Modality>? = null,
//    var subject: Reference? = null,
//    var basedOn: List<Reference>? = null,
//)
//
///* ===================== ENCOUNTER ===================== */
//data class Encounter(
//    var fullUrl: String? = null,             // URL resource trong hệ thống
//    var resource: EncounterResource? = null,
//)
//
//data class EncounterResource(
//    var resourceType: String? = "Encounter",
//    var id: String? = null,                  // mã vào viện
//    var identifier: List<Identifier>? = null,
//    var status: String? = null,
//    var period: Period? = null,
//    var location: List<EncounterLocation>? = null,
//)
//
//
///* ===================== PRACTITIONER ===================== */
//data class Practitioner(
//    var fullUrl: String? = null,
//    var resource: PractitionerResource? = null,
//)
//
//data class PractitionerResource(
//    val resourceType: String? = "Practitioner",
//    var id: String? = null,
//    var identifier: List<Identifier>? = null,
//    var name: List<Name>? = null,
//)
//
///* ===================== COMMON OBJECTS ===================== */
//data class Identifier(
//    var system: String? = null,
//    var value: String? = null,
//    var effectiveDate: String? = null,
//    var expirationDate: String? = null,
//)
//
//data class Name(
//    var use: String? = null,
//    var text: String? = null,
//)
//
//data class Telecom(
//    var system: String? = null,
//    var value: String? = null,
//)
//
//data class Address(
//    var use: String? = null,
//    var line: String? = null,
//    var city: String? = null,
//    var district: String? = null,
//    var country: String? = null,
//)
//
//data class Period(
//    var start: OffsetDateTime? = null,
//)
//
//data class EncounterLocation(
//    var location: Reference? = null,
//)
//
//data class CodeAbleConcept(
//    var coding: List<Coding>? = null,
//    var text: String? = null,
//)
//
//data class Coding(
//    var system: String? = null,
//    var code: String? = null,
//)
//
//data class ReasonCode(
//    var text: String? = null,
//)
//
//data class LocationReference(
//    var identifier: Identifier? = null,
//    var display: String? = null,
//)
//
//data class Note(
//    var extension: List<Extension>? = null,
//)
//
//data class Extension(
//    var valueCodeableConcept: CodeAbleConcept? = null,
//)
//
//data class Modality(
//    var system: String? = null,
//    var code: String? = null,
//)
//
//data class Reference(
//    var reference: String? = null,
//)

package vn.vietlife.utils.feign.dto.request.pacs

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import vn.vietlife.utils.feign.pacs.PACS_BUNDLE
import vn.vietlife.utils.feign.pacs.PACS_TYPE_COLLECTION
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter

@JsonInclude(JsonInclude.Include.NON_NULL)
data class OrderRequest(
    var id: String = "",
    var resourceType: String = PACS_BUNDLE,
    var type: String = PACS_TYPE_COLLECTION,
    var timestamp: String = OffsetDateTime.now()
        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssXXX")), // Đổi từ Timestamp sang String
    var entry: MutableList<Any> = mutableListOf()
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class Bundle(
    var id: String? = null,
    var timestamp: String? = null
)

/* ===================== PATIENT ===================== */
@JsonInclude(JsonInclude.Include.NON_NULL)
data class Patient(
    var fullUrl: String? = null,
    var resource: PatientResource? = PatientResource()
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class PatientResource(
    var resourceType: String = "Patient",
    var id: String? = null,
    var identifier: MutableList<Identifier> = mutableListOf(),
    var name: List<Name> = mutableListOf(),
    var telecom: MutableList<Telecom> = mutableListOf(),
    var gender: String? = null,
    var birthDate: String? = null,
    var deceasedBoolean: Boolean? = null,
    var address: MutableList<Address> = mutableListOf()
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class ServiceRequest(
    var fullUrl: String? = null,
    var resource: ServiceRequestResource? = ServiceRequestResource()
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class ServiceRequestResource(
    var resourceType: String = "ServiceRequest",
    var id: String? = null,
    var status: String? = null,
    var intent: String? = null,
    var priority: String? = null,
    var code: CodeAbleConcept? = null,
    var subject: Reference? = null,
    var authoredOn: String? = null,
    var requester: Reference? = null,
    var reasonCode: MutableList<ReasonCode> = mutableListOf(),
    var locationReference: MutableList<LocationReference> = mutableListOf(),
    var note: MutableList<Note> = mutableListOf()
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class ImagingStudy(
    var fullUrl: String? = null,
    var resource: ImagingStudyResource? = ImagingStudyResource()
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class ImagingStudyResource(
    var resourceType: String? = null,
    var id: String? = null,
    var identifier: MutableList<Identifier> = mutableListOf(),
    var status: String? = null,
    var modality: MutableList<Modality> = mutableListOf(),
    var subject: Reference? = null,
    var basedOn: MutableList<Reference> = mutableListOf()
)

/* ===================== ENCOUNTER ===================== */
@JsonInclude(JsonInclude.Include.NON_NULL)
data class Encounter(
    var fullUrl: String? = null,
    var resource: EncounterResource? = EncounterResource()
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class EncounterResource(
    var resourceType: String = "Encounter",
    var id: String? = null,
    var identifier: MutableList<Identifier> = mutableListOf(),
    var status: String? = null,
    @JsonProperty("class")
    var klass: ClassEncounter? = null,
    var period: Period? = null,
    var location: MutableList<EncounterLocation> = mutableListOf()
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class ClassEncounter(
    var system: String? = null,
    var code: String? = null,
    var display: String? = null,
)

/* ===================== PRACTITIONER ===================== */
@JsonInclude(JsonInclude.Include.NON_NULL)
data class Practitioner(
    var fullUrl: String? = null,
    var resource: PractitionerResource? = PractitionerResource()
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class PractitionerResource(
    val resourceType: String = "Practitioner",
    var id: String? = null,
    var identifier: MutableList<Identifier> = mutableListOf(),
    var name: MutableList<Name> = mutableListOf()
)

/* ===================== COMMON OBJECTS ===================== */
@JsonInclude(JsonInclude.Include.NON_NULL)
data class Identifier(
    var system: String? = null,
    var value: String? = "",
    var effectiveDate: String? = null,
    var expirationDate: String? = null
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class Name(
    var use: String? = null,
    var text: String? = null
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class Telecom(
    var system: String? = null,
    var value: String? = null
)

//@JsonInclude(JsonInclude.Include.NON_NULL)
data class Address(
    var use: String? = null,
    var line: List<String>? = null,
    var city: String? = null,
    var district: String? = null,
    var country: String? = null
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class Period(
    var start: String? = null
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class EncounterLocation(
    var location: Reference? = null
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class CodeAbleConcept(
    var coding: MutableList<Coding> = mutableListOf(),
    var text: String? = null
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class Coding(
    var system: String? = null,
    var code: String? = null
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class ReasonCode(
    var text: String? = null
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class LocationReference(
    var identifier: Identifier? = null,
    var display: String? = null
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class Note(
    var extension: MutableList<Extension> = mutableListOf()
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class Extension(
    var valueCodeableConcept: CodeAbleConcept? = null
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class Modality(
    var system: String? = null,
    var code: String? = null
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class Reference(
    var reference: String? = null
)