package vn.vietlife.pharmaservice.business.pharma.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.constant.pharma.StorageExportStatus
import vn.vietlife.pharmaservice.business.pharma.entity.FeePharmaStockDoc
import vn.vietlife.pharmaservice.business.pharma.repository.FeePharmaStockDocRepository
import java.util.*

@Service
@Transactional
class FeePharmaStockDocService(
    private val feePharmaStockDocRepository: FeePharmaStockDocRepository,
) {

    fun createPharmaStockDoc(feeId: UUID, stockDocId: UUID, storageStatus: StorageExportStatus): FeePharmaStockDoc {
        return feePharmaStockDocRepository.save(
            FeePharmaStockDoc(
                feeId = feeId,
                stockDocId = stockDocId,
                storageStatus = storageStatus
            )
        )
    }

    fun changeStorageStatusByFeeIdAndStockDocId(
        stockDocId: UUID,
        storageExportStatus: StorageExportStatus,
    ) {
        return feePharmaStockDocRepository.findFirstByStockDocId(
            stockDocId = stockDocId,
        ).run {
            if (this == null) {
                throw RuntimeException("Không tìm thấy FeePharmaStockDoc với ID $stockDocId")
            } else {
                this.storageStatus = storageExportStatus
            }
            feePharmaStockDocRepository.save(this)
        }
    }
}