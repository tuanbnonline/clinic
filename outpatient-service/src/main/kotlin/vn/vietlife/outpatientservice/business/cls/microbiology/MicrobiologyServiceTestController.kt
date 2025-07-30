package vn.vietlife.outpatientservice.business.cls.microbiology

import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/lab-test-result/microbiology")
class MicrobiologyServiceTestController(//XN Vi Sinh
    val microbiologyServiceTestService: MicrobiologyServiceTestService
) {

    @GetMapping("/{registerOrderNumber}/detail/{serviceId}")
    fun findDetailTestResultByRegisterOrderNumber(
        @PathVariable registerOrderNumber: String,
        @PathVariable serviceId: Long,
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
        @PathVariable serviceId: Long,
        @RequestBody param: MicrobiologyServiceTestRequest
    ): BaseResponse {
        return BaseResponse(microbiologyServiceTestService.save(registerOrderNumber, serviceId, param))
    }

    //Xac nhan ket qua
    @PutMapping("/{registerOrderNumber}/confirm/{serviceId}")
    fun confirmResult(
        @PathVariable registerOrderNumber: String,
        @PathVariable serviceId: Long,
    ): BaseResponse {
        return BaseResponse(microbiologyServiceTestService.confirmResult(registerOrderNumber, serviceId))
    }

    //tra ket qua
    @PutMapping("/{registerOrderNumber}/delivery")
    fun deliveryResult(
        @PathVariable registerOrderNumber: String
    ): BaseResponse {
        return BaseResponse(microbiologyServiceTestService.deliveryResult(registerOrderNumber))
    }
}
