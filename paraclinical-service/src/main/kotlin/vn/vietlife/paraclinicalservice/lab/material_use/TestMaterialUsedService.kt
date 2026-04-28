package vn.vietlife.paraclinicalservice.lab.material_use

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import vn.vietlife.core.constant.ServiceType
import vn.vietlife.paraclinicalservice.business.entity.ClsMaterialsUsed
import vn.vietlife.paraclinicalservice.business.entity.ClsMaterialsUsedDetail
import vn.vietlife.paraclinicalservice.business.exception.ClsMaterialUsedException
import vn.vietlife.paraclinicalservice.business.service.ClsMaterialUsedDetailService
import vn.vietlife.paraclinicalservice.business.service.ClsMaterialsUsedService
import vn.vietlife.paraclinicalservice.business.service.ServiceResultHeaderService
import vn.vietlife.paraclinicalservice.lab.material_use.dto.request.SearchServiceUnregisteredMaterialUsedRequest
import vn.vietlife.paraclinicalservice.lab.material_use.dto.request.TestMaterialUsedItemRequest
import vn.vietlife.paraclinicalservice.lab.material_use.dto.request.TestMaterialUsedRequest
import vn.vietlife.paraclinicalservice.lab.material_use.dto.response.ServiceUnregisteredMaterialUsedProjection
import vn.vietlife.paraclinicalservice.lab.material_use.dto.response.TestResultMaterialUsedItemsProjection
import vn.vietlife.paraclinicalservice.lab.material_use.dto.response.TestResultMaterialUsedProjection
import vn.vietlife.paraclinicalservice.lab.result.ServiceTestResultRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.feign.common.PharmaClient
import vn.vietlife.utils.feign.dto.request.pharma.StockWastageByTestFeignRequest
import vn.vietlife.utils.feign.dto.request.pharma.StockWastageByTestItemsFeignRequest
import java.util.*

@Service
class TestMaterialUsedService(
    private val serviceResultHeaderService: ServiceResultHeaderService,
    private val clsMaterialUsedService: ClsMaterialsUsedService,
    private val serviceTestResultRepository: ServiceTestResultRepository,
    private val requestUtils: RequestUtils,
    private val pharmaClient: PharmaClient,
    private val clsMaterialUsedDetailService: ClsMaterialUsedDetailService,
) {
    fun createMaterialUsed(request: TestMaterialUsedRequest): List<UUID> {
        //Ktra xem đã kê vật tư tiêu hao chưa
        val resultHeaderIds = request.resultHeaderIds
        //Lay ra nhung resultHeader chua ke vtth tu resultHeaderIds
        val headerUnregisterMaterialUsed = clsMaterialUsedService.filterNotRegisterMaterialUsed(resultHeaderIds)
        //Ktra xem đủ tồn không
        val storageId = requestUtils.getStorageId() ?: throw ClsMaterialUsedException(
            "storageIdIsNull",
            "Không tìm thấy kho đang đăng nhập."
        )
        headerUnregisterMaterialUsed.forEach { serviceResultHeaderId ->
            saveClsMaterialUsed(serviceResultHeaderId, request.items, storageId)
        }

        //Trả về những thằng đã kê
        return headerUnregisterMaterialUsed
    }

    fun getServiceUnregisteredMaterialUsed(
        search: SearchServiceUnregisteredMaterialUsedRequest,
        pageable: Pageable
    ): Page<ServiceUnregisteredMaterialUsedProjection> {
        return serviceTestResultRepository.getServiceUnregisteredMaterialUsed(
            search,
            serviceType = ServiceType.XN,
            pageable
        )
    }

    fun getTestResultMaterialUsed(search: SearchServiceUnregisteredMaterialUsedRequest): List<TestResultMaterialUsedProjection> {
        return serviceTestResultRepository.getTestResultMaterialUsed(search)
    }

    fun getMaterialUsedByServiceResultHeader(serviceResultHeaderId: UUID): List<TestResultMaterialUsedItemsProjection> {
        return serviceTestResultRepository.getMaterialUsedByServiceResultHeader(serviceResultHeaderId)
    }

    private fun saveClsMaterialUsed(
        serviceResultHeaderId: UUID,
        items: List<TestMaterialUsedItemRequest>,
        storageId: UUID,
    ): ClsMaterialsUsed {
        val mapItemQuantityBase = items.associate { it.pharmaId to it.quantityBase }
        val serviceResultHeader = serviceResultHeaderService.getByIdDetail(serviceResultHeaderId)
        val patientId = null
        val clsMaterialUsed = ClsMaterialsUsed(
            patientId = patientId,
            registerServiceId = serviceResultHeader.getRegisterServiceId(),
            resultHeaderId = serviceResultHeader.getId(),
            storageOrderId = storageId,
            storageOutId = storageId,
            userOrder = requestUtils.getUserId()
        )

        //Lưu chứng từ dược
        val response = pharmaClient.createStockWastageByTest(
            StockWastageByTestFeignRequest(
                storageId,
                patientId,
                items = items.map {
                    StockWastageByTestItemsFeignRequest(
                        quantity = it.quantity,
                        pharmaId = it.pharmaId,
                        unitId = it.unitId,
                        quantityBase = it.quantityBase,
                    )
                }
            )
        ).takeIf { it.status == HttpStatus.OK.value() }?.data
            ?: throw ClsMaterialUsedException("cannotCreateStockWastage", "Không tạo được chứng từ dược")

        clsMaterialUsed.stockDocument = response.id

        clsMaterialUsedService.save(clsMaterialUsed)

        val clsItems = response.items?.map {
            ClsMaterialsUsedDetail(
                clsMaterialId = clsMaterialUsed.id,
                pharmaId = it.pharmaId,
                unit = it.unitId,
                quantityBase = mapItemQuantityBase[it.pharmaId],
                quantity = it.quantity,
                batchNumber = it.batchNumber,
                expireDate = it.expireDate,
                pricePurchase = it.pricePurchase,
                priceCost = it.priceCost,
                docRef = it.docReceiptId,
                noFee = true
            )
        } ?: emptyList()
        clsMaterialUsedDetailService.saveAllClsMaterialUsedDetail(clsItems)


        return clsMaterialUsed


    }
}