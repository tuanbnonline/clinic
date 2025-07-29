package vn.vietlife.outpatientservice.business.cls.pathology

import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/lab-test-result/pathology")
class PathologyServiceTestController(//XN Giai Phau Benh
    val pathologyServiceTestService: PathologyServiceTestService
) {

    @GetMapping("/{registerOrderNumber}/detail/{serviceId}")
    fun findDetailTestResultByRegisterOrderNumber(
        @PathVariable registerOrderNumber: String,
        @PathVariable serviceId: Long,
    ): BaseResponse {
        return BaseResponse(
            pathologyServiceTestService.findDetailByRegisterOrderNumberAndServiceId(
                registerOrderNumber, serviceId
            )
        )
    }


    @PostMapping("/{registerOrderNumber}/file/{serviceId}")
    fun attachFile(
        @PathVariable registerOrderNumber: String,
        @PathVariable serviceId: Long,
        @RequestParam("file") fileAttach: MultipartFile
    ): BaseResponse {
        return BaseResponse(pathologyServiceTestService.attachFile(registerOrderNumber, fileAttach))
    }

    //Luu tam
    @PutMapping("/{registerOrderNumber}/detail/{serviceId}")
    fun saveTestResult(
        @PathVariable registerOrderNumber: String,
        @PathVariable serviceId: Long,
        @RequestBody param: ClsPathologyServiceTestRequest
    ): BaseResponse {
        return BaseResponse(pathologyServiceTestService.save(registerOrderNumber, serviceId, param))
    }

    //Xac nhan ket qua
    @PutMapping("/{registerOrderNumber}/confirm/{serviceId}")
    fun confirmResult(
        @PathVariable registerOrderNumber: String,
        @PathVariable serviceId: Long
    ): BaseResponse {
        return BaseResponse(pathologyServiceTestService.confirmResult(registerOrderNumber, serviceId))
    }

    //tra ket qua
    @PutMapping("/{registerOrderNumber}/delivery")
    fun deliveryResult(
        @PathVariable registerOrderNumber: String,
    ): BaseResponse {
        return BaseResponse(pathologyServiceTestService.deliveryResult(registerOrderNumber))
    }
}
