package vn.vietlife.logservice.log_action_config

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.logservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse
import java.util.UUID

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/log-action-config")
class LogActionConfigController(private val logActionConfigService: LogActionConfigService) {

//    @GetMapping("/search")
//    fun search(searchModel: SearchModel, pageable: Pageable): Any {
//        return BaseResponse(logActionConfigService.search(searchModel, pageable))
//    }

    @GetMapping("/{logActionConfigId}")
    fun getByLogActionConfigId(@PathVariable logActionConfigId: UUID): Any {
        return BaseResponse(logActionConfigService.getById(logActionConfigId))
    }

    @PatchMapping("/{logActionConfigId}")
    fun update(@PathVariable logActionConfigId: UUID, @RequestBody request: LogActionConfigRequest): Any {
        return BaseResponse(logActionConfigService.update(logActionConfigId, request))
    }

    @PostMapping("/enableTrace")
    fun enableTrace(@RequestBody logActionConfigIds: List<UUID>): Any {
        return BaseResponse(logActionConfigService.enableTrace(logActionConfigIds))
    }

    @PostMapping("/disableTrace")
    fun disableTrace(@RequestBody logActionConfigIds: List<UUID>): Any {
        return BaseResponse(logActionConfigService.disableTrace(logActionConfigIds))
    }
}