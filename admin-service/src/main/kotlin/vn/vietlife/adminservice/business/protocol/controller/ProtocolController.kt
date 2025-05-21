package vn.vietlife.adminservice.business.protocol.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.protocol.dto.request.ProtocolConfigSurveyQuestionDTO
import vn.vietlife.adminservice.business.protocol.entity.Protocol
import vn.vietlife.adminservice.business.protocol.entity.ProtocolConfig
import vn.vietlife.adminservice.business.protocol.service.ProtocolConfigService
import vn.vietlife.adminservice.business.protocol.service.ProtocolService
import vn.vietlife.adminservice.business.protocol.service.ProtocolServicesService
import vn.vietlife.adminservice.business.protocol.service.ProtocolSurveyService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/protocol")
internal class ProtocolController(
    private val protocolService: ProtocolService,
    private val protocolConfigService: ProtocolConfigService,
    private val protocolSurveyService: ProtocolSurveyService,
    private val protocolServicesService: ProtocolServicesService
) {
    @GetMapping("/search")
    fun search(
        searchModel: SearchModel,
        pageable: Pageable = Pageable.ofSize(10)
    ) = BaseResponse(protocolService.searchCommon(searchModel, pageable))

    @GetMapping("/{protocolId}")
    fun getById(@PathVariable protocolId: Long) = BaseResponse(protocolService.getById(protocolId))

    @GetMapping("/active")
    fun getAllActive() = BaseResponse(protocolService.getAllActive())

    @GetMapping("/by-specialty")
    fun getBySpecialty(specialtyId: Long) = BaseResponse(protocolService.getBySpecialty(specialtyId))

    @GetMapping("/by-type")
    fun getByType(typeId: Long) = BaseResponse(protocolService.getByType(typeId))

    @PostMapping
    fun createProtocol(@RequestBody entity: Protocol): BaseResponse {
        return BaseResponse(protocolService.create(entity))
    }

    @PutMapping("/{protocolId}")
    fun updateProtocol(@PathVariable protocolId: Long, @RequestBody entity: Protocol): BaseResponse {
        return BaseResponse(protocolService.update(protocolId, entity))
    }

    @DeleteMapping("/{protocolId}")
    fun deleteProtocol(@PathVariable protocolId: Long): BaseResponse {
        return BaseResponse(protocolService.deleteById(protocolId))
    }

    @GetMapping("/{protocolId}/configs")
    fun getByProtocol(@PathVariable protocolId: Long) = BaseResponse(protocolConfigService.getByProtocol(protocolId))

    @PostMapping("/{protocolId}/config")
    fun createProtocolConfig(@RequestBody protocolConfig: ProtocolConfig): BaseResponse {
        return BaseResponse(protocolConfigService.create(protocolConfig))
    }

    @PutMapping("/{protocolId}/config/{protocolConfigId}")
    fun updateProtocolConfig(
        @PathVariable protocolId: Long,
        @PathVariable protocolConfigId: Long,
        @RequestBody protocolConfig: ProtocolConfig
    ): BaseResponse {
        return BaseResponse(protocolConfigService.update(protocolConfigId, protocolConfig))
    }

    @DeleteMapping("/{protocolId}/config/{protocolConfigId}")
    fun deleteProtocolConfig(
        @PathVariable protocolId: Long,
        @PathVariable protocolConfigId: Long,
    ): BaseResponse {
        return BaseResponse(protocolConfigService.deleteById(protocolConfigId))
    }

    @GetMapping("/{protocolId}/mapping-survey")
    fun getProtocolSurvey(@PathVariable protocolId: Long) =
        BaseResponse(protocolSurveyService.getByProtocolSurvey(protocolId))

    @PostMapping("/{protocolId}/mapping-survey/{surveyId}")
    fun saveProtocolSurveys(
        @PathVariable protocolId: Long,
        @PathVariable surveyId: Long,
        @RequestBody protocolConfigSurveyQuestions: List<ProtocolConfigSurveyQuestionDTO>
    ) = BaseResponse(protocolSurveyService.saveConfigQuestion(protocolId, surveyId, protocolConfigSurveyQuestions))

    @GetMapping("/{protocolId}/mapping-service")
    fun getProtocolServices(@PathVariable protocolId: Long) =
        BaseResponse(protocolServicesService.getByProtocolServices(protocolId))

    @PostMapping("/{protocolId}/mapping-service")
    fun saveProtocolServices(
        @PathVariable protocolId: Long,
        speciality: Long,
        @RequestBody serviceIds: List<Long>
    ) = BaseResponse(protocolServicesService.saveProtocolServices(protocolId, speciality, serviceIds))
}
