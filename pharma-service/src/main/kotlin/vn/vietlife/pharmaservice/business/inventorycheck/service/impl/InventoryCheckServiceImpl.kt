package vn.vietlife.pharmaservice.business.inventorycheck.service.impl

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.core.constant.StockDocPurpose
import vn.vietlife.core.constant.file.ObjectType
import vn.vietlife.core.constant.pharma.InventoryCheckStatus
import vn.vietlife.core.constant.pharma.StockDocumentStatus
import vn.vietlife.core.constant.pharma.StockDocumentType
import vn.vietlife.pharmaservice.business.inventorycheck.dto.request.AdjustRequest
import vn.vietlife.pharmaservice.business.inventorycheck.dto.request.InventoryCheckRequest
import vn.vietlife.pharmaservice.business.inventorycheck.dto.request.SearchInventoryCheckRequest
import vn.vietlife.pharmaservice.business.inventorycheck.dto.response.*
import vn.vietlife.pharmaservice.business.inventorycheck.entity.InventoryCheck
import vn.vietlife.pharmaservice.business.inventorycheck.entity.InventoryCheckDetail
import vn.vietlife.pharmaservice.business.inventorycheck.exception.InventoryCheckException
import vn.vietlife.pharmaservice.business.inventorycheck.exception.InventoryCheckNotFoundException
import vn.vietlife.pharmaservice.business.inventorycheck.repository.InventoryCheckDetailRepository
import vn.vietlife.pharmaservice.business.inventorycheck.repository.InventoryCheckRepository
import vn.vietlife.pharmaservice.business.inventorycheck.service.InventoryCheckDetailService
import vn.vietlife.pharmaservice.business.inventorycheck.service.InventoryCheckMemberService
import vn.vietlife.pharmaservice.business.inventorycheck.service.InventoryCheckService
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentDetail
import vn.vietlife.pharmaservice.business.pharma.entity.StorageStockQuantity
import vn.vietlife.pharmaservice.business.pharma.service.*
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.feign.common.FileClient
import vn.vietlife.utils.jpa.JpaUtils
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*
import kotlin.math.abs

@Service
@Transactional
class InventoryCheckServiceImpl(
    private val inventoryCheckRepository: InventoryCheckRepository,
    private val inventoryCheckMemberService: InventoryCheckMemberService,
    private val inventoryCheckDetailRepository: InventoryCheckDetailRepository,
    private val inventoryCheckDetailService: InventoryCheckDetailService,
    private val modelMapper: ModelMapper,
    private val fileClient: FileClient,
    private val requestUtils: RequestUtils,
    private val jpaUtils: JpaUtils,
    private val storageStockQuantityService: StorageStockQuantityService,
    private val storageStockBookingService: StorageStockBookingService,
    private val stockDocumentService: StockDocumentService,
    private val stockDocumentDetailService: StockDocumentDetailService,
    private val pharmaTransactionLogService: PharmaTransactionLogService,
) : InventoryCheckService {
    //Phieu điều chỉnh giảm kiểm kê
    private final val stockDocPurposeKKGCode = StockDocPurpose.KKG

    //Phieu điều chỉnh tăng kiểm kê
    private final val stockDocPurposeKKTCode = StockDocPurpose.KKT

    override fun search(search: SearchInventoryCheckRequest, pageable: Pageable): Page<InventoryCheckProjection> {
        return inventoryCheckRepository.search(search, pageable)
    }

    override fun startInventoryCheck(id: UUID): InventoryCheck? {
        return getById(id).apply {
            this.status = InventoryCheckStatus.WORKING
            inventoryCheckRepository.save(this)
        }
    }

    override fun completeInventoryCheck(id: UUID): InventoryCheck? {
        return getById(id).apply {
            this.status = InventoryCheckStatus.COMPLETED
            inventoryCheckRepository.save(this)
        }
    }

    override fun create(request: InventoryCheckRequest, file: MultipartFile?): Any? {
        val inventoryCheck = inventoryCheckRepository.save(
            modelMapper.map(request.general, InventoryCheck::class.java).apply {
                status = InventoryCheckStatus.DRAFT
                code = generateCode()
            }
        )
        inventoryCheckMemberService.createMembers(inventoryCheck.id!!, request.members)
        inventoryCheckDetailService.createDetails(inventoryCheck.id!!, inventoryCheck.storageId!!, request.details)
        if (file != null) {
            fileClient.uploadLocalSingleFile(file, inventoryCheck.id!!, ObjectType.INVENTORY_CHECK)
        }
        return inventoryCheck
    }

    override fun update(
        id: UUID,
        request: InventoryCheckRequest,
        file: MultipartFile?,
        deleteFile: Boolean,
    ): Any? {
        val inventoryCheck = getById(id).apply {
            if (status == InventoryCheckStatus.COMPLETED) {
                throw InventoryCheckException("cannotUpdate", "Phiếu đã hoàn thành không thể chỉnh sửa.")
            }

            storageId = request.general.storageId
            periodId = request.general.periodId
            plannedDate = request.general.plannedDate
            actualDate = request.general.actualDate
            purpose = request.general.purpose
            conclusion = request.general.conclusion
            isProcessed = request.general.isProcessed
            inventoryCheckRepository.save(this)
        }

        when (deleteFile) {
            true -> fileClient.deleteByObjectIdAndObjectType(id, ObjectType.INVENTORY_CHECK)
            false -> if (file != null) fileClient.editSingleFile(file, id, ObjectType.INVENTORY_CHECK)
        }

        inventoryCheckMemberService.updateMembers(id, request.members)
        inventoryCheckDetailService.updateDetails(id, inventoryCheck.storageId!!, request.details)
        return inventoryCheck
    }

    override fun deleteById(id: UUID): InventoryCheck? {
        val inventoryCheck = inventoryCheckRepository.findById(id)
            .orElseThrow { InventoryCheckNotFoundException("notFound", "Không tìm thấy phiếu kiểm kê ") }.run {
                if (status == InventoryCheckStatus.COMPLETED) throw InventoryCheckException(
                    "canNotDelete",
                    "Phiếu đã hoàn thành, không thể xóa"
                )
                isDeleted = true
                inventoryCheckRepository.save(this)
            }

        inventoryCheckMemberService.deleteByInventoryCheckId(id)
        inventoryCheckDetailService.deleteByInventoryCheckId(id)
        return inventoryCheck
    }

    override fun getById(id: UUID): InventoryCheck {
        return inventoryCheckRepository.findById(id)
            .orElseThrow { InventoryCheckNotFoundException("notFound", "Không tìm thấy phiếu kiểm kê ") }
    }

    override fun getByIdDetail(id: UUID): InventoryCheckResponse {
        val general = modelMapper.map(getById(id), InventoryCheckGeneralResponse::class.java)
        general.attachment = fileClient.getByObjectIdAndObjectType(id, ObjectType.INVENTORY_CHECK)
            .takeIf { it.status == HttpStatus.OK.value() }
            ?.data?.firstOrNull()
        val members = inventoryCheckMemberService.getDetailByInventoryCheckId(id)
        val details = inventoryCheckDetailService.getDetailByInventoryCheckId(id)
        return InventoryCheckResponse(
            general = general,
            members = members,
            details = details
        )
    }

    override fun adjustIncrease(id: UUID, request: AdjustRequest): InventoryCheck {
        val inventoryCheck = getById(id)
        val details = inventoryCheckDetailService.getPositiveDetailByInventoryCheckId(id)
        //Tao chung tu
        createStockDocumentByPurpose(stockDocPurposeKKTCode, request, inventoryCheck, details)
        details.forEach {
            storageStockQuantityService.plusQuantityByStorageStock(
                quantity = abs(it.differenceQuantity?.toDouble() ?: 0.0),
                storageStockQuantity = StorageStockQuantity(
                    pharmaId = it.pharmaId,
                    storageId = inventoryCheck.storageId,
                    batchNumber = it.batchNumber,
                    docRef = it.docRef
                )
            )
            it.isProcessed = true
            inventoryCheckDetailRepository.save(it)
        }

        return inventoryCheck
    }

    override fun adjustDecrease(id: UUID, request: AdjustRequest): InventoryCheck {
        val inventoryCheck = getById(id)
        val details = inventoryCheckDetailService.getNegativeDetailByInventoryCheckId(id)
        //Tao chung tu
        createStockDocumentByPurpose(stockDocPurposeKKGCode, request, inventoryCheck, details)
        details.forEach {
            storageStockQuantityService.minusStockQuantity(
                storageId = inventoryCheck.storageId!!,
                pharmaId = it.pharmaId!!,
                batchNumber = it.batchNumber!!,
                docRef = it.docRef!!,
                subtrahend = abs(it.differenceQuantity?.toDouble() ?: 0.0)
            )
            it.isProcessed = true
            inventoryCheckDetailRepository.save(it)
        }

        return inventoryCheck

    }

    override fun searchDetailByInventoryCheckId(id: UUID): List<InventoryCheckDetailProjection> {
        return inventoryCheckRepository.getDetailByInventoryCheckId(id)
    }

    fun generateCode(): String {
        val now = LocalDate.now()
        val dateCode = now.format(DateTimeFormatter.ofPattern("yyMMdd"))
        val fixCode = "KK"
        val siteCode = requestUtils.getSiteCode()
        val seq: String = "${jpaUtils.getCurrentSeqByTableName("inventory_check")}".padStart(1, '0')
        return "${fixCode}.${siteCode}.${dateCode}.${seq}".also {
            jpaUtils.increaseSeqByTableName("inventory_check")
        }
    }

    fun generateCodeStockDocument(
        stockDocPurpose: StockDocPurpose,
    ): String {
        val now = LocalDate.now()
        val dateCode = now.format(DateTimeFormatter.ofPattern("yyMMdd"))
        val fixCode = when (stockDocPurpose) {
            stockDocPurposeKKGCode -> "KKG"
            stockDocPurposeKKTCode -> "KKT"
            else -> null
        }
        val siteCode = requestUtils.getSiteCode()
        val seq: String = "${jpaUtils.getCurrentSeqByTableName("stock_inventory_check")}".padStart(1, '0')
        return "${fixCode}.${siteCode}.${dateCode}.${seq}".also {
            jpaUtils.increaseSeqByTableName("stock_inventory_check")
        }
    }

    fun createStockDocumentByPurpose(
        stockDocPurpose: StockDocPurpose,
        request: AdjustRequest,
        inventoryCheck: InventoryCheck,
        details: MutableList<InventoryCheckDetail>,
    ): StockDocument {
        val purposeId = stockDocumentService.getPurposeIdByCode(stockDocPurpose)
        val type = when (stockDocPurpose) {
            stockDocPurposeKKGCode -> StockDocumentType.X
            stockDocPurposeKKTCode -> StockDocumentType.N
            else -> null
        }
        if (type == null) throw InventoryCheckException("notFound", "Purpose not found")
        val stockDocument = StockDocument(
            purposeId = purposeId,
            stockDocumentRef = inventoryCheck.id,
            type = type,
            code = generateCodeStockDocument(stockDocPurpose),
            date = LocalDate.now(),
            note = request.reason,
            storageOutId = if (stockDocPurpose == stockDocPurposeKKGCode) inventoryCheck.storageId else null,
            storageInId = if (stockDocPurpose == stockDocPurposeKKTCode) inventoryCheck.storageId else null,
            status = StockDocumentStatus.COMPLETED,
            deliveryPersonId = if (stockDocPurpose == stockDocPurposeKKGCode) requestUtils.getEmployeeId() else null,
            deliveryPerson = if (stockDocPurpose == stockDocPurposeKKGCode)
                requestUtils.getUserId()?.let { jpaUtils.getEmployeeByUserId(it) }?.name else null,

            goodsReceiverId = if (stockDocPurpose == stockDocPurposeKKTCode) requestUtils.getEmployeeId() else null,
            goodsReceiver = if (stockDocPurpose == stockDocPurposeKKTCode)
                requestUtils.getUserId()?.let { jpaUtils.getEmployeeByUserId(it) }?.name else null,

            ).apply {
            stockDocumentService.create(this)
        }

        details.forEach {
            val detail = stockDocumentDetailService.create(
                StockDocumentDetail(
                    psdId = stockDocument.id!!,
                    pharmaId = it.pharmaId,
                    batchNumber = it.batchNumber,
                    unitId = it.unitId,
                    quantity = abs(it.differenceQuantity?.toDouble() ?: 0.0),
                    docRef = it.docRef,
                    docReceiptId = it.docRef,
                    expireDate = it.expireDate,
                    priceCost = it.priceCost,
                    priceSell = it.priceSell,
                    pricePurchase = it.pricePurchase,
                )
            )
            when (stockDocPurpose) {
                stockDocPurposeKKGCode ->
                    pharmaTransactionLogService.saveTransactionLogInventoryCheckDecreaseByDetail(stockDocument, detail)

                stockDocPurposeKKTCode ->
                    pharmaTransactionLogService.saveTransactionLogInventoryCheckIncreaseByDetail(stockDocument, detail)

                else -> null
            }
        }

        return stockDocument
    }

    override fun detailDecrease(id: UUID): List<AdjustDetailProjection>? {
        return inventoryCheckRepository.detailDecrease(id)
    }

    override fun detailIncrease(id: UUID): List<AdjustDetailProjection>?? {
        return inventoryCheckRepository.detailIncrease(id)
    }


}