package vn.vietlife.business.system.ref_range

import org.springframework.stereotype.Service
import vn.vietlife.business.lis.test_result.Gender
import vn.vietlife.shared.AbnormalFlag
import vn.vietlife.shared.ResultValueType

@Service
class ServiceRefRangeService(
    val serviceRefRangeRepository: ServiceRefRangeRepository,
) {
    fun getReferenceRangeAndAbnormalFlag(param: ServiceRefRangeRequest): List<ServiceParameterRequest> {
        val age = param.age
        val sex = param.sex
        val serviceParameters = param.serviceParameters
        val serviceIdParameterIdList = serviceParameters?.map {
            "${it.serviceId}${it.parameterId}"
        } ?: emptyList()
        val serviceRefRanges =
            serviceRefRangeRepository.findAllByConcatServiceIdAndParameterIdIn(serviceIdParameterIdList)
        val serviceRefRangeMap = serviceRefRanges.associateBy { "${it.serviceId}${it.parameterId}" }
        return serviceParameters?.map {
            val ref = serviceRefRangeMap["${it.serviceId}${it.parameterId}"]!!
            val range = when {
                !ref.splitData -> ref.generateRange
                age != null && age < 15 -> ref.childRange
                else -> when (Gender.Companion.parse(sex)) {
                    Gender.MALE -> ref.maleRange
                    Gender.FEMALE -> ref.femaleRange
                    else -> ref.generateRange
                }
            }
            val value = it.value
            val abnormalFlag = when {
                ref.typeData != ResultValueType.QUANTITATIVE && value == ref.generateValue -> AbnormalFlag.H
                range != null && ref.typeData == ResultValueType.QUANTITATIVE -> range.getFlag(value!!.toFloat())
                else -> null
            }
            ServiceParameterRequest().apply {
                serviceId = it.serviceId
                parameterId = it.parameterId
                typeDate = ref.typeData
                unit = it.unit
                this.value = it.value
                this.abnormalFlag = abnormalFlag
            }
        } ?: emptyList()

    }


}
