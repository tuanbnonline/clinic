package vn.vietlife.outpatientservice.business.lis.microbiology

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/lis-test-result/microbiology")
class MicrobiologyServiceTestController(//XN Vi Sinh
    val microbiologyServiceTestService: MicrobiologyServiceTestService
) {

    @GetMapping("/{registerOrderNumber}/detail/{serviceId}")
    fun findDetailTestResultByRegisterOrderNumber(
        @PathVariable registerOrderNumber: String,
        @PathVariable serviceId: UUID,
    ): BaseResponse {
        return BaseResponse(
            microbiologyServiceTestService.findDetailByRegisterOrderNumber(
                registerOrderNumber,
                serviceId
            )
        )
    }


    @PostMapping("/{registerOrderNumber}/file")
    fun attachFile(
        @PathVariable registerOrderNumber: String, @RequestParam("file") fileAttach: MultipartFile
    ): BaseResponse {
        return BaseResponse(microbiologyServiceTestService.attachFile(registerOrderNumber, fileAttach))
    }

    //Luu tam
    @PutMapping("/{registerOrderNumber}/detail/{serviceId}")
    fun saveTestResult(
        @PathVariable registerOrderNumber: String,
        @PathVariable serviceId: UUID,
        @RequestBody param: MicrobiologyServiceTestRequest
    ): BaseResponse {
        return BaseResponse(microbiologyServiceTestService.save(registerOrderNumber, serviceId, param))
    }

    //Xac nhan ket qua
    @PutMapping("/{registerOrderNumber}/confirm/{serviceId}")
    fun confirmResult(
        @PathVariable registerOrderNumber: String,
        @PathVariable serviceId: UUID,
    ): BaseResponse {
        return BaseResponse(microbiologyServiceTestService.confirmResult(registerOrderNumber, serviceId))
    }

    //tra ket qua
    @PutMapping("/{registerOrderNumber}/delivery")
    fun deliveryResult(
        @PathVariable registerOrderNumber: String
    ) {
        microbiologyServiceTestService.deliveryResult(registerOrderNumber)
    }
}
