package vn.vietlife.business.system.ref_range

import org.springframework.stereotype.Service
import vn.vietlife.business.lis.test_result.Gender
import vn.vietlife.business.system.entity.ReferenceRangeValue
import vn.vietlife.business.system.entity.ServiceRefRange
import vn.vietlife.shared.AbnormalFlag
import vn.vietlife.shared.TypeData
import vn.vietlife.utils.exception.ValidationException

@Service
class ServiceRefRangeService(
    val serviceRefRangeRepository: ServiceRefRangeRepository,
) {
    fun getRefRangeServiceParameter(param: RefRangeServiceParameterRequest): List<RefRangeServiceParameterResponse> {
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

            val abnormalFlag = it.value?.let { value ->
                when {
                    ref.typeData != TypeData.NUMERIC -> if (value == ref.generateValue) AbnormalFlag.NORMAL else AbnormalFlag.HIGH
                    ref.typeData == TypeData.NUMERIC && value.toFloatOrNull() != null -> getRefRange(
                        ref, sex, age
                    ).getFlag(value.toFloat())
                    else -> null
                }
            }

            val referenceRange = getReferenceRange(ref, sex, age)
            RefRangeServiceParameterResponse().apply {
                serviceId = it.serviceId
                parameterId = it.parameterId
                typeData = ref.typeData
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
        if (ref.splitData == null)
            throw ValidationException("refRange.splitData.null", "refRange.splitData.null")
        return when {
            ref.splitData == true -> ref.generateRange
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
        }
    }
}
