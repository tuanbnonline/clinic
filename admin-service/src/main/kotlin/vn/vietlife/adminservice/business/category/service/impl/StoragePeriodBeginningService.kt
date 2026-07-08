package vn.vietlife.adminservice.business.category.service.impl

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.adminservice.business.category.dto.import.StoragePeriodBeginningDTO
import vn.vietlife.adminservice.business.category.dto.request.SearchStoragePeriodBeginningRequestDTO
import vn.vietlife.adminservice.business.category.dto.request.StoragePeriodBeginningRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.StoragePeriodBeginningProjection
import vn.vietlife.adminservice.business.category.dto.response.StoragePeriodBeginningStorageProjection
import vn.vietlife.adminservice.business.category.entity.Pharma
import vn.vietlife.adminservice.business.category.entity.StoragePeriodBeginning
import vn.vietlife.adminservice.business.category.exception.StoragePeriodBeginningException
import vn.vietlife.adminservice.business.category.repository.CategoryRepository
import vn.vietlife.adminservice.business.category.repository.PharmaRepository
import vn.vietlife.adminservice.business.category.repository.StockPeriodRepository
import vn.vietlife.adminservice.business.category.repository.StoragePeriodBeginningRepository
import vn.vietlife.adminservice.business.category.ultil.EasyExcel
import vn.vietlife.adminservice.business.category.ultil.StoragePeriodBeginningMapper
import vn.vietlife.core.constant.admin.StoragePeriodBeginningStatus
import vn.vietlife.easyimporter.core.ExcelImport
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.feign.common.AdminClient
import vn.vietlife.utils.feign.common.PharmaClient
import vn.vietlife.utils.feign.dto.request.pharma.StorageStockQuantityFeignRequest
import java.io.FileNotFoundException
import java.time.LocalDate
import java.util.*

@Service("adminStoragePeriodBeginningService") // P3: tranh trung ten bean voi pharma
@Transactional
class StoragePeriodBeginningService(
    private val storagePeriodBeginningRepository: StoragePeriodBeginningRepository,
    private val stockPeriodRepository: StockPeriodRepository,
    private val pharmaRepository: PharmaRepository,
    private val categoryRepository: CategoryRepository,
    private val pharmaClient: PharmaClient,
    private val adminClient: AdminClient,
    private val pharmaService: PharmaService,
    private val storageService: StorageService,
    private val requestUtils: RequestUtils,
) {
    fun search(
        searchModel: SearchStoragePeriodBeginningRequestDTO,
        pageable: Pageable,
    ): Page<StoragePeriodBeginningProjection> {
        return storagePeriodBeginningRepository.search(searchModel.apply {
            storageIds = storageService.getBySiteUser(
                requestUtils.getSiteId()!!,
                requestUtils.getUserId()!!
            ).mapNotNull { it.id }
        }, pageable)
    }

    private fun safeKeyPart(value: Any?): String {
        return value?.toString()?.trim() ?: ""
    }

    fun create(storagePeriodBeginningRequestDTOList: List<StoragePeriodBeginningRequestDTO>) {
        if (storagePeriodBeginningRequestDTOList.isEmpty()) return
        val storageBeginningFirst = storagePeriodBeginningRequestDTOList.first()
        val storageId = storageBeginningFirst.storageId
            ?: throw StoragePeriodBeginningException("invalidField", "Chưa chọn kho", null)
        storageBeginningFirst.storagePeriodId
            ?: throw StoragePeriodBeginningException("invalidField", "Chưa chọn kỳ kho", null)
        //Ktra xem da ton tai nhap so du dau ki chua neu da nhap roi thi khong cho nhập nữa.
        //Ktra xem đã phát sinh chứng từ trong kho chưa, nếu trong kho đã phát sinh chứng từ thì không cho nhập nữa
        validateCreate(storageId)
        //Nếu ok thì lưu vào storage_period_beginning, tạo chứng từ cho mỗi mã chứng từ, tạo log, tạo chi tiết chứng từ.

        createStoragePeriodBeginning(storagePeriodBeginningRequestDTOList)

    }

    private fun createStoragePeriodBeginning(storagePeriodBeginningRequestDTOList: List<StoragePeriodBeginningRequestDTO>): List<StoragePeriodBeginning?> {
        //Nếu ok thì lưu vào storage_period_beginning, tạo chứng từ cho mỗi mã chứng từ, tạo log, tạo chi tiết chứng từ.
        //Save all vào storage_period_beginning
        val pharmaMap = getPharmas(storagePeriodBeginningRequestDTOList.mapNotNull { it.pharmaCode })

        val storageBeginnings = storagePeriodBeginningRepository.saveAll(
            storagePeriodBeginningRequestDTOList.map {
                StoragePeriodBeginning(
                    storagePeriodId = it.storagePeriodId,
                    storageId = it.storageId,
                    pharmaId = pharmaMap[it.pharmaCode]?.id,
                    pharmaCode = it.pharmaCode,
                    unitId = pharmaMap[it.pharmaCode]?.unitStorageId,
                    batchNumber = it.batchNumber,
                    docRef = null,
                    docCode = it.docCode,
                    pricePurchase = it.pricePurchase,
                    priceCost = it.priceCost,
                    priceSell = it.priceSell,
                    quantity = it.quantity,
                    expireDate = it.expireDate,
                    status = StoragePeriodBeginningStatus.PENDING_CONFIRMATION,
                    isActive = true,
                )
            }
        )
        //Luu chung tu
        val storageStockQuantityFeignListRequest = storageBeginnings.map { data ->
            StorageStockQuantityFeignRequest(
                storageId = data.storageId!!,
                pharmaId = data.pharmaId!!,
                batchNumber = data.batchNumber!!,
                docRef = null,
                docCode = data.docCode!!,
                pricePurchase = data.pricePurchase!!,
                priceCost = data.priceCost!!,
                priceSell = data.priceSell!!,
                quantity = data.quantity!!,
                expireDate = data.expireDate!!,
                unitId = data.unitId!!,
            )
        }
        pharmaClient.updateStorageStockQuantity(storageStockQuantityFeignListRequest).takeIf {
            it.status == HttpStatus.OK.value()
        }?.data?.run {
            //Gán lại vào storage beginning dựa vào docRef
            val assignDocIds = storageBeginnings.map {
                it.docRef = this[it.docCode]?.id
                it
            }
            storagePeriodBeginningRepository.saveAll(assignDocIds)
        }

        return storageBeginnings

    }

    private fun validateCreate(storageId: UUID) {
        //Ktra xem da ton tai nhap so du dau ki chua neu da nhap roi thi khong cho nhập nữa.
        if (
            storagePeriodBeginningRepository.existsStoragePeriodBeginningByStorageId(storageId)
        ) throw StoragePeriodBeginningException("existed", "Đã tồn tại số dư đầu kỳ của kho, không thể thao tác")
        //Ktra xem đã phát sinh chứng từ trong kho chưa, nếu trong kho đã phát sinh chứng từ thì không cho nhập nữa
        if (
            storagePeriodBeginningRepository.existsStockDocumentByStorageId(storageId)
        ) throw StoragePeriodBeginningException(
            "stockDocumentExisted",
            "Đã tồn tại chứng từ của kho, không thể thao tác"
        )

    }

    private fun getKey(req: StoragePeriodBeginningRequestDTO): String {
        return "${safeKeyPart(req.storageId)}_${safeKeyPart(req.pharmaCode)}_${safeKeyPart(req.batchNumber)}_${
            safeKeyPart(req.docCode)
        }_${safeKeyPart(req.storagePeriodId)}"
    }

    private fun getKey(entity: StoragePeriodBeginning): String {
        return "${safeKeyPart(entity.storageId)}_${safeKeyPart(entity.pharmaCode)}_${safeKeyPart(entity.batchNumber)}_${
            safeKeyPart(entity.docCode)
        }_${safeKeyPart(entity.storagePeriodId)}"
    }

    private fun getPharmas(codes: Collection<String>): Map<String?, Pharma> {
        return pharmaService.getPharmaByCodes(codes = codes)
            .associateBy { it.code }
    }

    fun createUpdateStoragePeriodBeginning(requests: List<StoragePeriodBeginningRequestDTO>) {
        if (requests.isEmpty()) return

        val storageIds = mutableSetOf<UUID>()
        val pharmaCodes = mutableSetOf<String>()
        val docCodes = mutableSetOf<String>()
        val batchNumbers = mutableSetOf<String>()
        val stockPeriodIds = mutableSetOf<UUID>()

        for (req in requests) {
            req.storageId?.let { storageIds.add(it) }
            req.storagePeriodId?.let { stockPeriodIds.add(it) }
            req.pharmaCode?.let { pharmaCodes.add(it) }
            req.docCode.let { docCodes.add(it) }
            req.batchNumber?.let { batchNumbers.add(it) }
        }


        val candidateRecords = storagePeriodBeginningRepository.getStoragePeriodBeginningList(
            storageIds,
            pharmaCodes = pharmaCodes,
            docCodes = docCodes,
            batchNumbers = batchNumbers,
            stockPeriodIds = stockPeriodIds
        )

        val wantedKeys = requests.map {
            getKey(it)
        }.toSet()

        val existingMap = candidateRecords.filter { entity ->
            val key = getKey(entity)
            wantedKeys.contains(key)
        }.associateBy {
            getKey(it)
        }


        val pharmaMap = getPharmas(pharmaCodes)
        val toSave = requests.map { req ->
            val key = getKey(req)

            val entity = existingMap[key]?.apply {
                storagePeriodId = req.storagePeriodId
                storageId = req.storageId
                pharmaId = pharmaMap[req.pharmaCode]?.id
                pharmaCode = req.pharmaCode
                unitId = pharmaMap[req.pharmaCode]?.unitStorageId
                batchNumber = req.batchNumber
                docRef = null
                docCode = req.docCode
                pricePurchase = req.pricePurchase
                priceCost = req.priceCost
                priceSell = req.priceSell
                quantity = req.quantity
                expireDate = req.expireDate
                status = StoragePeriodBeginningStatus.PENDING_CONFIRMATION
                isActive = true
            } ?: StoragePeriodBeginning(
                storagePeriodId = req.storagePeriodId,
                storageId = req.storageId,
                pharmaId = pharmaMap[req.pharmaCode]?.id,
                pharmaCode = req.pharmaCode,
                unitId = pharmaMap[req.pharmaCode]?.unitStorageId,
                batchNumber = req.batchNumber,
                docRef = null,
                docCode = req.docCode,
                pricePurchase = req.pricePurchase,
                priceCost = req.priceCost,
                priceSell = req.priceSell,
                quantity = req.quantity,
                expireDate = req.expireDate,
                status = StoragePeriodBeginningStatus.PENDING_CONFIRMATION,
                isActive = true,
            )
            entity
        }
        storagePeriodBeginningRepository.saveAll(toSave)
    }

    fun confirmed(requestList: List<StoragePeriodBeginningRequestDTO>) {
//        if (requestList.isEmpty()) return
//        requestList[0].storageId
//            ?: throw StoragePeriodBeginningException("invalidField", "Chưa chọn kho", null)
//        requestList[0].storagePeriodId
//            ?: throw StoragePeriodBeginningException("invalidField", "Chưa chọn kỳ kho", null)
////        createUpdateStoragePeriodBeginning(storagePeriodBeginningRequestDTOList)
//        val pharmaMap = getPharmas(requestList.mapNotNull { it.pharmaCode })
//        val storageStockQuantityFeignListRequest = requestList.map { data ->
//            StorageStockQuantityFeignRequest(
//                storageId = data.storageId!!,
//                pharmaId = pharmaMap[data.pharmaCode]?.id!!,
//                batchNumber = data.batchNumber!!,
//                docRef = null,
//                docCode = data.docCode,
//                pricePurchase = data.pricePurchase!!,
//                priceCost = data.priceCost!!,
//                priceSell = data.priceSell!!,
//                quantity = data.quantity!!,
//                expireDate = data.expireDate!!,
//                unitId = data.unitId,
//            )
//        }
//        if (storageStockQuantityFeignListRequest.isNotEmpty()) {
//            pharmaClient.updateStorageStockQuantity(storageStockQuantityFeignListRequest)
//        }
//        updateConfirmedStoragePeriodBeginning(requestList)
    }

    fun updateConfirmedStoragePeriodBeginning(requests: List<StoragePeriodBeginningRequestDTO>) {
        if (requests.isEmpty()) return

        val storageIds = mutableSetOf<UUID>()
        val pharmaCodes = mutableSetOf<String>()
        val docCodes = mutableSetOf<String>()
        val batchNumbers = mutableSetOf<String>()
        val stockPeriodIds = mutableSetOf<UUID>()

        for (req in requests) {
            req.storageId?.let { storageIds.add(it) }
            req.storagePeriodId?.let { stockPeriodIds.add(it) }
            req.pharmaCode?.let { pharmaCodes.add(it) }
            req.docCode.let { docCodes.add(it) }
            req.batchNumber?.let { batchNumbers.add(it) }
        }

        val candidateRecords = storagePeriodBeginningRepository.getStoragePeriodBeginningList(
            storageIds,
            pharmaCodes = pharmaCodes,
            docCodes = docCodes,
            batchNumbers = batchNumbers,
            stockPeriodIds = stockPeriodIds
        )

        val wantedKeys = requests.mapTo(mutableSetOf()) {
            getKey(it)
        }

        val existingRecords = candidateRecords.filter { entity ->
            val key = getKey(entity)
            key in wantedKeys
        }
        existingRecords.forEach { it.status = StoragePeriodBeginningStatus.CONFIRMED }
        storagePeriodBeginningRepository.saveAll(existingRecords)
    }


    fun notConfirmed(storagePeriodBeginningRequestDTOList: List<StoragePeriodBeginningRequestDTO>) {
        if (storagePeriodBeginningRequestDTOList.isEmpty()) return
        storagePeriodBeginningRequestDTOList.get(0).storageId
            ?: throw StoragePeriodBeginningException("invalidField", "Chưa chọn kho", null)
        storagePeriodBeginningRequestDTOList.get(0).storagePeriodId
            ?: throw StoragePeriodBeginningException("invalidField", "Chưa chọn kỳ kho", null)
//        createUpdateStoragePeriodBeginning(storagePeriodBeginningRequestDTOList);
        updateNotConfirmedStoragePeriodBeginning(storagePeriodBeginningRequestDTOList)
    }

    fun updateNotConfirmedStoragePeriodBeginning(requests: List<StoragePeriodBeginningRequestDTO>) {
        if (requests.isEmpty()) return
        val storageIds = mutableSetOf<UUID>()
        val pharmaCodes = mutableSetOf<String>()
        val docCodes = mutableSetOf<String>()
        val batchNumbers = mutableSetOf<String>()
        val stockPeriodIds = mutableSetOf<UUID>()

        for (req in requests) {
            req.storageId?.let { storageIds.add(it) }
            req.storagePeriodId?.let { stockPeriodIds.add(it) }
            req.pharmaCode?.let { pharmaCodes.add(it) }
            req.docCode.let { docCodes.add(it) }
            req.batchNumber?.let { batchNumbers.add(it) }
        }


        val candidateRecords = storagePeriodBeginningRepository.getStoragePeriodBeginningList(
            storageIds,
            pharmaCodes = pharmaCodes,
            docCodes = docCodes,
            batchNumbers = batchNumbers,
            stockPeriodIds = stockPeriodIds
        )

        val wantedKeys = requests.mapTo(mutableSetOf()) {
            getKey(it)
        }

        val existingRecords = candidateRecords.filter { entity ->
            val key = getKey(entity)
            key in wantedKeys
        }

        existingRecords.forEach {
            it.status = StoragePeriodBeginningStatus.NOT_CONFIRMED
            it.isActive = false
        }
        storagePeriodBeginningRepository.saveAll(existingRecords)
    }


    fun getByStorageId(storageId: UUID): List<StoragePeriodBeginningStorageProjection> {
        return storagePeriodBeginningRepository.getByStorageId(storageId)
    }

    fun validateStockPeriod(storageId: UUID?, stockPeriodId: UUID?) {
        if (storageId == null || stockPeriodId == null) return

        val periods = storagePeriodBeginningRepository.getByStorageId(storageId)
        if (periods.isEmpty()) return

        val period = stockPeriodRepository.findById(stockPeriodId)
            .orElseThrow { StoragePeriodBeginningException("notFound", "Không tìm thấy kỳ kho", null) }

        val start = period.startDate
            ?: throw StoragePeriodBeginningException("invalidDate", "Thiếu ngày bắt đầu", null)
        val end = period.endDate
            ?: throw StoragePeriodBeginningException("invalidDate", "Thiếu ngày kết thúc", null)

        if (!start.isAfter(LocalDate.now())) {
            throw StoragePeriodBeginningException("invalidStart", "Kỳ kho phải bắt đầu sau ngày hiện tại", null)
        }

        // Kiểm tra overlap với các kỳ khác (không tính chính nó)
        val hasOverlap = periods.any { existing ->
            if (existing.getStoragePeriodId() == stockPeriodId) return@any false
            val s = existing.getStartDate()
            val e = existing.getEndDate()
            s != null && e != null && !(end.isBefore(s) || start.isAfter(e))
        }

        if (hasOverlap) {
            throw StoragePeriodBeginningException("invalidField", "Kỳ kho chọn bị trùng thời gian", null)
        }
    }

    fun validateData(storagePeriodBeginningRequestDTOList: List<StoragePeriodBeginningRequestDTO>) {
        if (storagePeriodBeginningRequestDTOList.isEmpty()) return

        val pharmaCodes = storagePeriodBeginningRequestDTOList.mapNotNullTo(mutableSetOf()) { it.pharmaCode }

        val pharmaExistsList = pharmaRepository.findByCodeInAndNameIn(
            codes = pharmaCodes,
        )

        val existingPharmaKeys = pharmaExistsList.mapTo(mutableSetOf()) { it.code }

        val missingPharma = pharmaCodes.filter { it !in existingPharmaKeys }
        if (missingPharma.isNotEmpty()) {
            val missingPharmaCodes = mutableSetOf<String>()

            missingPharma.forEach { key ->
                val parts = key.split("_")
                if (parts.size == 2) {
                    val code = parts[0]
                    val name = parts[1]
                    missingPharmaCodes.add(code)
                }
            }

            val messageParts = mutableListOf<String>()
            if (missingPharmaCodes.isNotEmpty()) {
                messageParts.add("Mã dược không tồn tại: ${missingPharmaCodes.joinToString(", ")}")
            }
//            if (missingPharmaNames.isNotEmpty()) {
//                messageParts.add("Tên dược không tồn tại: ${missingPharmaNames.joinToString(", ")}")
//            }

            if (messageParts.isNotEmpty()) {
                throw StoragePeriodBeginningException(
                    "invalidField",
                    messageParts.joinToString("; "),
                    null
                )
            }
        }
    }

    fun downloadImportTemplate(searchModel: SearchStoragePeriodBeginningRequestDTO): ByteArray? {
        val storagePeriodBeginningProjectionList =
            search(searchModel, Pageable.unpaged()).content;
        val templateStream =
            this::class.java.getResourceAsStream("/import-template/storage-period-beginning-template.xlsx")
                ?: throw FileNotFoundException("Không tìm thấy file template.xlsx trong thư mục resources")
        val dtoList = StoragePeriodBeginningMapper.mapToDTOList(storagePeriodBeginningProjectionList)
        return EasyExcel.writeExcelFromTemplate(templateStream, dtoList)
    }

    fun importFromTemplate(file: MultipartFile): List<StoragePeriodBeginningDTO> {
        val response =
            ExcelImport.builder(StoragePeriodBeginningDTO::class.java)
//                 Nếu đọc theo batch thì dùng cái này
//                .successHandler { success ->
//                    println("success: $success")
//                }
//                .readListener { successList, errors, handler ->
//                    DefaultPageReadRowListener(
//                        successList = successList,
//                        errors = errors,
//                        successHandler = handler,
//                        batchSize = 10,
//                    )
//                }
                .build()
                .import(file.inputStream)
        return response.successList
    }

}