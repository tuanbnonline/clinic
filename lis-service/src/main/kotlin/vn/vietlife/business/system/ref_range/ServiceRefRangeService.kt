package vn.vietlife.business.system.ref_range

import org.springframework.stereotype.Service
import vn.vietlife.business.lis.test_result.Gender
import vn.vietlife.business.system.entity.ReferenceRangeValue
import vn.vietlife.business.system.entity.ServiceRefRange
import vn.vietlife.shared.AbnormalFlag
import vn.vietlife.shared.TypeData

@Service
class ServiceRefRangeService(
    val serviceRefRangeRepository: ServiceRefRangeRepository,
) {
    fun getReferenceRangeAndAbnormalFlag(param: ServiceRefRangeRequest): List<ServiceParameterRequest> {
        val age = param.age
        val sex = param.sex
        val serviceParameters = param.serviceParameters
        val serviceIdParameterIdList = serviceParameters?.map {
            if (it.parameterId != null)
                "${it.serviceId}${it.parameterId}"
            else
                it.serviceId.toString()
        } ?: emptyList()
        val serviceRefRanges =
            serviceRefRangeRepository.findAllByConcatServiceIdAndParameterIdIn(serviceIdParameterIdList)
        val serviceRefRangeMap = serviceRefRanges.associateBy { "${it.serviceId}${it.parameterId}" }
        return serviceParameters?.mapNotNull {
            val ref = serviceRefRangeMap["${it.serviceId}${it.parameterId}"] ?: return@mapNotNull null
            val value = it.value
            val abnormalFlag = when {
                ref.typeData != TypeData.NUMERIC && value == ref.generateValue -> AbnormalFlag.NORMAL
                ref.typeData == TypeData.NUMERIC -> getRefRange(ref, sex, age).getFlag(value!!.toFloat())
                else -> null
            }
            val referenceRange = getReferenceRange(ref, sex, age)
            ServiceParameterRequest().apply {
                serviceId = it.serviceId
                parameterId = it.parameterId
                typeDate = ref.typeData
                unit = ref.unit
                this.referenceRange = referenceRange
                this.value = it.value
                this.abnormalFlag = abnormalFlag
            }
        } ?: emptyList()

    }

    fun findAllDisplayNameTypeData(): List<Map<String, String>> {
        return TypeData.entries.map { entry ->
            mapOf(
                "displayName" to entry.displayName, "value" to entry.name
            )
        }
    }

    fun getRefRange(ref: ServiceRefRange, sex: String?, age: Int?): ReferenceRangeValue {
        return when {
            !ref.splitData -> ref.generateRange
            age != null && age < 15 -> ref.childRange
            else -> when (Gender.parse(sex)) {
                Gender.MALE -> ref.maleRange
                Gender.FEMALE -> ref.femaleRange
                else -> ref.generateRange
            }
        }!!
    }

    fun getReferenceRange(ref: ServiceRefRange, sex: String?, age: Int?): String? {
        return when (ref.typeData!!) {
            TypeData.NUMERIC -> getRefRange(ref, sex, age).toString()
            TypeData.TEXT -> ref.generateValue
//                QualitativeResultType.parse(ref.generateValue)
//                .takeIf { it != QualitativeResultType.UNKNOWN }
//                ?.displayName ?: ref.generateValue
        }
    }

    fun findAllByServiceParameter(param: ServiceRefRangeRequest): List<ReferenceRangeResponse> {
        val age = param.age
        val sex = param.sex
        val serviceParameters = param.serviceParameters
        val serviceIdParameterIdList = serviceParameters?.map {
            if (it.parameterId != null)
                "${it.serviceId}${it.parameterId}"
            else
                it.serviceId.toString()
        } ?: emptyList()
        val serviceRefRanges =
            serviceRefRangeRepository.findAllByConcatServiceIdAndParameterIdIn(serviceIdParameterIdList)
        val serviceRefRangeMap = serviceRefRanges.associateBy { "${it.serviceId}${it.parameterId}" }
        return serviceParameters?.mapNotNull {
            val ref = serviceRefRangeMap["${it.serviceId}${it.parameterId}"] ?: return@mapNotNull null

            val referenceRange = getReferenceRange(ref, sex, age)
            ReferenceRangeResponse().apply {
                serviceId = it.serviceId
                parameterId = it.parameterId
                this.referenceRange = referenceRange
                unit=ref.unit
            }
        } ?: emptyList()
    }
}
