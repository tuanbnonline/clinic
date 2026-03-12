package vn.vietlife.adminservice.business.category.dto.response

import com.fasterxml.jackson.annotation.JsonInclude
import java.math.BigDecimal
import java.util.*

@JsonInclude(JsonInclude.Include.NON_NULL)
interface ServicePriceDetailTempFullProjection {
    fun getId(): UUID?
    fun getCspId(): UUID?
    fun getCspName(): String?
    fun getServiceId(): UUID?
    fun getServiceGroupId(): UUID?
    fun getServiceTypeId(): UUID?
    fun getServiceCode(): String?
    fun getServiceName(): String?
    fun getUnitName(): String?
    fun getTypePriceId(): UUID?
    fun getTypePriceName(): String?
    fun getPrice(): BigDecimal?
    fun getNewPrice(): BigDecimal?
}

data class ServicePriceDetailTempFullImpl(
    private var _id: UUID? = null,
    private var _cspId: UUID? = null,
    private var _cspName: String? = null,
    private var _serviceId: UUID? = null,
    private var _serviceGroupId: UUID? = null,
    private var _serviceTypeId: UUID? = null,
    private var _serviceCode: String? = null,
    private var _serviceName: String? = null,
    private var _unitName: String? = null,
    private var _typePriceId: UUID? = null,
    private var _typePriceName: String? = null,
    private var _price: BigDecimal? = BigDecimal.ZERO,
    private var _newPrice: BigDecimal? = BigDecimal.ZERO,
) : ServicePriceDetailTempFullProjection {

    constructor(dto: ServicePriceDetailFullDTO) : this(
        _id = dto.id,
        _cspId = dto.cspId,
        _cspName = dto.cspName,
        _serviceId = dto.serviceId,
        _serviceGroupId = dto.serviceGroupId,
        _serviceTypeId = dto.serviceTypeId,
        _serviceCode = dto.serviceCode,
        _serviceName = dto.serviceName,
        _unitName = dto.unitName,
        _typePriceId = dto.typePriceId,
        _typePriceName = dto.typePriceName,
        _price = dto.price,
        _newPrice = dto.price,
    ) {
    }


    override fun getId() = _id
    override fun getCspId() = _cspId
    override fun getCspName() = _cspName
    override fun getServiceId() = _serviceId
    override fun getServiceGroupId() = _serviceGroupId

    override fun getServiceTypeId() = _serviceTypeId

    override fun getServiceCode() = _serviceCode
    override fun getServiceName() = _serviceName
    override fun getUnitName() = _unitName
    override fun getTypePriceId() = _typePriceId
    override fun getTypePriceName() = _typePriceName
    override fun getPrice(): BigDecimal = _price ?: BigDecimal.ZERO
    override fun getNewPrice(): BigDecimal = _newPrice ?: BigDecimal.ZERO


}
