package vn.vietlife.lisservice.business.system.service_lab_analyzer

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.utils.payload.BaseResponse
import java.util.*


@RestController
@RequestMapping("/api/v1/service-lab-analyzer")
class ServiceLabAnalyzerController(private val labAnalyzerService: ServiceLabAnalyzerService) {

    @GetMapping
    fun findAllByLabAnalyzerIdAndServiceId(labAnalyzerId: UUID, serviceId: UUID, pageable: Pageable? = null) =
        BaseResponse(labAnalyzerService.findAllByLabAnalyzerIdAndServiceId(labAnalyzerId, serviceId))

    @PostMapping
    fun createOrUpdate(@RequestBody param: List<ServiceLabAnalyzerRequest>) =
        BaseResponse(labAnalyzerService.createOrUpdate(param))
}
