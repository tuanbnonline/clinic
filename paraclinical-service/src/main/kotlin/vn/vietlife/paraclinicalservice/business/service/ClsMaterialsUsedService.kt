package vn.vietlife.paraclinicalservice.business.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import vn.vietlife.paraclinicalservice.business.dto.request.ClsMaterialUsedRequest
import vn.vietlife.paraclinicalservice.business.dto.response.ClsMaterialsUsedDetailResponse
import vn.vietlife.paraclinicalservice.business.entity.ClsMaterialsUsed
import vn.vietlife.paraclinicalservice.business.entity.ClsMaterialsUsedDetail
import vn.vietlife.paraclinicalservice.business.repository.ClsMaterialsUsedRepository
import vn.vietlife.utils.exception.FeignException
import vn.vietlife.utils.feign.common.PharmaClient
import vn.vietlife.utils.feign.dto.request.paraclinical.ClsMaterialUsedFeignRequest
import java.util.*

@Service
@Transactional
class ClsMaterialsUsedService(
    private val clsMaterialsUsedDetailService: ClsMaterialUsedDetailService,
    private val clsMaterialsUsedRepository: ClsMaterialsUsedRepository,
    private val pharmaClient: PharmaClient,
    private val modelMapper: ModelMapper,
) {
    fun save(entity: ClsMaterialsUsed): ClsMaterialsUsed {
        return clsMaterialsUsedRepository.save(entity)
    }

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

    fun createByRegisterService(request: ClsMaterialUsedFeignRequest): ClsMaterialsUsed {
        val entity = ClsMaterialsUsed(
            registerServiceId = request.registerServiceId,
            stockDocument = request.stockDocumentId,
            storageOutId = request.storageOutId,
            userOrder = request.userOrder,
            patientId = request.patientId,
        )
        clsMaterialsUsedRepository.save(entity)
        clsMaterialsUsedDetailService.saveAllClsMaterialUsedDetail(
            request.items.map {
                ClsMaterialsUsedDetail(
                    clsMaterialId = entity.id,
                    pharmaId = it.pharmaId,
                    unit = it.unit,
                    quantityBase = it.quantityBase,
                    quantity = it.quantity,
                    batchNumber = it.batchNumber,
                    expireDate = it.expireDate,
                    pricePurchase = it.pricePurchase,
                    priceCost = it.priceCost,
                    guide = it.guide,
                    note = it.note,
                    docRef = it.docRef,
                    noFee = it.noFee,
                )
            }
        )

        return entity
    }

    fun getByRegisterServiceId(registerServiceId: UUID): ClsMaterialsUsed? {
        return clsMaterialsUsedRepository.findByRegisterServiceId(registerServiceId)
    }

    fun getClsMaterialUsedByRegisterServiceId(registerServiceId: UUID): ClsMaterialsUsedDetailResponse {
        val rs = ClsMaterialsUsedDetailResponse()
        val general = getByRegisterServiceId(registerServiceId)?.also {
            modelMapper.map(it, rs)
        }
        rs.items =
            general?.let { clsMaterialsUsedDetailService.getAllClsMaterialsUsedDetailByClsMaterialUsedId(it.id!!) }
        return rs
    }

    fun filterNotRegisterMaterialUsed(resultHeaderIds: List<UUID>): List<UUID> {
        return resultHeaderIds - clsMaterialsUsedRepository.filterNotRegisterMaterialUsed(resultHeaderIds)
            .mapNotNull { it.resultHeaderId }.toSet()
    }

}