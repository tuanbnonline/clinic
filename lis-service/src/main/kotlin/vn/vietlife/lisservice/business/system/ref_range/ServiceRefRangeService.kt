package vn.vietlife.lisservice.business.system.ref_range

import org.springframework.stereotype.Service
import vn.vietlife.lisservice.business.lab_analyzer.Gender
import vn.vietlife.lisservice.business.entity.ReferenceRangeValue
import vn.vietlife.lisservice.business.entity.ServiceRefRange
import vn.vietlife.core.constant.lis.LisAbnormalFlag
import vn.vietlife.core.constant.lis.LisTypeData
import vn.vietlife.utils.exception.ValidationException
import kotlin.toString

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

            val abnormalFlag = it.value?.let { rawValue ->
                when {
                    ref.typeData != LisTypeData.NUMERIC -> if (rawValue == ref.generateValue) LisAbnormalFlag.NORMAL else LisAbnormalFlag.HIGH
                    ref.typeData == LisTypeData.NUMERIC -> {
                        val value = parseValue(rawValue) ?: return@let null
                        getRefRange(
                            ref, sex, age
                        ).getFlag(value)
                    }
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

    fun parseValue(raw: String): Float? {
        val regex = Regex("""([<>]=?)?\s*([\d.]+)""")
        val match = regex.find(raw) ?: return null
        return match.groupValues[2].toFloatOrNull()
    }


    fun findAllDisplayNameTypeData(): List<Map<String, String>> {
        return LisTypeData.entries.map { entry ->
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
            LisTypeData.NUMERIC -> getRefRange(ref, sex, age).toString()
            LisTypeData.TEXT -> ref.generateValue
        }
    }
}
