package vn.vietlife.lisservice.business.service

import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.constant.lis.LisAbnormalFlag
import vn.vietlife.core.constant.lis.LisTypeData
import vn.vietlife.lisservice.business.dto.*
import vn.vietlife.lisservice.business.entity.ReferenceRangeValue
import vn.vietlife.lisservice.business.entity.ServiceAnalyzerRefRange
import vn.vietlife.lisservice.business.lab_analyzer.Gender
import vn.vietlife.lisservice.business.repository.ServiceAnalyzerRefRangeRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.exception.NotFoundException
import vn.vietlife.utils.exception.OperationException
import vn.vietlife.utils.exception.ValidationException
import vn.vietlife.utils.feign.common.AdminClient
import vn.vietlife.utils.feign.dto.response.MachineFeignResponse
import vn.vietlife.utils.feign.dto.response.ServiceParameterTypeDataFeignRequest
import java.util.*

@Service
class ServiceAnalyzerRefRangeService(
    val serviceAnalyzerRefRangeRepository: ServiceAnalyzerRefRangeRepository,
    val adminClient: AdminClient,
    val modelMapper: ModelMapper,
    val requestUtils: RequestUtils
) {
    @Transactional
    fun createOrUpdate(param: ServiceParameterAnalyzerRefRequest) {
        val serviceParameterRequest = mutableMapOf(
            "id" to param.parameterId,
            param::serviceId.name to param.serviceId,
            param::parameterCode.name to param.parameterCode,
            param::parameterName.name to param.parameterName,
            param::typeData.name to param.typeData,
            param::orderNum.name to param.orderNum,
            "siteId" to requestUtils.getSiteId(),
            param::isActive.name to param.isActive,
        )

        val serviceParameter =
            adminClient.createOrUpdateServiceParameter(serviceParameterRequest).run {
                if (status == HttpStatus.OK.value()) data
                else throw OperationException("serviceParameter.createFailed", "Tạo tham số dịch vụ thất bại")
            }

        var machines = mapOf<UUID?, MachineFeignResponse>()

        if (param.labAnalyzerIds != null && (param.labAnalyzerIds as List<UUID>).isNotEmpty()) {
            machines = (adminClient.getAllMachineById(param.labAnalyzerIds!!).let { if (it.status == 200) it.data else emptyList() } ?: emptyList())
                .associateBy {
                    it.id
                }
        }

        val refs = if (param.id == null) {
            param.labAnalyzerIds!!.map {
                modelMapper.map(param, ServiceAnalyzerRefRange::class.java).apply {
                    labAnalyzerId = it
                    parameterId = serviceParameter!!.id!!

                    siteId = machines.get(it)?.siteId ?: requestUtils.getSiteId()
                }
            }
        } else {
            val ref =
                serviceAnalyzerRefRangeRepository.findById(
                    param.id!!
                ).get()
            modelMapper.map(param, ref)
            listOf(ref)
        }

        serviceAnalyzerRefRangeRepository.saveAllAndFlush(refs)
    }

    fun getAbnormalFlagServiceParameter(param: PatientTestResultRequest): List<AbnormalFlagTestResultResponse> {
        val age = param.age
        val sex = param.sex
        val testResults = param.testResults
        val parameterIds = testResults!!.map {
            it.parameterId!!
        }.toTypedArray()
        val serviceIds = testResults.map {
            it.serviceId!!
        }.toTypedArray()

        val serviceRefRanges =
            serviceAnalyzerRefRangeRepository.findAllByLabAnalyzerIdAndUnnestParameterIdAndServiceIdIn(
                param.labAnalyzerId!!, parameterIds, serviceIds
            )
        val typeDataMap = adminClient.getAllTypeDataByUnnestParameterIdAndServiceIdIn(
            ServiceParameterTypeDataFeignRequest().apply {
                this.parameterIds = parameterIds
                this.serviceIds = serviceIds
            }
        ).run {
            if (status != HttpStatus.OK.value())
                throw ValidationException(
                    "getAllTypeDataByUnnestParameterIdAndServiceIdIn.failed",
                    "Có lỗi khi lấy thông tin chỉ tiêu."
                )
            data!!
        }.associate { it.parameterId!! to it.typeData }

        val serviceRefRangeMap = serviceRefRanges.associateBy { "${it.serviceId}${it.parameterId}" }
        return testResults.mapNotNull {
            val ref = serviceRefRangeMap["${it.serviceId}${it.parameterId}"] ?: return@mapNotNull null
            val typeData = typeDataMap[it.parameterId]!!
            val abnormalFlag = it.resultValue?.let { rawValue ->
                when {
                    typeData != LisTypeData.NUMERIC -> if (rawValue == ref.generateValue) LisAbnormalFlag.NORMAL else LisAbnormalFlag.HIGH
                    typeData == LisTypeData.NUMERIC -> {
                        val value = parseValue(rawValue) ?: return@let null
                        getRefRange(
                            ref, sex, age
                        ).getFlag(value)
                    }

                    else -> null
                }
            }

            val referenceRange = getReferenceRange(typeData, ref, sex, age)
            AbnormalFlagTestResultResponse().apply {
                serviceId = it.serviceId
                parameterId = it.parameterId
                this.typeData = typeData
                this.resultValue = it.resultValue
                unit = ref.unit
                this.referenceRange = referenceRange
                this.abnormalFlag = abnormalFlag
            }
        }
    }

    fun parseValue(raw: String): Float? {
        val regex = Regex("""([<>]=?)?\s*([\d.]+)""")
        val match = regex.find(raw) ?: return null
        return match.groupValues[2].toFloatOrNull()
    }

    fun getRefRange(ref: ServiceAnalyzerRefRange, sex: String?, age: Int?): ReferenceRangeValue {
        if (ref.splitData == null) throw ValidationException(
            "refRange.splitData.null",
            "splitData của refRange không được null"
        )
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

    fun getReferenceRange(typeData: LisTypeData, ref: ServiceAnalyzerRefRange, sex: String?, age: Int?): String? {
        return when (typeData) {
            LisTypeData.NUMERIC -> getRefRange(ref, sex, age).toString()
            LisTypeData.TEXT -> ref.generateValue
        }
    }

    fun getAllByServiceId(
        serviceId: UUID,
        labAnalyzerIds: List<UUID>,
        pageable: Pageable
    ): Page<ServiceParameterAnalyzerRefResponse> {
        val refPage = serviceAnalyzerRefRangeRepository.findAllByServiceIdAndSiteId(
            serviceId,
            labAnalyzerIds,
            requestUtils.getSiteId()!!,
            pageable
        )
        val content = refPage.content
        val parameterIds = content.map { it.parameterId!! }.toSet()
        val labAnalyzerIds = content.map { it.labAnalyzerId!! }.toSet()
        val labAnalyzerMap = adminClient.getAllMachineById(labAnalyzerIds).run {
            if (status != HttpStatus.OK.value())
                throw ValidationException("getAllMachine.failed", "Có lỗi khi lấy thông tin máy CodeLis MXN.")
            data!!
        }.associateBy { it.id }
        val serviceParameterMap = adminClient.getAllServiceParameterByIdIn(parameterIds).run {
            if (status != HttpStatus.OK.value())
                throw ValidationException("getAllServiceParameterByIdIn.failed", "Có lỗi khi lấy chỉ tiêu.")
            data!!
        }.associateBy { it.id!! }

        val newContent = content.map {
            modelMapper.map(it, ServiceParameterAnalyzerRefResponse::class.java).apply {
                val sp = serviceParameterMap[it.parameterId]
                parameterCode = sp?.parameterCode
                parameterName = sp?.parameterName
                typeData = sp?.typeData
                orderNum = sp?.orderNum
                code = labAnalyzerMap[it.labAnalyzerId]?.code
                machineName = labAnalyzerMap[it.labAnalyzerId]?.name
            }
        }
        return PageImpl(newContent, pageable, refPage.totalElements)
    }

    fun getAllAnalyzerByServiceId(serviceId: UUID, pageable: Pageable): Page<AnalyzerProjection> {
        return serviceAnalyzerRefRangeRepository.findAllAnalyzerByServiceIdIn(
            listOf(serviceId),
            requestUtils.getSiteId()!!,
            pageable
        )
    }

    fun getAllAnalyzerByServiceIdIn(serviceIds: List<UUID>, pageable: Pageable): Page<AnalyzerProjection> {
        return serviceAnalyzerRefRangeRepository.findAllAnalyzerByServiceIdIn(
            serviceIds,
            requestUtils.getSiteId()!!,
            pageable
        )
    }

    @Transactional
    fun softDeleteByServiceAnalyzerRefId(serviceAnalyzerRefId: UUID) {
        val ref = serviceAnalyzerRefRangeRepository.findById(serviceAnalyzerRefId)
            .orElseThrow { NotFoundException(" serviceAnalyzerRefRange.notFound", "Không tìm thấy tham chiếu") }
        serviceAnalyzerRefRangeRepository.softDeleteById(serviceAnalyzerRefId)
        val count = serviceAnalyzerRefRangeRepository.countByParameterId(ref.parameterId!!)
        if (count == 0L)
            adminClient.softDeleteAllServiceParameterByIds(listOf(ref.parameterId!!))

    }

    fun getAllHostCodeByServiceIdAndLabAnalyzerId(
        serviceId: UUID,
        labAnalyzerId: UUID,
        pageable: Pageable
    ): Page<ParameterHostCodeProjection> {
        return serviceAnalyzerRefRangeRepository.findAllHostCodeByServiceIdAndLabAnalyzerId(
            serviceId,
            labAnalyzerId,
            pageable
        )
    }

    @Transactional
    fun updateHostCode(param: List<ParameterHostCodeRequest>) {
        val ids = param.map { it.serviceAnalyzerRefId!! }
        val paramMap = param.associate { it.serviceAnalyzerRefId!! to it.hostCode }
        serviceAnalyzerRefRangeRepository.findAllById(ids).forEach {
            it.hostCode = paramMap[it.id]
        }
    }

    fun getAllRefRangePatientByLabAnalyzerIdAndServiceIdIn(
        sex: String,
        age: Int,
        labAnalyzerId: UUID,
        serviceIds: List<UUID>
    ): List<ServiceAnalyzerRefPatientResponse> {
        val refRanges =
            serviceAnalyzerRefRangeRepository.findAllByLabAnalyzerIdAndServiceIdIn(labAnalyzerId, serviceIds)
        val parameterIds = refRanges.map { it.parameterId!! }
        val serviceParameterMap = adminClient.getAllServiceParameterByIdIn(parameterIds)
            .run {
                if (status != HttpStatus.OK.value())
                    throw ValidationException(
                        "getAllTypeDataByUnnestParameterIdAndServiceIdIn.failed",
                        "Có lỗi khi lấy thông tin chỉ tiêu."
                    )
                data!!
            }.associateBy { it.id!! }

        return refRanges.map {
            modelMapper.map(it, ServiceAnalyzerRefPatientResponse::class.java).apply {
                val sp = serviceParameterMap[it.parameterId]!!
                typeData = sp.typeData
                parameterCode = sp.parameterCode
                parameterName = sp.parameterName
                referenceRange = getReferenceRange(sp.typeData!!, it, sex, age)
                orderNum = sp.orderNum
            }
        }.sortedBy { it.orderNum }

    }

}