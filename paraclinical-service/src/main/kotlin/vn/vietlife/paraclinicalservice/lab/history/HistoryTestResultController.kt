package vn.vietlife.paraclinicalservice.lab.history

import org.springframework.beans.propertyeditors.StringTrimmerEditor
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.WebDataBinder
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.InitBinder
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.paraclinicalservice.constant.ENDPOINT_PREFIX
import vn.vietlife.paraclinicalservice.constant.LAB_RESOURCE
import vn.vietlife.utils.payload.BaseResponse

//@Permission(Action.VIEW)
@RestController
@RequestMapping("${ENDPOINT_PREFIX}${LAB_RESOURCE}")
class HistoryTestResultController(
    private val historyTestResultRepository: HistoryTestResultRepository,
) {
    @InitBinder
    fun initBinder(binder: WebDataBinder) {
        binder.registerCustomEditor(String::class.java, StringTrimmerEditor(true))
    }

    //Lich Su Xet Nghiem
    @GetMapping("/history/search")
    fun searchTestHistory(
        searchModel: TestResultHistorySearch, pageable: Pageable
    ) = BaseResponse(historyTestResultRepository.searchTestResultHistory(searchModel, pageable))


    @GetMapping("/history/by-register-id")
    fun getHistoryByRegisterId(
        searchModel: TestResultHistorySearchRegister,
        pageable: Pageable
    ) =
        BaseResponse(
            historyTestResultRepository.getHistoryByRegisterId(
                searchModel.registerId,
                searchModel.searchKeyword,
                pageable
            )
        )
}
