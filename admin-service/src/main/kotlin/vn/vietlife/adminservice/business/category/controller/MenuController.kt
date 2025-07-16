package vn.vietlife.adminservice.business.category.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.category.service.impl.MenuService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/menus")
class MenuController(
    private val menuService: MenuService,
) {

    @GetMapping("/active")
    fun findAllActive() = BaseResponse(menuService.getAllActive())
}