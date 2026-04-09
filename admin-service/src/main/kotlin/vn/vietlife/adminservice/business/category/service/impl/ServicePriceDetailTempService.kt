package vn.vietlife.adminservice.business.category.service.impl

import jakarta.persistence.EntityManager
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.adminservice.business.category.dto.request.SearchServicePriceDetailRequestDTO
import vn.vietlife.adminservice.business.category.dto.request.ServicePriceDetailRequestDTO
import vn.vietlife.adminservice.business.category.dto.request.ServicePriceDetailRequestV2
import vn.vietlife.adminservice.business.category.dto.request.ServicePriceDetailRequestV3
import vn.vietlife.adminservice.business.category.dto.response.ServicePriceDetailTempFullDTO
import vn.vietlife.adminservice.business.category.dto.response.ServicePriceDetailTempFullProjection
import vn.vietlife.adminservice.business.category.entity.ServicePrice
import vn.vietlife.adminservice.business.category.entity.ServicePriceDetailTemp
import vn.vietlife.adminservice.business.category.exception.ServicePriceException
import vn.vietlife.adminservice.business.category.exception.ServicePriceNotFoundException
import vn.vietlife.adminservice.business.category.repository.ServicePriceDetailRepository
import vn.vietlife.adminservice.business.category.repository.ServicePriceDetailTempRepository
import vn.vietlife.adminservice.business.category.repository.ServicePriceHistoryRepository
import vn.vietlife.adminservice.business.category.repository.ServicePriceRepository
import vn.vietlife.core.constant.admin.ServicePriceDetailModifiedStatus
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.exception.FeignException
import vn.vietlife.utils.feign.common.AdminClient
import java.math.BigDecimal

@Service
@Transactional
class ServicePriceDetailTempService(
    private val tempRepository: ServicePriceDetailTempRepository,
    private val detailRepository: ServicePriceDetailRepository,
    private val historyRepository: ServicePriceHistoryRepository,
    private val servicePriceRepository: ServicePriceRepository,
    private val requestUtils: RequestUtils,
    private val adminClient: AdminClient,
    private val entityManager: EntityManager,
) {
    fun save(dto: ServicePriceDetailRequestDTO): MutableList<ServicePriceDetailTemp> {
        //Xoa het data ma co cspId = cai dang cap nhat
        tempRepository.deleteAllByCspId(dto.cspId!!)

        //Chi luu data vao bang tam
        val listDetail = dto.toServicePriceDetailTemp()
        return tempRepository.saveAll(listDetail)
    }

    fun saveV2(dto: ServicePriceDetailRequestV2): List<ServicePriceDetailTemp>? {
        val csp = servicePriceRepository.findById(dto.cspId)
            .orElseThrow { ServicePriceNotFoundException("notFound", "Không tìm thấy bảng giá dịch vụ") }
            .apply {
                servicePriceDetailModifiedStatus = ServicePriceDetailModifiedStatus.MODIFIED
                servicePriceRepository.save(this)
            }
//        //Xoa het data ma co cspId = cai dang cap nhat
//        tempRepository.deleteAllByCspId(dto.cspId)
        //Copy bang gia hien tai vao temp neu nhu chua ton tai cspId, de lay nhung gia tu cac bang gia truoc dang duoc ap dung
        if (!tempRepository.existsByCspId(csp.id!!)) {
            val priceDetails = detailRepository.findAllBySiteIdAndTypePriceId(
                siteId = csp.siteId!!,
                typePriceId = csp.priceType!!
            )
            tempRepository.saveAll(priceDetails.map {
                ServicePriceDetailTemp(
                    serviceId = it.serviceId,
                    price = it.price,
                    typePriceId = csp.priceType,
                    cspId = dto.cspId,
                    siteId = csp.siteId,
                    version = csp.version
                )
            })
        }

        //Lấy tất cả dịch vụ ra, nếu không có trong bảng giá temp thi gia = 0
        val services = adminClient.getAllService().run {
            if (this.status == HttpStatus.OK.value()) {
                this.data
            } else {
                throw FeignException("feignException", "Không thể lấy danh sách dịch vụ")
            }
        }
        //Lay tat ca dich vu ma khong chua chua duoc khoi tao gia; nghia la dich vu có tồn tại, nhưng chưa nằm trong bảng giá
        val serviceHasPrice = tempRepository.findAllServiceIdsByCspId(cspId = csp.id!!).associateBy { it }
        services?.forEach {
            if (serviceHasPrice[it.id] === null) {
                tempRepository.save(
                    ServicePriceDetailTemp(
                        serviceId = it.id,
                        price = BigDecimal.ZERO,
                        typePriceId = csp.priceType,
                        cspId = dto.cspId,
                        siteId = csp.siteId,
                        version = csp.version
                    )
                )
            }
        }

        //Chi luu data vao bang tam
        return dto.mapServiceIdPrice?.map {

            val detail = tempRepository.findByCspIdAndServiceId(
                dto.cspId, it.key
            )?.apply {
                price = it.value
                version = csp.version
            } ?: ServicePriceDetailTemp(
                serviceId = it.key,
                price = it.value,
                typePriceId = csp.priceType,
                cspId = dto.cspId,
                siteId = csp.siteId,
                version = csp.version
            )
            tempRepository.save(detail)
        }
    }

    //Phải gửi toàn bộ danh sách dịch vụ xuống, gửi theo page sẽ sai
    fun saveV3(dto: ServicePriceDetailRequestV3): List<ServicePriceDetailTemp?> {
        val csp = servicePriceRepository.findById(dto.cspId)
            .orElseThrow { ServicePriceNotFoundException("notFound", "Không tìm thấy bảng giá dịch vụ") }
            .apply {
                servicePriceDetailModifiedStatus = ServicePriceDetailModifiedStatus.MODIFIED
                servicePriceRepository.save(this)
            }
        //Xóa dịch vụ
        tempRepository.deleteAllByCspIdAndServiceIdIn(csp.id!!, dto.deleteServiceIds)

        //Thêm dịch vụ
        val newServicePrices = dto.newServicePrices.map {
            ServicePriceDetailTemp(
                serviceId = it.serviceId,
                price = it.price,
                typePriceId = csp.priceType,
                cspId = csp.id,
                siteId = csp.siteId,
                version = csp.version
            )
        }
        //Sửa giá
        val modifiedServiceIds = dto.modifiedServicePrices.map { it.serviceId }

        val existingMap = if (modifiedServiceIds.isNotEmpty()) tempRepository
            .findAllByCspIdAndServiceIdIn(dto.cspId, modifiedServiceIds)
            .associateBy { it.serviceId } else emptyMap()

        val modifiedServicePrices = dto.modifiedServicePrices.mapNotNull {
            existingMap[it.serviceId]?.apply {
                price = it.price
                version = csp.version
            }
        }

        return tempRepository.saveAll(newServicePrices + modifiedServicePrices)
    }

    fun transferToDetailAndHistory(csp: ServicePrice) {
        //B1: Chuyen data tu temp co cspId sang detail
        //B2: Save tu detail vao history
        val getAllDetail = tempRepository.findByCspId(csp.id!!)
        //Xóa trong bảng detail với priceType và siteId
        detailRepository.deleteAllBySiteIdAndTypePriceId(csp.siteId!!, csp.priceType!!)

        //Save tu bang temp vao detail
        //Dong thoi save luon vao bang history
        getAllDetail.chunked(100).forEach { chunk ->
            val detailsToSave = chunk.map {
                it.toServicePriceDetail().apply { version = csp.version }
            }

            // Lưu và giải phóng bộ nhớ ngay sau mỗi đợt
            val savedDetails = detailRepository.saveAll(detailsToSave)

            val historiesToSave = savedDetails.map { it.toServicePriceHistory() }
            historyRepository.saveAll(historiesToSave)

            // Xóa cache của Hibernate để tránh tràn bộ nhớ (rất quan trọng)
            entityManager.flush()
            entityManager.clear()
        }
        //Xoa bang data bang temp co cspId
        tempRepository.deleteAllByCspId(csp.id!!)
    }

    fun searchFull(
        request: SearchServicePriceDetailRequestDTO,
        pageable: Pageable,
    ): Page<ServicePriceDetailTempFullDTO> {
        return tempRepository.searchFull(request, pageable)
    }

    fun searchFullV2(
        request: SearchServicePriceDetailRequestDTO,
        pageable: Pageable,
    ): Page<ServicePriceDetailTempFullProjection> {
        return tempRepository.searchFullV2(request, pageable)
    }

    fun updateTempByServicePrice(servicePrice: ServicePrice): MutableList<ServicePriceDetailTemp> {
        return servicePrice.id?.let {
            tempRepository.saveAll(tempRepository.findByCspId(it).map { servicePriceDetailTemp ->
                servicePriceDetailTemp.typePriceId = servicePrice.priceType
                servicePriceDetailTemp.siteId = servicePrice.siteId
                servicePriceDetailTemp
            })
        }
            ?: throw ServicePriceException("nullPointer", "Mã bảng giá dịch vụ không được để trống")
    }

    fun searchFullV3(
        request: SearchServicePriceDetailRequestDTO,
        pageable: Pageable,
    ): Page<ServicePriceDetailTempFullProjection> {
        return tempRepository.searchFullV3(request, pageable)

    }
}
