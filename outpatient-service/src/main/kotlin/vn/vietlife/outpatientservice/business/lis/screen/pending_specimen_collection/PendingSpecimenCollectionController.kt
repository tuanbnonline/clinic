package vn.vietlife.outpatientservice.business.lis.screen.pending_specimen_collection

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.outpatientservice.business.lis.LAB_RESOURCE
import vn.vietlife.outpatientservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse

//@Permission(Action.VIEW, Action.EDIT)
@RestController
@RequestMapping("${ENDPOINT_PREFIX}${LAB_RESOURCE}/pending-specimen-collection")
//@Permission(dataSource = DataSource.DATABASE, Action.VIEW, Action.EDIT, Action.DELETE)
class PendingSpecimenCollectionController(val pendingSpecimenCollectionService: PendingSpecimenCollectionService) {
    //Cho tiep nhan mau
    @GetMapping("/search")
    fun search(
        searchModel: PendingSpecimenCollectionSearch, pageable: Pageable
    ): BaseResponse {
        return BaseResponse(pendingSpecimenCollectionService.search(searchModel, pageable))
    }

    //Chuyen XN sang gui ngoai
    @PostMapping("/{registerOrderNumber}/move-send-out")
    fun moveRegisterOrderSendOut(
        @PathVariable registerOrderNumber: String
    ): Any {
        return BaseResponse(pendingSpecimenCollectionService.moveRegisterOrderSendOut(registerOrderNumber))
    }
}