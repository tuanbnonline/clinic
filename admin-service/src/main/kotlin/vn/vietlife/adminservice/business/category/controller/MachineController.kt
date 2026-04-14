package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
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
    fun getById(
        @PathVariable
        id: UUID
    ) = BaseResponse(machineService.findById(id))

    @GetMapping
    fun getByIds(
        @RequestParam
        ids: List<UUID>
    ) = BaseResponse(machineService.getAllById(ids))

    @GetMapping("get-by-service")
    fun getByService(
        @RequestParam
        serviceId: UUID,
        @RequestParam
        serviceGroupId: UUID
    ): Any {
        return BaseResponse(machineService.getAllByServiceId(serviceId, serviceGroupId))
    }

    @GetMapping("/get-by-service-group")
    fun getByServiceGroup(
        @RequestParam
        serviceGroupId: UUID
    ): Any {
        return BaseResponse(machineService.getAllByServiceGroupId(serviceGroupId))
    }

    @GetMapping("getListMachine")
    fun getListMachine(): Any {
        return BaseResponse(machineService.getListMachineToPacs())
    }

    @GetMapping("/by-testing-type")
    fun getTestingMachines() = BaseResponse(machineService.getTestingMachines())
}
