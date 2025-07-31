package vn.vietlife.outpatientservice.business.lis

import org.modelmapper.ModelMapper
import org.springframework.http.HttpStatus
import vn.vietlife.utils.exception.ValidationException
import vn.vietlife.utils.feign.AdminClient

abstract class AbstractServiceTestResultService(
    val lisServiceResultHeaderService: LisServiceResultHeaderService,
    val modelMapper: ModelMapper,
    private val adminClient: AdminClient
) {
    abstract val serviceGroupCode: String

    fun validationByRegisterOrderNumber(registerOrderNumber: String) {
        val serviceResultHeader = lisServiceResultHeaderService.findByRegisterOrderNumber(
            registerOrderNumber
        )
        val serviceGroupCode = adminClient.getServiceGroupById(serviceResultHeader.serviceGroupId!!).run {
            if (status == HttpStatus.OK.value()) data!!.code else throw ValidationException(
                "ServiceGroup.registerOrderNumber.invalid",
                "ServiceGroup.registerOrderNumber.invalid"
            )
        }
        if (this.serviceGroupCode != serviceGroupCode)
            ValidationException(
                "registerCodeMust is ${this.serviceGroupCode}",
                "registerCodeMust is ${this.serviceGroupCode}"
            )


    }

    fun validationByServiceId(serviceId: Long) {
        val serviceGroupCode = adminClient.getServiceById(serviceId).run {
            if (status == HttpStatus.OK.value()) data!!.serviceGroupCode else throw ValidationException(
                "Service.invalid",
                "Service.invalid"
            )
        }
        if (this.serviceGroupCode != serviceGroupCode)
            ValidationException(
                "Service is ${this.serviceGroupCode}",
                "Service is ${this.serviceGroupCode}"
            )
    }
}