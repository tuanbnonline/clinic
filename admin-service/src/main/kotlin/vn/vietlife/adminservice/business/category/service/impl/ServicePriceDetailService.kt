package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.adminservice.business.category.dto.request.*
import vn.vietlife.adminservice.business.category.dto.response.ServicePriceCurrentServiceResponse
import vn.vietlife.adminservice.business.category.dto.response.ServicePriceCurrentServiceTypeServiceGroupResponse
import vn.vietlife.adminservice.business.category.dto.response.ServicePriceDetailFullDTO
import vn.vietlife.adminservice.business.category.dto.response.ServicePriceDetailTempFullProjection
import vn.vietlife.adminservice.business.category.entity.ServicePriceDetail
import vn.vietlife.adminservice.business.category.entity.ServicePriceDetailTemp
import vn.vietlife.adminservice.business.category.exception.ServicePriceNotFoundException
import vn.vietlife.adminservice.business.category.repository.ServicePriceDetailRepository
import vn.vietlife.adminservice.business.category.repository.ServicePriceRepository
import vn.vietlife.core.constant.admin.ServicePriceDetailModifiedStatus
import vn.vietlife.utils.RequestUtils
import java.math.BigDecimal
import java.util.*

@Service
@Transactional
class ServicePriceDetailService(
    private val repository: ServicePriceDetailRepository,
    private val servicePriceRepository: ServicePriceRepository,
    private val objectMapper: ObjectMapper,
    private val servicePriceHistoryService: ServicePriceHistoryService,
    private val servicePriceDetailTempService: ServicePriceDetailTempService,
    private val requestUtils: RequestUtils,
    private val modelMapper: ModelMapper,
) {

    //Search o bang tam
    fun search(
        dto: SearchServicePriceDetailRequestDTO,
        pageable: Pageable = Pageable.unpaged(),
    ): Map<UUID?, Map<UUID?, List<BigDecimal?>>> {
        //Lay gia hien tai o bang detail, lay gia moi o bang detail temp
        val rs = servicePriceDetailTempService.searchFull(dto, pageable).content
        return rs.groupBy { it.serviceId }
            .mapValues { (_, list) ->
                list.associate { it.typePriceId to listOf(it.price ?: BigDecimal.ZERO, it.newPrice ?: BigDecimal.ZERO) }
            }
    }

    //Truong hop xem lai bang gia da phe duyet
    //Tra ve matrix[serviceId][priceTypeId] = price
    //Lay tu bang servicePriceHistory
    fun viewHistory(
        request: SearchServicePriceDetailRequestDTO,
        pageable: Pageable,
    ): Map<UUID?, Map<UUID?, List<Double>?>> {
        val rs = servicePriceHistoryService.searchFull(request, pageable).content
        return rs.groupBy { it.serviceId }
            .mapValues { (_, list) ->
                list.associate { it.typePriceId to listOf(it.price ?: 0.0) }
            }
    }

    //Chi luu vao bang tam
    fun save(dto: ServicePriceDetailRequestDTO): MutableList<ServicePriceDetailTemp> {
        return servicePriceDetailTempService.save(dto)
    }

    //Chi luu vao bang tam
    fun saveV2(dto: ServicePriceDetailRequestV2): List<ServicePriceDetailTemp>? {
        return servicePriceDetailTempService.saveV2(dto)
    }

    //Chi luu vao bang tam
    fun saveV3(dto: ServicePriceDetailRequestV3): List<ServicePriceDetailTemp?> {
        return servicePriceDetailTempService.saveV3(dto)
    }

    //Th chua ap dung
    fun searchV2(
        request: SearchServicePriceDetailRequestDTO,
        pageable: Pageable,
    ): Page<ServicePriceDetailTempFullProjection> {

        //Lọc dịch vụ theo groupServiceId
        //Tìm giá hiện tại, trong bảng detail
        //Tìm giá mới trong bang temp_detail
        return servicePriceDetailTempService.searchFullV2(request, pageable)
    }

    //Th chưa áp dụng
    fun searchV3(
        request: SearchServicePriceDetailRequestDTO,
        pageable: Pageable,
    ): Page<ServicePriceDetailTempFullProjection> {

        return servicePriceRepository.findById(request.cspId)
            .orElseThrow { ServicePriceNotFoundException("notFound", "Không tìm thấy bảng giá") }
            .run {
                when (servicePriceDetailModifiedStatus) {
                    //Ktra trạng thái detailModified, nếu là new thì lấy thông tin bảng giá hiện tại của site với loại giá

                    ServicePriceDetailModifiedStatus.NEW -> {
                        val version =
                            servicePriceRepository.findCurrentVersionBySiteIdAndPriceTypeAndIsActiveAndIsDeleted(
                                siteId!!, priceType!!
                            )
                        if (version <= 0) {
                            searchV2(request, pageable)
                        } else {
                            val services = searchCurrent(
                                SearchServicePriceDetailCurrentRequest(
                                    siteId = this.siteId,
                                    typePriceId = this.priceType,
                                    serviceTypeId = request.serviceTypeId,
                                    serviceGroupId = request.serviceGroupId,
                                    serviceName = request.serviceName,
                                ), pageable
                            )
                            services.map { modelMapper.map(it, ServicePriceDetailTempFullProjection::class.java) }
                        }
                    }


                    //Nếu là modified thì làm như hiện tại
                    //Lọc dịch vụ theo groupServiceId
                    //Tìm giá hiện tại, trong bảng detail
                    //Tìm giá mới trong bang temp_detail
                    ServicePriceDetailModifiedStatus.MODIFIED -> servicePriceDetailTempService.searchFullV3(
                        request,
                        pageable
                    )
                }
            }


    }

    fun searchHistoryV2(
        request: SearchServicePriceDetailRequestDTO,
        pageable: Pageable,
    ): Page<*> {
        val csp = servicePriceRepository.findById(request.cspId)
            .orElseThrow { ServicePriceNotFoundException("notFound", "Service price not found") }
        return if (csp.isActive || csp.version != null) {
            //TH đã áp dụng và đang áp dụng
            servicePriceHistoryService.searchFullV2(request, pageable)
        } else {
            //TH chưa áp dụng
            searchV2(request, pageable)
        }
    }

    fun getPriceByServiceIdAndPriceTypeId(serviceId: UUID, priceTypeId: UUID): ServicePriceDetail? {
        return repository.findFirstByServiceIdAndTypePriceIdAndSiteId(
            serviceId,
            priceTypeId,
            requestUtils.getSiteId()!!
        )
    }

    fun getServicePriceDetail(registerServiceId: UUID, serviceId: UUID): ServicePriceDetail? {
        return repository.findByRegisterServiceIdAndServiceId(
            registerServiceId,
            serviceId,
            requestUtils.getSiteId()!!
        )
    }

    fun getByService(serviceId: UUID) = repository.findByServiceId(requestUtils.getSiteId()!!, serviceId)
    fun searchCurrent(
        searchModel: SearchServicePriceDetailCurrentRequest,
        pageable: Pageable,
    ): Page<ServicePriceDetailFullDTO> {
        return repository.searchCurrent(searchModel, pageable)
    }

    fun getAllServiceTypeServiceGroupCurrent(searchModel: SearchServicePriceDetailCurrentRequest): List<ServicePriceCurrentServiceTypeServiceGroupResponse> {
        return repository.getAllServiceTypeServiceGroupCurrent(searchModel)
    }

    fun getAllServices(searchModel: SearchServicePriceDetailRequestDTO): List<ServicePriceCurrentServiceResponse> {
        servicePriceRepository.findById(searchModel.cspId)
            .orElseThrow { ServicePriceNotFoundException("notFound", "Không tìm thấy bảng giá.") }
            .run {
                when (servicePriceDetailModifiedStatus) {
                    //Nghĩa là bảng giá mới tạo, chưa lưu detail, -> Lấy dịch vụ ở bảng giá hiện tại
                    ServicePriceDetailModifiedStatus.NEW -> TODO()
                    //Nghĩa là bảng giá đã chỉnh sửa detail -> Lấy dịch vụ ở bảng giá temp
                    ServicePriceDetailModifiedStatus.MODIFIED -> TODO()
                }

            }

        return repository.getAllServices(searchModel)
    }
}
