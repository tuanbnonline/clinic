package vn.vietlife.adminservice.business.category.service

import jakarta.transaction.Transactional
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.adminservice.business.category.dto.request.SearchStoragePharmaRequest
import vn.vietlife.adminservice.business.category.dto.response.StoragePharmaResponse
import vn.vietlife.adminservice.business.category.entity.StoragePharma
import vn.vietlife.adminservice.business.category.repository.StoragePharmaRepository
import vn.vietlife.adminservice.business.category.service.impl.PharmaService
import vn.vietlife.adminservice.business.category.service.impl.StorageService
import vn.vietlife.importer.jxls.reader.ExcelImporter
import vn.vietlife.utils.FileUtils
import vn.vietlife.utils.RequestUtils
import java.io.ByteArrayInputStream
import java.io.FileNotFoundException
import java.util.*

@Service
@Transactional
class StoragePharmaService(
    private val storagePharmaRepository: StoragePharmaRepository,
    private val requestUtils: RequestUtils,
    private val pharmaService: PharmaService,
    private val storageService: StorageService,
) {

    fun search(search: SearchStoragePharmaRequest, pageable: Pageable): Page<StoragePharmaResponse> {
        return storagePharmaRepository.search(search, pageable)
    }

    fun create(request: StoragePharma, storageId: UUID): StoragePharma {
        return storagePharmaRepository.save(request.apply {
            this.storageId = storageId
            this.siteId = requestUtils.getSiteId()
        })
    }

    fun delete(id: UUID) {
        return storagePharmaRepository.deleteById(id)
    }

    fun downloadImportTemplate(): ByteArray? {
        return FileUtils.downloadResourceByPath("import-template/storage-pharma.xlsx")?.readAllBytes()
            ?: throw FileNotFoundException("Không tìm thấy file mẫu")
    }

    fun importExcel(file: MultipartFile, storageId: UUID): MutableList<StoragePharma> {
        val model = mutableMapOf<String, Any?>()
        val storagePharmas: MutableList<StoragePharma> = mutableListOf()
        model["storagePharmas"] = storagePharmas
        val inputStream = ByteArrayInputStream(file.bytes)
        ExcelImporter.importExcel(
            inputStream,
            "storage-pharma.xml",
            model,
            storagePharmas
        )
        val pharmaCodes = storagePharmas.mapNotNull { it.pharmaCode }
        return saveAllByPharmaCodes(pharmaCodes, storageId)
    }

    /**
     * Nếu không truyền siteId, thì mặc định là dùng site gửi request
     */
    fun saveAllByPharmaCodes(codes: List<String>, storageId: UUID, siteId: UUID? = null): MutableList<StoragePharma> {

        val pharmas = pharmaService.getPharmaByCodes(codes)
        val foundCodes = pharmas.mapNotNull { it.code }
        val missingCodes = codes - foundCodes.toSet()

        if (missingCodes.isNotEmpty()) {
            throw RuntimeException("Các mã thuốc sau không tồn tại trong danh mục ${missingCodes.joinToString(separator = ", ")}")
        }

        return pharmas.map {
            StoragePharma(
                storageId = storageId,
                pharmaId = it.id,
                pharmaCode = it.code,
                pharmaTypeId = it.pharmaType,
                siteId = siteId ?: requestUtils.getSiteId(),
            )
        }.run {
            storagePharmaRepository.saveAll(this)
        }
    }

    /**
     * Nếu không truyền siteId, thì mặc định là dùng site gửi request
     */
    fun saveAllByPharmaIds(
        ids: List<UUID>,
        storageId: UUID,
        siteId: UUID = requestUtils.getSiteId()!!
    ): MutableList<StoragePharma> {

        val pharmaIdExistIds =
            storagePharmaRepository.findByStorageIdAndSiteId(storageId, siteId).mapNotNull { it.pharmaId }.toSet()
        //Những pharma đã có rồi thì bỏ qua
        val needCheckIds = ids - pharmaIdExistIds

        val pharmas = pharmaService.getPharmaByIds(needCheckIds)

        val foundIds = pharmas.mapNotNull { it.id }
        val missingIds = needCheckIds - foundIds.toSet()

        if (missingIds.isNotEmpty()) {
            throw RuntimeException("Các mã thuốc sau không tồn tại trong danh mục ${missingIds.joinToString(separator = ", ")}")
        }

        return pharmas.map {
            StoragePharma(
                storageId = storageId,
                pharmaId = it.id,
                pharmaCode = it.code,
                pharmaTypeId = it.pharmaType,
                siteId = siteId,
            )
        }.run {
            storagePharmaRepository.saveAll(this)
        }
    }
}