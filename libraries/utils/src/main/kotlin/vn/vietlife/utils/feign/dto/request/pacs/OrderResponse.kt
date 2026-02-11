package vn.vietlife.utils.feign.dto.request.pacs

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter

@JsonInclude(JsonInclude.Include.NON_NULL)
data class OrderRequestSendResult(
    var id: String = "",
    var resourceType: String = "",
    var type: String = "",
    var timestamp: String = OffsetDateTime.now()
        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssXXX")), // Đổi từ Timestamp sang String
    var entry: MutableList<Any> = mutableListOf()
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class BundleRes(
    var id: String? = null,
    var timestamp: String? = null
)

/* ===================== PATIENT ===================== */
@JsonInclude(JsonInclude.Include.NON_NULL)
data class PatientRes(
    var fullUrl: String? = null,
    var resource: PatientResourceRes? = PatientResourceRes()
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class PatientResourceRes(
    var resourceType: String = "Patient",
    var id: String? = null,
    var identifier: MutableList<IdentifierRes> = mutableListOf(),
    var name: List<NameRes> = mutableListOf(),
    var telecom: MutableList<TelecomRes> = mutableListOf(),
    var gender: String? = null,
    var birthDate: String? = null,
    var deceasedBoolean: Boolean? = null,
    var address: MutableList<AddressRes> = mutableListOf()
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class ServiceRequestRes(
    var fullUrl: String? = null,
    var resource: ServiceRequestResourceRes? = ServiceRequestResourceRes()
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class ServiceRequestResourceRes(
    var resourceType: String = "ServiceRequest",
    var id: String? = null,
    var status: String? = null,
    var intent: String? = null,
    var priority: String? = null,
    var code: CodeAbleConceptRes? = null,
    var subject: ReferenceRes? = null,
    var authoredOn: String? = null,
    var requester: ReferenceRes? = null,
    var reasonCode: MutableList<ReasonCodeRes> = mutableListOf(),
    var locationReference: MutableList<LocationReferenceRes> = mutableListOf(),
    var note: MutableList<NoteRes> = mutableListOf()
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class ImagingStudyRes(
    var fullUrl: String? = null,
    var resource: ImagingStudyResourceRes? = ImagingStudyResourceRes()
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class ImagingStudyResourceRes(
    var resourceType: String? = null,
    var id: String? = null,
    var identifier: MutableList<IdentifierRes> = mutableListOf(),
    var status: String? = null,
    var modality: MutableList<ModalityRes> = mutableListOf(),
    var subject: ReferenceRes? = null,
    var basedOn: MutableList<ReferenceRes> = mutableListOf(),
    var numberOfSeries: Int = 0,
    var series: MutableList<SeriesRes> = mutableListOf(),
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class SeriesRes(
    var uid: String? = null,
    var modality: MutableList<ModalityRes> = mutableListOf(),
    var numberOfInstances: Int = 0,
    var performer: MutableList<PerformerRes> = mutableListOf(),
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class PerformerRes(
    var function: FunctionRes? = null,
    var actor: ActorRes? = null,
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class FunctionRes(
    var coding: MutableList<CodingRes> = mutableListOf(),
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class ActorRes(
    var display: String? = null,
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class MediaRes(
    var resource: MediaResourceRes? = MediaResourceRes(),
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class MediaResourceRes(
    var resourceType: String? = "Media",
    var id: String? = "",
    var status: String? = "",
    var subject: Reference? = null,
    var deviceName: String? = "",
    var content: ContentRes? = ContentRes(),
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class ContentRes(
    var contentType: String? = "application/pdf",
    var data: String? = "",
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class DiagnosticReportRes(
    var resource: DiagnosticReportResourceRes? = DiagnosticReportResourceRes(),
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class DiagnosticReportResourceRes(
    var resourceType: String? = "DiagnosticReport",
    var status: String? = "",
    var identifier: IdentifierRes? = IdentifierRes(),
    var subject: ReferenceRes? = null,
    var effectiveDateTime: String? = "",
    var performer: MutableList<PerformerDiagnosticRes> = mutableListOf(),
    var code: CodeAbleConceptRes? = null,
    var result: MutableList<ResultDiagnosticRes> = mutableListOf(),
    var imagingStudy: MutableList<ImageStudyDiagnosticRes> = mutableListOf(),
    var conclusion: String? = "",
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class ResultDiagnosticRes(
    var display: String? = "",
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class ImageStudyDiagnosticRes(
    var reference: String? = "",
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class PerformerDiagnosticRes(
    var reference: ReferenceRes? = null,
    var identifier: IdentifierRes? = IdentifierRes(),
    var display: String? = "",
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class DeviceRes(
    var resource: DeviceResourceRes? = DeviceResourceRes(),
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class DeviceResourceRes(
    var resourceType: String? = "Device",
    var identifier: IdentifierRes? = IdentifierRes(),
    var location: LocationReferenceRes? = null,
    var note:  MutableList<NoteDeviceRes> = mutableListOf(),
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class NoteDeviceRes(
    var text: String? = "",
    var time: String? = "",
    var authorString: String? = "",
)

/* ===================== ENCOUNTER ===================== */
@JsonInclude(JsonInclude.Include.NON_NULL)
data class EncounterRes(
    var fullUrl: String? = null,
    var resource: EncounterResourceRes? = EncounterResourceRes()
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class EncounterResourceRes(
    var resourceType: String = "Encounter",
    var id: String? = null,
    var identifier: MutableList<IdentifierRes> = mutableListOf(),
    var status: String? = null,
    @JsonProperty("class")
    var klass: ClassEncounterRes? = null,
    var period: PeriodRes? = null,
    var location: MutableList<EncounterLocationRes> = mutableListOf()
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class ClassEncounterRes(
    var system: String? = null,
    var code: String? = null,
    var display: String? = null,
)

/* ===================== PRACTITIONER ===================== */
@JsonInclude(JsonInclude.Include.NON_NULL)
data class PractitionerRes(
    var fullUrl: String? = null,
    var resource: PractitionerResourceRes? = PractitionerResourceRes()
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class PractitionerResourceRes(
    val resourceType: String = "Practitioner",
    var id: String? = null,
    var identifier: MutableList<IdentifierRes> = mutableListOf(),
    var name: MutableList<NameRes> = mutableListOf()
)

/* ===================== COMMON OBJECTS ===================== */
@JsonInclude(JsonInclude.Include.NON_NULL)
data class IdentifierRes(
    var system: String? = null,
    var value: String? = "",
    var effectiveDate: String? = null,
    var expirationDate: String? = null
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class NameRes(
    var use: String? = null,
    var text: String? = null
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class TelecomRes(
    var system: String? = null,
    var value: String? = null
)

//@JsonInclude(JsonInclude.Include.NON_NULL)
data class AddressRes(
    var use: String? = null,
    var line: List<String>? = null,
    var city: String? = null,
    var district: String? = null,
    var country: String? = null
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class PeriodRes(
    var start: String? = null
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class EncounterLocationRes(
    var location: ReferenceRes? = null
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class CodeAbleConceptRes(
    var coding: MutableList<CodingRes> = mutableListOf(),
    var text: String? = null
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class CodingRes(
    var system: String? = null,
    var code: String? = null,
    var display: String? = null
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class ReasonCodeRes(
    var text: String? = null
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class LocationReferenceRes(
    var identifier: IdentifierRes? = null,
    var display: String? = null
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class NoteRes(
    var extension: MutableList<ExtensionRes> = mutableListOf()
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class ExtensionRes(
    var valueCodeableConcept: CodeAbleConceptRes? = null
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class ModalityRes(
    var system: String? = null,
    var code: String? = null
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class ReferenceRes(
    var reference: String? = null,
    var id: String? = null,
    var identifier: MutableList<IdentifierRes> = mutableListOf(),
    var display: String? = null
)