package vn.vietlife.pacs.dto.request

/* ===================== BUNDLE ===================== */

data class OrderRequest(
    val id: String?,
    val resourceType: String = "Bundle",
    val type: String,
    val timestamp: String?,
    val entry: List<BundleEntry>
)

data class BundleEntry(
    val fullUrl: String?,
    val resource: Resource
)

/* ===================== SEALED RESOURCE ===================== */

sealed class Resource {
    abstract val resourceType: String
    abstract val id: String?
}

/* ===================== PATIENT ===================== */

data class Patient(
    override val resourceType: String = "Patient",
    override val id: String?,
    val identifier: List<Identifier>?,
    val name: List<HumanName>?,
    val telecom: List<Telecom>?,
    val gender: String?,
    val birthDate: String?,
    val deceasedBoolean: Boolean?,
    val address: List<Address>?
) : Resource()

/* ===================== ENCOUNTER ===================== */

data class Encounter(
    override val resourceType: String = "Encounter",
    override val id: String?,
    val identifier: List<SimpleIdentifier>?,
    val status: String?,
    val `class`: EncounterClass?,
    val period: Period?,
    val location: List<EncounterLocation>?
) : Resource()

/* ===================== SERVICE REQUEST ===================== */

data class ServiceRequest(
    override val resourceType: String = "ServiceRequest",
    override val id: String?,
    val status: String?,
    val intent: String?,
    val priority: String?,
    val code: CodeableConcept?,
    val subject: Reference?,
    val authoredOn: String?,
    val requester: Reference?,
    val reasonCode: List<ReasonCode>?,
    val locationReference: List<LocationReference>?,
    val note: List<Note>?
) : Resource()

/* ===================== IMAGING STUDY ===================== */

data class ImagingStudy(
    override val resourceType: String = "ImagingStudy",
    override val id: String?,
    val identifier: List<Identifier>?,
    val status: String?,
    val modality: List<Modality>?,
    val subject: Reference?,
    val basedOn: List<Reference>?
) : Resource()

/* ===================== PRACTITIONER ===================== */

data class Practitioner(
    override val resourceType: String = "Practitioner",
    override val id: String?,
    val identifier: List<Identifier>?,
    val name: List<HumanName>?
) : Resource()

/* ===================== COMMON OBJECTS ===================== */

data class Identifier(
    val system: String?,
    val value: String?,
    val effectiveDate: String?,
    val expirationDate: String?
)

data class SimpleIdentifier(
    val value: String?
)

data class HumanName(
    val use: String?,
    val text: String?
)

data class Telecom(
    val system: String?,
    val value: String?
)

data class Address(
    val use: String?,
    val line: List<String>?,
    val city: String?,
    val district: String?,
    val country: String?
)

data class EncounterClass(
    val system: String?,
    val code: String?,
    val display: String?
)

data class Period(
    val start: String?
)

data class EncounterLocation(
    val location: Reference?
)

data class CodeableConcept(
    val coding: List<Coding>?,
    val text: String?
)

data class Coding(
    val system: String?,
    val code: String?
)

data class ReasonCode(
    val text: String?
)

data class LocationReference(
    val identifier: Identifier?,
    val display: String?
)

data class Note(
    val extension: List<Extension>?
)

data class Extension(
    val valueCodeableConcept: CodeableConcept?
)

data class Modality(
    val system: String?,
    val code: String?
)

data class Reference(
    val reference: String?
)


