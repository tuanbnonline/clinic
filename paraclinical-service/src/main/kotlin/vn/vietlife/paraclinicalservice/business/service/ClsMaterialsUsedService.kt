package vn.vietlife.paraclinicalservice.business.service

import jakarta.transaction.Transactional
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import vn.vietlife.paraclinicalservice.business.dto.request.ClsMaterialUsedRequest
import vn.vietlife.paraclinicalservice.business.dto.response.ClsMaterialsUsedDetailResponse
import vn.vietlife.paraclinicalservice.business.entity.ClsMaterialsUsed
import vn.vietlife.paraclinicalservice.business.repository.ClsMaterialsUsedRepository
import vn.vietlife.utils.exception.FeignException
import vn.vietlife.utils.feign.PharmaClient
import java.util.*

@Service
@Transactional
class ClsMaterialsUsedService(
    private val clsMaterialsUsedDetailService: ClsMaterialUsedDetailService,
    private val clsMaterialsUsedRepository: ClsMaterialsUsedRepository,
    private val pharmaClient: PharmaClient,
) {
    fun createMaterialUsed(request: ClsMaterialUsedRequest): ClsMaterialsUsed {
        //
        val stockDocument = pharmaClient.createStockWastage(
            request.toStockWastageFeignRequest()
        ).run {
            if (this.status == HttpStatus.OK.value()) {
                this.data
            } else {
                throw FeignException("cannot create stock document", "Không tạo được chứng từ dược")
            } ?: throw FeignException("cannot create stock document", "Không tạo được chứng từ dược")
        }
        //Tao stockDocument
//        val stockDocument = pharmaClient.createStockDocument(request.toStockDocumentFeignRequest()).run {
//            if (this.status == HttpStatus.OK.value()) {
//                this.data
//            } else {
//                throw FeignException("cannot create stock document", "Không tạo được chứng từ dược")
//            } ?: throw FeignException("cannot create stock document", "Không tạo được chứng từ dược")
//        }
//        val stockDocumentDetails = pharmaClient.createStockDocumentDetails(items.map {
//            it.toStockDocumentDetailFeignRequest().apply {
//                this.psdId = stockDocument.id
//            }
//        }).run {
//            if (this.status == HttpStatus.OK.value()) {
//                this.data
//            } else {
//                throw FeignException("cannot create stock document details", "Không tạo được chi tiết chứng từ dược")
//            }
//        }
        //Save general
        val materialsUsed = clsMaterialsUsedRepository.save(
            request.toClsMaterialsUsed().apply {
                this.stockDocument = stockDocument.id
            }
        )
        //Save detail
        clsMaterialsUsedDetailService.deleteAllClsMaterialUsedDetail(materialsUsed.id!!)
        val items = clsMaterialsUsedDetailService.saveAllClsMaterialUsedDetail(
            request.items.map { it.toMaterialsUsedDetail(materialsUsed.id!!) }
        )
        return materialsUsed
    }

    fun getByIdDetail(clsMaterialId: UUID): ClsMaterialsUsedDetailResponse {
        return ClsMaterialsUsedDetailResponse()
    }

}