package vn.vietlife.paraclinicalservice.lab.pending_specimen_collection

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.core.constant.Scope
import vn.vietlife.core.constant.outpatient.RegisterOrderStatus
import vn.vietlife.core.constant.outpatient.SpecimenStatus
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.feign.OutpatientClient
import java.util.UUID

@Service
class PendingSpecimenCollectionService(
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

    fun moveRegisterOrderSendOut(registerOrderId: UUID) {
        outpatientClient.updateRegisterOrderSendOut(registerOrderId)
    }
}
