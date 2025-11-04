package vn.vietlife.utils.log

import org.apache.logging.log4j.LogManager
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.utils.payload.BaseResponse


@RestController
@RequestMapping("/api/v1/log4j2")
class DynamicLog4j2Controller(private val dynamicLog4j2Service: DynamicLog4j2Service) {
    val logger = LogManager.getLogger(DynamicLog4j2Controller::class.java)
    @PostMapping("/enable-file-log")
    fun enableFileLog(@RequestBody dynamicLogRequest: DynamicLogRequest): Any {
        return BaseResponse(dynamicLog4j2Service.enableFileLoggingForClass(dynamicLogRequest))
    }

    @PostMapping("/disable-file-log")
    fun disableFileLog(@RequestBody dynamicLogRequest: DynamicLogRequest): Any {
        return BaseResponse(dynamicLog4j2Service.disableFileLoggingForClass(dynamicLogRequest))
    }

    @PostMapping("/test")
    fun ok() {
        logger.error("OK")
    }
}