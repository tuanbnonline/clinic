package vn.vietlife.outpatientservice.business.lis.screen.pending_specimen_collection

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.lis.entity.SpecimenStatus

@Service
class PendingSpecimenCollectionService(val pendingSpecimenCollectionRepository: PendingSpecimenCollectionRepository) {
    fun search(
        searchModel: PendingSpecimenCollectionSearch,
        pageable: Pageable
    ): Page<PendingSpecimenCollectionSearchResponse> {
        return pendingSpecimenCollectionRepository.search(SpecimenStatus.NEW.name, searchModel, pageable)
    }

    fun moveRegisterOrderSendOut(registerOrderNumber: String) {

    }

}
