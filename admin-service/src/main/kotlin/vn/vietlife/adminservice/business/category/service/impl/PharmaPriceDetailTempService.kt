package vn.vietlife.adminservice.business.category.service.impl

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.adminservice.business.category.dto.request.PharmaPriceDetailRequestDTO
import vn.vietlife.adminservice.business.category.dto.request.PharmaPriceDetailRequestV2
import vn.vietlife.adminservice.business.category.dto.request.SearchPharmaPriceDetailRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.PharmaPriceDetailTempFullDTO
import vn.vietlife.adminservice.business.category.dto.response.PharmaPriceDetailTempFullProjection
import vn.vietlife.adminservice.business.category.entity.PharmaPrice
import vn.vietlife.adminservice.business.category.entity.PharmaPriceDetailTemp
import vn.vietlife.adminservice.business.category.exception.PharmaPriceException
import vn.vietlife.adminservice.business.category.exception.ServicePriceNotFoundException
import vn.vietlife.adminservice.business.category.repository.PharmaPriceDetailRepository
import vn.vietlife.adminservice.business.category.repository.PharmaPriceDetailTempRepository
import vn.vietlife.adminservice.business.category.repository.PharmaPriceHistoryRepository
import vn.vietlife.adminservice.business.category.repository.PharmaPriceRepository
import vn.vietlife.utils.exception.FeignException
import vn.vietlife.utils.feign.common.AdminClient
import java.math.BigDecimal

@Service
@Transactional
class PharmaPriceDetailTempService(
    private val pharmaPriceRepository: PharmaPriceRepository,
    private val tempRepository: PharmaPriceDetailTempRepository,
    private val detailRepository: PharmaPriceDetailRepository,
    private val historyRepository: PharmaPriceHistoryRepository,
    private val adminClient: AdminClient,
) {
    fun save(dto: PharmaPriceDetailRequestDTO): MutableList<PharmaPriceDetailTemp> {
        //Xoa het data ma co cspId = cai dang cap nhat
        tempRepository.deleteAllByCspId(dto.cspId!!)

        //Chi luu data vao bang tam
        val listDetail = dto.toPharmaPriceDetailTemp()
        return tempRepository.saveAll(listDetail)
    }

    fun transferToDetailAndHistory(csp: PharmaPrice) {
        //B1: Chuyen data tu temp co cspId sang detail
        //B2: Save tu detail vao history
        val getAllDetail = tempRepository.findByCspId(csp.id!!)
        //Xóa trong bảng detail với priceType và siteId
        detailRepository.deleteAllBySiteIdAndTypePriceId(csp.siteId!!, csp.priceType!!)

        //Save tu bang temp vao detail
        //Dong thoi save luon vao bang history
        getAllDetail.forEach {
            val detail = detailRepository.save(it.toPharmaPriceDetail().apply {
                this.id = null
                version = csp.version
            })
            historyRepository.save(detail.toPharmaPriceHistory())
        }
        //Xoa bang data bang temp co cspId
        tempRepository.deleteAllByCspId(csp.id!!)

    }

    fun searchFull(
        request: SearchPharmaPriceDetailRequestDTO,
        pageable: Pageable
    ): Page<PharmaPriceDetailTempFullDTO> {
        return tempRepository.searchFull(request, pageable)
    }

    fun updateTempByPharmaPrice(pharmaPrice: PharmaPrice?): MutableList<PharmaPriceDetailTemp> {
        return pharmaPrice?.id?.let {
            tempRepository.saveAll(tempRepository.findByCspId(it).map { pharmaPriceDetailTemp ->
                pharmaPriceDetailTemp.typePriceId = pharmaPrice.priceType
                pharmaPriceDetailTemp.siteId = pharmaPrice.siteId
                pharmaPriceDetailTemp
            })
        }
            ?: throw PharmaPriceException("nullPointer", "Pharma price id is null")

    }

    fun saveV2(dto: PharmaPriceDetailRequestV2): List<PharmaPriceDetailTemp>? {
        val csp = pharmaPriceRepository.findById(dto.cspId)
            .orElseThrow { ServicePriceNotFoundException("notFound", "Service price not found") }
//        //Xoa het data ma co cspId = cai dang cap nhat
//        tempRepository.deleteAllByCspId(dto.cspId)
        //Copy bang gia hien tai vao temp neu nhu chua ton tai cspId, de lay nhung gia tu cac bang gia truoc dang duoc ap dung
        if (!tempRepository.existsByCspId(csp.id!!)) {
            val priceDetails = detailRepository.findAllBySiteIdAndTypePriceId(
                siteId = csp.siteId!!,
                typePriceId = csp.priceType!!
            )
            tempRepository.saveAll(priceDetails.map {
                PharmaPriceDetailTemp(
                    pharmaId = it.pharmaId,
                    price = it.price,
                    typePriceId = csp.priceType,
                    cspId = dto.cspId,
                    siteId = csp.siteId,
                    version = csp.version
                )
            })
        }

        //Lấy tất cả dịch vụ ra, nếu không có trong bảng giá temp thi gia = 0
        val pharmas = adminClient.getAllPharma().run {
            if (this.status == HttpStatus.OK.value()) {
                this.data
            } else {
                throw FeignException("feignException", "Cannot get all pharmas")
            }
        }
        //Lay tat ca dich vu ma khong chua chua duoc khoi tao gia; nghia la dich vu có tồn tại, nhưng chưa nằm trong bảng giá
        val pharmaHasPrice = tempRepository.findAllPharmaIdsByCspId(cspId = csp.id!!).associateBy { it }
        pharmas?.forEach {
            if (pharmaHasPrice[it.id] === null) {
                tempRepository.save(
                    PharmaPriceDetailTemp(
                        pharmaId = it.id,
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
        return dto.mapPharmaIdPrice?.map {

            val detail = tempRepository.findByCspIdAndPharmaId(
                dto.cspId, it.key
            )?.apply {
                price = it.value
                version = csp.version
            } ?: PharmaPriceDetailTemp(
                pharmaId = it.key,
                price = it.value,
                typePriceId = csp.priceType,
                cspId = dto.cspId,
                siteId = csp.siteId,
                version = csp.version
            )
            tempRepository.save(detail)
        }
    }

    fun searchFullV2(
        request: SearchPharmaPriceDetailRequestDTO,
        pageable: Pageable,
    ): Page<PharmaPriceDetailTempFullProjection> {
        return tempRepository.searchFullV2(request, pageable)
    }


}
