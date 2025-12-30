package vn.vietlife.paraclinicalservice.lab.pending_specimen_collection

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.constant.paraclinical.ClsServiceResultHeaderStatus
import vn.vietlife.paraclinicalservice.business.service.LabServiceResultHeaderService
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.feign.common.OutpatientClient
import java.util.*

@Service
class PendingSpecimenCollectionService(
    val labServiceResultHeaderService: LabServiceResultHeaderService,
    val pendingSpecimenCollectionRepository: PendingSpecimenCollectionRepository,
    val outpatientClient: OutpatientClient,
    val requestUtils: RequestUtils
) {
    fun search(
        searchModel: PendingSpecimenCollectionSearch,
        pageable: Pageable
    ): Page<PendingSpecimenCollectionSearchResponse> {
        return pendingSpecimenCollectionRepository.search(
            searchModel,
            requestUtils.getUserId(),
            requestUtils.getSiteId(),
            pageable
        )
    }

    @Transactional
    fun moveRegisterOrderSendOut(registerOrderId: UUID) {
        labServiceResultHeaderService.findAllByRegisterOrderId(registerOrderId).forEach {
            it.status = ClsServiceResultHeaderStatus.RECEIVED
        }
        outpatientClient.updateRegisterOrderSendOut(registerOrderId)
    }
}
