package vn.vietlife.business.system.service_lab_analyzer

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.utils.payload.BaseResponse
import java.util.*


@RestController
@RequestMapping("/api/v1/service-lab-analyzer")
class ServiceLabAnalyzerController(private val labAnalyzerService: ServiceLabAnalyzerService) {

    @GetMapping
    fun findAllByLabAnalyzerIdAndServiceId(labAnalyzerId: UUID, serviceId: UUID, pageable: Pageable? = null): Any {
        return BaseResponse(labAnalyzerService.findAllByLabAnalyzerIdAndServiceId(labAnalyzerId, serviceId))
    }

    @PostMapping
    fun createOrUpdate(@RequestBody param: List<ServiceLabAnalyzerRequest>): Any {
        return BaseResponse(labAnalyzerService.createOrUpdate(param))
    }

}
