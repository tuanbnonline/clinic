package vn.vietlife.paraclinicalservice.lab.pending_specimen_collection

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.paraclinicalservice.constant.ENDPOINT_PREFIX
import vn.vietlife.paraclinicalservice.constant.LAB_RESOURCE
import vn.vietlife.utils.payload.BaseResponse
import java.util.UUID

//@Permission(Action.VIEW, Action.EDIT)
@RestController
@RequestMapping("${ENDPOINT_PREFIX}${LAB_RESOURCE}/pending-specimen-collection")
//@Permission(dataSource = DataSource.DATABASE, Action.VIEW, Action.EDIT, Action.DELETE)
class PendingSpecimenCollectionController(val pendingSpecimenCollectionService: PendingSpecimenCollectionService) {
    //Cho tiep nhan mau
    @GetMapping("/search")
    fun search(
        searchModel: PendingSpecimenCollectionSearch, pageable: Pageable
    ) = BaseResponse(pendingSpecimenCollectionService.search(searchModel, pageable))

    //Chuyen XN sang gui ngoai
    @PostMapping("/{registerOrderId}/move-send-out")
    fun moveRegisterOrderSendOut(
        @PathVariable registerOrderId: UUID
    ) = BaseResponse(pendingSpecimenCollectionService.moveRegisterOrderSendOut(registerOrderId))

}