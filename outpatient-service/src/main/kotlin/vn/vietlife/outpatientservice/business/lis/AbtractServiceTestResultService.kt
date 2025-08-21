package vn.vietlife.outpatientservice.business.lis

import org.modelmapper.ModelMapper
import org.springframework.http.HttpStatus
import vn.vietlife.outpatientservice.business.cls.ClsServiceResultHeaderService
import vn.vietlife.utils.exception.ValidationException
import vn.vietlife.utils.feign.AdminClient
import java.util.*

abstract class AbstractServiceTestResultService(
    val clsServiceResultHeaderService: ClsServiceResultHeaderService,
    val modelMapper: ModelMapper,
    private val adminClient: AdminClient
) {
    abstract val serviceGroupCodes: String

    fun validationByRegisterOrderNumber(registerOrderNumber: String) {
        val serviceResultHeader = clsServiceResultHeaderService.findFirstByRegisterOrderNumber(
            registerOrderNumber
        )
        val serviceGroupCode = adminClient.getServiceGroupById(serviceResultHeader.serviceGroupId!!).run {
            if (status == HttpStatus.OK.value()) data!!.code else throw ValidationException(
                "ServiceGroup.registerOrderNumber.invalid",
                "ServiceGroup.registerOrderNumber.invalid"
            )
        }
        if (this.serviceGroupCodes != serviceGroupCode)
            ValidationException(
                "registerCodeMust is ${this.serviceGroupCodes}",
                "registerCodeMust is ${this.serviceGroupCodes}"
            )


    }

    fun validationByServiceId(serviceId: UUID) {
        val serviceGroupCode = adminClient.getServiceById(serviceId).run {
            if (status == HttpStatus.OK.value()) data!!.serviceGroupCode else throw ValidationException(
                "Service.invalid",
                "Service.invalid"
            )
        }
        if (this.serviceGroupCodes != serviceGroupCode)
            ValidationException(
                "Service is ${this.serviceGroupCodes}",
                "Service is ${this.serviceGroupCodes}"
            )
    }
}