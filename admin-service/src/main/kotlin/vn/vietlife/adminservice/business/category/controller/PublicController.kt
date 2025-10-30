package vn.vietlife.adminservice.business.category.controller

import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.category.entity.Action
import vn.vietlife.adminservice.business.category.service.impl.ActionService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/public")
class PublicController(
    private val actionService: ActionService,
) {

    @PostMapping("actions/sync")
    fun syncActions(@RequestBody actions: List<Action>) = BaseResponse(actionService.syncActions(actions))
}