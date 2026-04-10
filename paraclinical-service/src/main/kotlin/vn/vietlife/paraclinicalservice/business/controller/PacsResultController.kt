package vn.vietlife.paraclinicalservice.business.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.paraclinicalservice.business.service.PacsResultService
import vn.vietlife.paraclinicalservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("$ENDPOINT_PREFIX/pacs-result")
class PacsResultController(
    val pacsResultService: PacsResultService
) {

    @GetMapping("detail/{pacsCode}")
    fun getResultByPacsCode(@PathVariable pacsCode: String) = BaseResponse(
        pacsResultService.findByPacsCode(pacsCode)
    )
}