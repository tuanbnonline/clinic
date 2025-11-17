package vn.vietlife.adminservice.business.protocol.dto.response

import vn.vietlife.adminservice.business.category.entity.CustomerPriceService
import vn.vietlife.adminservice.business.category.entity.Service
import vn.vietlife.adminservice.business.category.entity.ServiceDept
import vn.vietlife.adminservice.business.category.entity.ServicePriceDetail
import vn.vietlife.adminservice.business.protocol.entity.ServiceComboDetail
import vn.vietlife.adminservice.business.protocol.entity.ServiceTemplateDetail
import vn.vietlife.utils.feign.dto.response.PatientWaitingServiceFeignResponse
import java.math.BigDecimal
import java.util.*

data class PrescribedServiceDTO(
    var serviceId: UUID? = null,
    var serviceCode: String? = null,
    var serviceName: String? = null,
    var serviceGroupId: UUID? = null,
    var priceTypeId: UUID? = null,
    var price: BigDecimal? = null,
    var quantity: Int? = null,
    var isDefault: Boolean? = null,
    var departmentId: UUID? = null,
    var prices: List<PrescribedServicePriceResponse>? = ArrayList(),
    var departments: List<PatientWaitingServiceFeignResponse?> = ArrayList()
) {
    constructor(
        service: Service?,
        serviceComboDetail: ServiceComboDetail?,
        serviceDept: ServiceDept?,
    ) : this(
        serviceId = service?.id,
        serviceCode = service?.code,
        serviceName = service?.name,
        serviceGroupId = service?.serviceGroupId,
        price = serviceComboDetail?.priceCombo?.toBigDecimal(),
        quantity = serviceComboDetail?.quantity,
        departmentId = serviceDept?.deptId
    )

    constructor(
        service: Service?,
        servicePriceDetail: ServicePriceDetail?,
        serviceTemplateDetail: ServiceTemplateDetail?,
        serviceDept: ServiceDept?,
        customerPriceService: CustomerPriceService?
    ) : this(
        serviceId = service?.id,
        serviceCode = service?.code,
        serviceName = service?.name,
        serviceGroupId = service?.serviceGroupId,
        priceTypeId = customerPriceService?.priceType,
        price = servicePriceDetail?.price,
        quantity = serviceTemplateDetail?.quantity,
        isDefault = customerPriceService?.isDefault,
        departmentId = serviceDept?.deptId
    )
}

data class PrescribedServicePriceResponse(
    val priceTypeId: UUID? = null,
    val price: BigDecimal? = null,
    val isDefault: Boolean? = null,
)