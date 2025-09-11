package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.category.dto.request.MachineSearchModel
import vn.vietlife.adminservice.business.category.service.impl.MachineService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/machines")
class MachineController(
    private val machineService: MachineService
) {
    @GetMapping("/search")
    fun search(searchModel: MachineSearchModel, pageable: Pageable): Any {
        return BaseResponse(machineService.search(searchModel, pageable))
    }

    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID) = BaseResponse(machineService.findById(id))

}
