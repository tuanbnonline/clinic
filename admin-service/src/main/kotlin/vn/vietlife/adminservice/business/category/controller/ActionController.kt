package vn.vietlife.adminservice.business.category.controller

import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.category.entity.Action
import vn.vietlife.adminservice.business.category.service.impl.ActionService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/actions")
class ActionController(
    private val actionService: ActionService,
) {

    /**
     * Sync actions từ FE (deprecated - chỉ dùng để backward compatibility)
     * Khuyến nghị: Sử dụng syncFromEnum() thay vì endpoint này
     */
    @PostMapping("/sync")
    fun syncActions(@RequestBody actions: List<Action>) = BaseResponse(actionService.syncActions(actions))

    /**
     * Sync actions từ BE enum (recommended)
     * BE enum Action là source of truth
     */
    @PostMapping("/sync-from-enum")
    fun syncActionsFromEnum() = BaseResponse(actionService.syncActionsFromEnum())
}