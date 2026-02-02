package vn.vietlife.adminservice.business.category.service.impl

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.adminservice.business.category.dto.request.SearchStoragePeriodBeginningRequestDTO
import vn.vietlife.adminservice.business.category.dto.request.StoragePeriodBeginningRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.StoragePeriodBeginningProjection
import vn.vietlife.adminservice.business.category.dto.response.StoragePeriodBeginningStorageProjection
import vn.vietlife.adminservice.business.category.entity.StoragePeriodBeginning
import vn.vietlife.adminservice.business.category.exception.StoragePeriodBeginningException
import vn.vietlife.adminservice.business.category.repository.CategoryRepository
import vn.vietlife.adminservice.business.category.repository.PharmaRepository
import vn.vietlife.adminservice.business.category.repository.StockPeriodRepository
import vn.vietlife.adminservice.business.category.repository.StoragePeriodBeginningRepository
import vn.vietlife.adminservice.business.category.ultil.EasyExcel
import vn.vietlife.adminservice.business.category.ultil.StoragePeriodBeginningMapper
import vn.vietlife.core.constant.admin.StoragePeriodBeginningStatus
import vn.vietlife.importer.jxls.reader.ExcelImporter
import vn.vietlife.utils.feign.common.PharmaClient
import vn.vietlife.utils.feign.dto.request.pharma.StorageStockQuantityFeignRequest
import java.io.ByteArrayInputStream
import java.io.FileNotFoundException
import java.time.LocalDate
import java.util.*

@Service
@Transactional
class StoragePeriodBeginningService(
    private val storagePeriodBeginningRepository: StoragePeriodBeginningRepository,
    private val stockPeriodRepository: StockPeriodRepository,
    private val pharmaRepository: PharmaRepository,
    private val categoryRepository: CategoryRepository,
    private val pharmaClient: PharmaClient,
) {
    fun search(
        searchModel: SearchStoragePeriodBeginningRequestDTO,
        pageable: Pageable,
    ): Page<StoragePeriodBeginningProjection> {
        return storagePeriodBeginningRepository.search(searchModel, pageable)
    }

    private fun safeKeyPart(value: Any?): String {
        return value?.toString()?.trim() ?: ""
    }

    fun create(storagePeriodBeginningRequestDTOList: List<StoragePeriodBeginningRequestDTO>) {
        if(storagePeriodBeginningRequestDTOList.isNotEmpty()) {
            storagePeriodBeginningRequestDTOList.get(0).storageId
                ?: throw StoragePeriodBeginningException("invalidField", "Chưa chọn kho", null)
            storagePeriodBeginningRequestDTOList.get(0).storagePeriodId
                ?: throw StoragePeriodBeginningException("invalidField", "Chưa chọn kỳ kho", null)
            val storagePeriodBeginning = storagePeriodBeginningRequestDTOList.get(0);
            validateStockPeriod(storagePeriodBeginning.storageId, storagePeriodBeginning.storagePeriodId)
            validateData(storagePeriodBeginningRequestDTOList)
            createUpdateStoragePeriodBeginning(storagePeriodBeginningRequestDTOList);
        }
    }

    fun createUpdateStoragePeriodBeginning(requests: List<StoragePeriodBeginningRequestDTO>) {
        if (requests.isEmpty()) return

        val storageIds = mutableSetOf<UUID>()
        val pharmaIds = mutableSetOf<UUID>()
        val docRefs = mutableSetOf<UUID>()
        val batchNumbers = mutableSetOf<String>()
        val stockPeriodIds = mutableSetOf<UUID>()

        for (req in requests) {
            req.storageId?.let { storageIds.add(it) }
            req.pharmaId?.let { pharmaIds.add(it) }
            req.docRef?.let { docRefs.add(it) }
            req.batchNumber?.let { batchNumbers.add(it) }
            req.storagePeriodId?.let { stockPeriodIds.add(it) }
        }

        val storageIdList = storageIds.toList()
        val pharmaIdList = pharmaIds.toList()
        val docRefList = docRefs.toList()
        val batchNumberList = batchNumbers.toList()
        val stockPeriodList = stockPeriodIds.toList()


        val candidateRecords = storagePeriodBeginningRepository.getStoragePeriodBeginningList(
            storageIdList, pharmaIdList, docRefList, batchNumberList, stockPeriodList
        )

        val wantedKeys = requests.map { req ->
            "${safeKeyPart(req.storageId)}_" +
                    "${safeKeyPart(req.pharmaId)}_" +
                    "${safeKeyPart(req.batchNumber)}_" +
                    "${safeKeyPart(req.docRef)}_" +
                    "${safeKeyPart(req.storagePeriodId)}"
        }.toSet()

        val existingRecords = candidateRecords.filter { entity ->
            val key = "${safeKeyPart(entity.storageId)}_" +
                    "${safeKeyPart(entity.pharmaId)}_" +
                    "${safeKeyPart(entity.batchNumber)}_" +
                    "${safeKeyPart(entity.docRef)}_" +
                    "${safeKeyPart(entity.storagePeriodId)}"
            key in wantedKeys
        }

        val existingMap = existingRecords.associateBy {
            "${safeKeyPart(it.storageId)}_" +
                    "${safeKeyPart(it.pharmaId)}_" +
                    "${safeKeyPart(it.batchNumber)}_" +
                    "${safeKeyPart(it.docRef)}_" +
                    "${safeKeyPart(it.storagePeriodId)}"
        }

        val toSave = requests.map { req ->
            val key = "${safeKeyPart(req.storageId)}_" +
                    "${safeKeyPart(req.pharmaId)}_" +
                    "${safeKeyPart(req.batchNumber)}_" +
                    "${safeKeyPart(req.docRef)}_" +
                    "${safeKeyPart(req.storagePeriodId)}"

            val entity = existingMap[key] ?: StoragePeriodBeginning(
                storagePeriodId = req.storagePeriodId,
                storageId = req.storageId,
                pharmaId = req.pharmaId,
                unitId = req.unitId,
                batchNumber = req.batchNumber,
                docRef = req.docRef,
                pricePurchase = req.pricePurchase,
                priceCost = req.priceCost,
                priceSell = req.priceSell,
                quantity = req.quantity,
                expireDate = req.expireDate,
                status = StoragePeriodBeginningStatus.PENDING_CONFIRMATION,
                isActive = true,
            )
            entity.storagePeriodId = req.storagePeriodId
            entity.storageId = req.storageId
            entity.pharmaId = req.pharmaId
            entity.unitId = req.unitId
            entity.batchNumber = req.batchNumber
            entity.docRef = req.docRef
            entity.pricePurchase = req.pricePurchase
            entity.priceCost = req.priceCost
            entity.priceSell = req.priceSell
            entity.quantity = req.quantity
            entity.expireDate = req.expireDate
            entity.status = StoragePeriodBeginningStatus.PENDING_CONFIRMATION
            entity.isActive = true
            entity
        }
        storagePeriodBeginningRepository.saveAll(toSave)
    }

    fun confirmed(storagePeriodBeginningRequestDTOList: List<StoragePeriodBeginningRequestDTO>) {
        if(storagePeriodBeginningRequestDTOList.isEmpty()) return
        storagePeriodBeginningRequestDTOList.get(0).storageId
            ?: throw StoragePeriodBeginningException("invalidField", "Chưa chọn kho", null)
        storagePeriodBeginningRequestDTOList.get(0).storagePeriodId
            ?: throw StoragePeriodBeginningException("invalidField", "Chưa chọn kỳ kho", null)
        createUpdateStoragePeriodBeginning(storagePeriodBeginningRequestDTOList);
        val storageStockQuantityFeignListRequest = mutableListOf<StorageStockQuantityFeignRequest>();
        storagePeriodBeginningRequestDTOList.forEach { data ->
            val storageStockQuantityFeignRequest = StorageStockQuantityFeignRequest(
                storageId = data.storageId,
                pharmaId = data.pharmaId,
                batchNumber = data.batchNumber,
                docRef = data.docRef,
                pricePurchase = data.pricePurchase,
                priceCost = data.priceCost,
                priceSell = data.priceSell,
                quantity = data.quantity,
                expireDate = data.expireDate,
                docDate = data.docDate,
                status = data.status?.name,
            )
            storageStockQuantityFeignListRequest.add(storageStockQuantityFeignRequest)
        }
        if(storageStockQuantityFeignListRequest.isNotEmpty()) {
            pharmaClient.updateStorageStockQuantity(storageStockQuantityFeignListRequest)
        }
        updateConfirmedStoragePeriodBeginning(storagePeriodBeginningRequestDTOList)
    }

    fun updateConfirmedStoragePeriodBeginning(requests: List<StoragePeriodBeginningRequestDTO>) {
        if (requests.isEmpty()) return

        val storageIds = mutableSetOf<UUID>()
        val pharmaIds = mutableSetOf<UUID>()
        val docRefs = mutableSetOf<UUID>()
        val batchNumbers = mutableSetOf<String>()
        val stockPeriodIds = mutableSetOf<UUID>()

        for (req in requests) {
            req.storageId?.let { storageIds.add(it) }
            req.pharmaId?.let { pharmaIds.add(it) }
            req.docRef?.let { docRefs.add(it) }
            req.batchNumber?.let { batchNumbers.add(it) }
            req.storagePeriodId?.let { stockPeriodIds.add(it) }
        }

        val storageIdList = storageIds.toList()
        val pharmaIdList = pharmaIds.toList()
        val docRefList = docRefs.toList()
        val batchNumberList = batchNumbers.toList()
        val stockPeriodList = stockPeriodIds.toList()


        val candidateRecords = storagePeriodBeginningRepository.getStoragePeriodBeginningList(
            storageIdList, pharmaIdList, docRefList, batchNumberList, stockPeriodList
        )

        val wantedKeys = requests.map { req ->
            "${safeKeyPart(req.storageId)}_" +
                    "${safeKeyPart(req.pharmaId)}_" +
                    "${safeKeyPart(req.batchNumber)}_" +
                    "${safeKeyPart(req.docRef)}"
        }.toSet()

        val existingRecords = candidateRecords.filter { entity ->
            val key = "${safeKeyPart(entity.storageId)}_" +
                    "${safeKeyPart(entity.pharmaId)}_" +
                    "${safeKeyPart(entity.batchNumber)}_" +
                    "${safeKeyPart(entity.docRef)}"
            key in wantedKeys
        }
        existingRecords.forEach { it.status = StoragePeriodBeginningStatus.CONFIRMED }
        storagePeriodBeginningRepository.saveAll(existingRecords)
    }


    fun notConfirmed(storagePeriodBeginningRequestDTOList: List<StoragePeriodBeginningRequestDTO>) {
        if(storagePeriodBeginningRequestDTOList.isEmpty()) return
        storagePeriodBeginningRequestDTOList.get(0).storageId
            ?: throw StoragePeriodBeginningException("invalidField", "Chưa chọn kho", null)
        storagePeriodBeginningRequestDTOList.get(0).storagePeriodId
            ?: throw StoragePeriodBeginningException("invalidField", "Chưa chọn kỳ kho", null)
        createUpdateStoragePeriodBeginning(storagePeriodBeginningRequestDTOList);
        updateNotConfirmedStoragePeriodBeginning(storagePeriodBeginningRequestDTOList)
    }

    fun updateNotConfirmedStoragePeriodBeginning(requests: List<StoragePeriodBeginningRequestDTO>) {
        if (requests.isEmpty()) return

        val storageIds = mutableSetOf<UUID>()
        val pharmaIds = mutableSetOf<UUID>()
        val docRefs = mutableSetOf<UUID>()
        val batchNumbers = mutableSetOf<String>()
        val stockPeriodIds = mutableSetOf<UUID>()

        for (req in requests) {
            req.storageId?.let { storageIds.add(it) }
            req.pharmaId?.let { pharmaIds.add(it) }
            req.docRef?.let { docRefs.add(it) }
            req.batchNumber?.let { batchNumbers.add(it) }
            req.storagePeriodId?.let { stockPeriodIds.add(it) }
        }

        val storageIdList = storageIds.toList()
        val pharmaIdList = pharmaIds.toList()
        val docRefList = docRefs.toList()
        val batchNumberList = batchNumbers.toList()
        val stockPeriodList = stockPeriodIds.toList()


        val candidateRecords = storagePeriodBeginningRepository.getStoragePeriodBeginningList(
            storageIdList, pharmaIdList, docRefList, batchNumberList, stockPeriodList
        )

        val wantedKeys = requests.map { req ->
            "${safeKeyPart(req.storageId)}_" +
                    "${safeKeyPart(req.pharmaId)}_" +
                    "${safeKeyPart(req.batchNumber)}_" +
                    "${safeKeyPart(req.docRef)}"
        }.toSet()

        val existingRecords = candidateRecords.filter { entity ->
            val key = "${safeKeyPart(entity.storageId)}_" +
                    "${safeKeyPart(entity.pharmaId)}_" +
                    "${safeKeyPart(entity.batchNumber)}_" +
                    "${safeKeyPart(entity.docRef)}"
            key in wantedKeys
        }

        existingRecords.forEach {
            it.status = StoragePeriodBeginningStatus.NOT_CONFIRMED
            it.isActive = false
        }
        storagePeriodBeginningRepository.saveAll(existingRecords)
    }

    //: MutableList<StoragePeriodBeginning>
    fun importExcel(file: MultipartFile,storageId:UUID) {
        val model = mutableMapOf<String, Any?>()
        val storagePeriodBeginningList: MutableList<StoragePeriodBeginning> = mutableListOf()
        model["storagePeriodBeginningList"] = storagePeriodBeginningList
        val inputStream = ByteArrayInputStream(file.bytes)
        ExcelImporter.importExcel(
            inputStream,
            "storage-period-beginning.xml",
            model,
            storagePeriodBeginningList
        )
//        val pharmaCodes = storagePharmas.mapNotNull { it.pharmaCode }
//        return saveAllByPharmaCodes(pharmaCodes, storageId)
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

        val pharmaCodeNameKeys = mutableSetOf<String>()
        val unitNames = mutableSetOf<String>()

        storagePeriodBeginningRequestDTOList.forEach { req ->
            val code = req.pharmaCode
            val name = req.pharmaName
            if (code != null && name != null) {
                pharmaCodeNameKeys.add("${safeKeyPart(code)}_${safeKeyPart(name)}")
            }
            req.unitName?.let { unitNames.add(safeKeyPart(it)) }
        }

        val pharmaExistsList = pharmaRepository.findByCodeInAndNameIn(
            codes = pharmaCodeNameKeys.map { it.split("_")[0] },
            names = pharmaCodeNameKeys.map { it.split("_")[1] }
        )

        val existingPharmaKeys = pharmaExistsList.map { p ->
            "${safeKeyPart(p.code)}_${safeKeyPart(p.name)}"
        }.toSet()

        val missingPharma = pharmaCodeNameKeys.filter { it !in existingPharmaKeys }
        if (missingPharma.isNotEmpty()) {
            val missingPharmaCodes = mutableSetOf<String>()
            val missingPharmaNames = mutableSetOf<String>()

            missingPharma.forEach { key ->
                val parts = key.split("_")
                if (parts.size == 2) {
                    val code = parts[0]
                    val name = parts[1]
                    missingPharmaCodes.add(code)
                    missingPharmaNames.add(name)
                }
            }

            val messageParts = mutableListOf<String>()
            if (missingPharmaCodes.isNotEmpty()) {
                messageParts.add("Mã dược không tồn tại: ${missingPharmaCodes.joinToString(", ")}")
            }
            if (missingPharmaNames.isNotEmpty()) {
                messageParts.add("Tên dược không tồn tại: ${missingPharmaNames.joinToString(", ")}")
            }

            if (messageParts.isNotEmpty()) {
                throw StoragePeriodBeginningException(
                    "invalidField",
                    messageParts.joinToString("; "),
                    null
                )
            }
        }

        val unitExistsList = categoryRepository.findByNameIn(
            names = unitNames.toList()
        )

        val existingUnitNames = unitExistsList.map { safeKeyPart(it) }.toSet()
        val missingUnits = unitNames.filter { it !in existingUnitNames }
        if (missingUnits.isNotEmpty()) {
            throw StoragePeriodBeginningException(
                "invalidField",
                "Đơn vị tính không tồn tại: ${missingUnits.joinToString(", ")}",
                null
            )
        }
    }

    fun downloadImportTemplate(searchModel: SearchStoragePeriodBeginningRequestDTO): ByteArray? {
        val storagePeriodBeginningProjectionList = this.storagePeriodBeginningRepository.search(searchModel, Pageable.unpaged()).content;
        val templateStream = this::class.java.getResourceAsStream("/import-template/storage-period-beginning-template.xlsx")
            ?: throw FileNotFoundException("Không tìm thấy file template.xlsx trong thư mục resources")
        val dtoList = StoragePeriodBeginningMapper.mapToDTOList(storagePeriodBeginningProjectionList)
        return EasyExcel.writeExcelFromTemplate(templateStream, dtoList)
    }

    fun importFromTemplate(file: MultipartFile): List<StoragePeriodBeginningProjection> {
        val inputStream = ByteArrayInputStream(file.bytes)
        val dtoList = EasyExcel.readExcelFromTemplate(inputStream)
        return StoragePeriodBeginningMapper.mapDTOListToProjectionList(dtoList)
    }

}