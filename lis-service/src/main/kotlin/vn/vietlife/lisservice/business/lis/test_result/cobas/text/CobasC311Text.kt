package vn.vietlife.lisservice.business.lis.test_result.cobas.text

class CobasC311Text(
    val recordType: String,
    val messageControlId: String? = null,
    val sequenceNumber: String? = null,
    val sampleId: String? = null,
    val patientId: String? = null,
    val patientName: String? = null,
    val birthDate: String? = null,
    val sex: String? = null,
    val race: String? = null,
    val address: String? = null,
    val specimenId: String? = null,
    val instrumentSpecimenId: String? = null,
    val universalTestId: String? = null,
    val priority: String? = null,
    val requestedDateTime: String? = null,
    val specimenCollectionDateTime: String? = null,
    val collectionEndTime: String? = null,
    val collectionVolume: String? = null,
    val collectorId: String? = null,
    val actionCode: String? = null,
    val dangerCode: String? = null,
    val clinicalInfo: String? = null,
    val dateTimeSpecimenReceived: String? = null,
    val specimenDescriptor: String? = null,
    val orderingPhysician: String? = null,
    val physicianPhone: String? = null,
    val userField1: String? = null,
    val userField2: String? = null,
    val laboratoryField1: String? = null,
    val laboratoryField2: String? = null,
    val dateTimeModified: String? = null,
    val reportType: String? = null,
    val testCodeList: List<CobasC311TestParameterResult>? = null
)

class CobasC311TestParameterResult(
    val code: String,
    val value: String?,
    val unit: String?,
    val flag: String?,
    val status: String?
)
