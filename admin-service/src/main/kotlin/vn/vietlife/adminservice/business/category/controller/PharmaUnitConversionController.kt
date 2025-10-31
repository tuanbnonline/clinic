package vn.vietlife.adminservice.business.category.controller

import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.entity.PharmaUnitConversion
import vn.vietlife.adminservice.business.category.service.PharmaUnitConversionService
import vn.vietlife.adminservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/pharma-unit-conversion")
class PharmaUnitConversionController(
    private val pharmaUnitConversionService: PharmaUnitConversionService,
) {
    @GetMapping
    fun getAllPharmaUnitConversions(pharmaId: UUID) =
        BaseResponse(pharmaUnitConversionService.getAllPharmaUnitConversions(pharmaId))


    @PostMapping
    fun addPharmaUnitConversion(@RequestBody @Validated body: PharmaUnitConversion) =
        BaseResponse(pharmaUnitConversionService.addPharmaUnitConversion(body))

    @PutMapping("/{id}")
    fun editPharmaUnitConversion(@PathVariable id: UUID, @RequestBody @Validated body: PharmaUnitConversion) =
        BaseResponse(pharmaUnitConversionService.editPharmaUnitConversion(id, body))

    @DeleteMapping("/{id}")
    fun deletePharmaUniConversion(@PathVariable id: UUID) =
        BaseResponse(pharmaUnitConversionService.deletePharmaUnitConversion(id))

    @GetMapping("/conversion-rate")
    fun getConversionRate(
        @RequestParam pharmaId: UUID,
        @RequestParam sourceUnit: UUID,
        @RequestParam destinationUnit: UUID?,
        @RequestParam(defaultValue = "true") isRound: Boolean,
    ) =
        BaseResponse(
            pharmaUnitConversionService.getConversionRateCeilRound(
                pharmaId,
                sourceUnit,
                destinationUnit,
                isRound
            )
        )
}