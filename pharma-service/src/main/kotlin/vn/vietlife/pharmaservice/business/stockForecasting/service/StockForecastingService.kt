package vn.vietlife.pharmaservice.business.stockForecasting.service

import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.constant.pharma.StockForecastStatus
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.LackPharmaProjection
import vn.vietlife.pharmaservice.business.pharma.service.PharmaTransactionLogService
import vn.vietlife.pharmaservice.business.pharma.service.StorageStockBookingService
import vn.vietlife.pharmaservice.business.pharma.service.StorageStockQuantityService
import vn.vietlife.pharmaservice.business.stockForecasting.dto.request.SearchForecastingRequest
import vn.vietlife.pharmaservice.business.stockForecasting.dto.request.StockForecastApproveRequest
import vn.vietlife.pharmaservice.business.stockForecasting.dto.request.StockForecastingRequest
import vn.vietlife.pharmaservice.business.stockForecasting.dto.response.*
import vn.vietlife.pharmaservice.business.stockForecasting.entity.StockForecasting
import vn.vietlife.pharmaservice.business.stockForecasting.exception.StockForecastingNotFoundException
import vn.vietlife.pharmaservice.business.stockForecasting.exception.StockForecastingNotValidException
import vn.vietlife.pharmaservice.business.stockForecasting.repository.StockForecastingRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.jpa.JpaUtils
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.*

@Service
@Transactional
class StockForecastingService(
    private val stockForecastingRepository: StockForecastingRepository,
    private val modelMapper: ModelMapper,
    private val stockForecastingDetailService: StockForecastingDetailService,
    private val stockQuantityService: StorageStockQuantityService,
    private val storageStockBookingService: StorageStockBookingService,
    private val pharmaTransactionLogService: PharmaTransactionLogService,
    private val requestUtils: RequestUtils,
    private val jpaUtils: JpaUtils,
) {
    fun createStockForecasting(
        request: StockForecastingRequest,
        status: StockForecastStatus = StockForecastStatus.CREATED,
    ): StockForecasting {
//        if (request.stockForecastingDetails.isEmpty() && request.status == StockForecastStatus.WAITING_APPROVE) {
//            throw StockForecastingNotValidException(
//                "cannotCreate",
//                "Không thể lưu phiếu do thiếu thông tin bắt buộc."
//            )
//        }
        val stockForecastingEntity = modelMapper.map(request, StockForecasting::class.java)
            .run {
                code = generateCodeStockForecasting()
                this.status = status
                stockForecastingRepository.save(this)
            }
        stockForecastingDetailService.saveAllDetails(stockForecastingEntity.id!!, request.stockForecastingDetails)
        return stockForecastingEntity
    }

    fun updateStockForecasting(
        id: UUID,
        request: StockForecastingRequest,
        status: StockForecastStatus = StockForecastStatus.CREATED,
    ): StockForecasting {
        val stockForecastingEntity = getById(id).apply {
            if (this.status == StockForecastStatus.APPROVED) throw StockForecastingNotValidException(
                "cannotUpdate",
                "Dự trù đã được phê duyệt không được sửa."
            )
            stockPeriodId = request.stockPeriodId
            storageOrder = request.storageOrder
            storageRequested = request.storageRequested
            employeeOrder = request.employeeOrder
            pharmaType = request.pharmaType
            suggestionDate = request.suggestionDate
            note = request.note
            this.status = status
            stockForecastingRepository.save(this)
        }
        stockForecastingDetailService.saveAllDetails(id, request.stockForecastingDetails)
        return stockForecastingEntity
    }


    fun search(search: SearchForecastingRequest, pageable: Pageable): Page<StockForecastingsProjection> {
        return stockForecastingRepository.search(search, pageable)
    }

    fun getById(id: UUID): StockForecasting {
        return stockForecastingRepository.findFirstByIdAndIsDeleted(id)
            ?: throw StockForecastingNotFoundException("notFound", "Không tìm thấy phiếu dự trù")
    }

    fun getAllByIds(ids: MutableList<UUID>): List<StockForecasting> {
        return stockForecastingRepository.findByIdInAndIsDeletedFalse(ids)
    }

    fun getByIdDetail(id: UUID): StockForecastingResponse {
        val rs = StockForecastingResponse()
        val stockForecasting = stockForecastingRepository.findDetailById(id)
        modelMapper.map(stockForecasting, rs)
        rs.details = stockForecastingDetailService.getDetailsByStockForecastingId(id)

        return rs
    }

    fun deleteById(id: UUID): StockForecasting {
        val stockForecasting = stockForecastingRepository.findFirstByIdAndIsDeleted(id)
            ?: throw StockForecastingNotFoundException("notFound", "Phiếu dự trù đã bị xóa")
        return stockForecasting.apply {
            isDeleted = true
            stockForecastingRepository.save(this)
        }
    }

    fun getQuantityPharma(pharmaId: UUID, storageOrder: UUID): QuantitiesPharmaProjection {
        return stockForecastingRepository.getQuantityPharma(pharmaId, storageOrder)
    }

    private fun generateCodeStockForecasting(): String {
        val now = LocalDate.now()
        val siteCode = requestUtils.getSiteId()?.let { jpaUtils.getSiteById(it) }?.code
        val dateCode = now.format(DateTimeFormatter.ofPattern("yyMMdd"))
        val fixCode = "DT"
        val seq: Long? = jpaUtils.getCurrentSeqByTableName("stock_forecasting")
        return "${fixCode}.${siteCode}.${dateCode}${seq}".also {
            jpaUtils.increaseSeqByTableName("stock_forecasting")
        }
    }

    fun getDistributedPharma(id: UUID, storageOutId: UUID): StockForecastingDistributedPharmaResponse {
        val rs = StockForecastingDistributedPharmaResponse()
        val stockForecast = getByIdDetail(id)
        modelMapper.map(stockForecast, rs)
        val details = mutableListOf<StockForecastingDistributedPharmaDetail>()
        stockForecast.details.forEach {
            val distributed = storageStockBookingService.distributeBatchByPharmaIdAndStorageId(
                pharmaId = it.getPharmaId()!!,
                storageId = storageOutId,
                quantity = it.getQuantity()!!
            ).map { item ->
                StockForecastingDistributedPharmaDetail(
                    storageId = item.storageId,
                    pharmaId = item.pharmaId,
                    pharmaName = it.getPharmaName(),
                    unitId = it.getUnitId(),
                    unitName = it.getUnitName(),
                    batchNumber = item.batchNumber,
                    pricePurchase = item.pricePurchase,
                    priceCost = item.priceCost,
                    quantity = item.quantity,
                    //Số lượng dự trù
                    forecastQuantity = it.getQuantity(),
                    expireDate = item.expireDate,
                    stockAmount = it.getStockAmount(),
                    stockBase = it.getStockBase(),
                    quantityApproved = it.getQuantityApproved(),
                    docReceiptId = item.docRef
                )
            }
            if (distributed.isEmpty()) {
                details.add(
                    StockForecastingDistributedPharmaDetail(
                        storageId = storageOutId,
                        pharmaId = it.getPharmaId()!!,
                        pharmaName = it.getPharmaName(),
                        quantity = 0.0,
                        forecastQuantity = it.getQuantity(),
                        unitId = it.getUnitId(),
                        unitName = it.getUnitName(),
                        stockAmount = it.getStockAmount(),
                        stockBase = it.getStockBase(),
                        quantityApproved = it.getQuantityApproved(),
                    )
                )
            } else {
                details.addAll(distributed)
            }
        }
        rs.details = details
        return rs
    }

    fun getAllByDocRefIdAndIdNotIn(forecastTotalId: UUID, ids: MutableList<UUID>): List<StockForecasting> {
        return stockForecastingRepository.findByDocRefAndIdNotInAndIsDeletedFalse(forecastTotalId, ids)
    }

    fun getAllByDocRefId(forecastTotalId: UUID): List<StockForecasting> {
        return stockForecastingRepository.findByDocRefAndIsDeletedFalse(forecastTotalId)
    }

    fun approve(id: UUID, request: StockForecastApproveRequest): StockForecasting {
        val stockForecasting = getById(id).apply {
            val now = LocalDateTime.now()
            status = StockForecastStatus.APPROVED
            approveId = requestUtils.getEmployeeId()
            approveName = requestUtils.getUserId()?.let { jpaUtils.getEmployeeByUserId(it) }?.name
            approveTime = now.toLocalTime()
            approveDate = now.toLocalDate()
            stockForecastingRepository.save(this)
        }
        val mapDetailApproveQuantity = request.items.associate { it.stockForecastDetailId to it.approvedQuantity }
        stockForecastingDetailService.getAllByStockForecastingId(id).map {
            it.quantityApproved = mapDetailApproveQuantity[it.id] ?: 0.0
            it
        }.run {
            stockForecastingDetailService.saveAll(this)
        }

        return stockForecasting
    }

    //Trả về danh sách thuốc còn thiếu, trong phiếu dự trù mà chưa được điều chuyển
    fun getLackTransferPharma(forecastId: UUID): List<LackPharmaProjection> {
        return stockForecastingRepository.getLackTransferPharma(forecastId)
    }

    fun completed(id: UUID): Boolean {
        return true
    }

    fun cancel(id: UUID): StockForecasting {
        return getById(id).apply {
            status = StockForecastStatus.CANCELLED
            stockForecastingRepository.save(this)
        }
    }

    fun transfer(id: UUID): StockForecasting {
        return getById(id).apply {
            status = StockForecastStatus.WAITING_APPROVE
            stockForecastingRepository.save(this)
        }
    }

    fun reject(id: UUID): StockForecasting {
        return getById(id).apply {
            status = StockForecastStatus.REJECTED
            stockForecastingRepository.save(this)
        }
    }

    fun updateTemp(id: UUID, request: StockForecastingRequest): StockForecasting {
        return updateStockForecasting(id, request, status = StockForecastStatus.DRAFT)
    }

    fun createTemp(request: StockForecastingRequest): StockForecasting {
        return createStockForecasting(request, status = StockForecastStatus.DRAFT)
    }

    fun save(forecasting: StockForecasting): StockForecasting {
        return stockForecastingRepository.save(forecasting)
    }
}