package vn.vietlife.reportservice.payment.controller

import org.springframework.data.domain.Pageable
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.reportservice.payment.dto.DiscountSearchModel
import vn.vietlife.reportservice.payment.dto.FeeReturnSearchModel
import vn.vietlife.reportservice.payment.dto.PaymentWaitingRequestDTO
import vn.vietlife.reportservice.payment.dto.PrintFee
import vn.vietlife.reportservice.payment.dto.ServiceInsuranceSearchModel
import vn.vietlife.reportservice.payment.dto.TransactionHistorySearchModel
import vn.vietlife.reportservice.payment.dto.request.SearchPaymentDetailsRequest
import vn.vietlife.reportservice.payment.dto.request.SearchPromotionProgramReportRequest
import vn.vietlife.reportservice.payment.dto.request.SearchReceiptDetailsRequest
import vn.vietlife.reportservice.payment.dto.request.SearchServiceRevenueDetailsRequest
import vn.vietlife.reportservice.payment.dto.request.SearchUnearnedRevenueRequest
import vn.vietlife.reportservice.payment.service.PaymentService
import vn.vietlife.utils.payload.BaseResponse
import java.time.LocalDate
import java.util.*


@RestController
@RequestMapping("/api/v1/print/payment")
class PaymentController(
    private val paymentService: PaymentService
) {

    @PostMapping("discount/{discountId}")
    fun printDiscount(@PathVariable discountId: UUID): ResponseEntity<ByteArray> {
        // 1. Lấy PDF bytes trực tiếp từ service
        val pdfBytes = paymentService.printDiscount(discountId)

        // 2. Trả về ResponseEntity
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=discount.pdf")
            .contentType(MediaType.APPLICATION_PDF)
            .body(pdfBytes)
    }

    @PostMapping("advance/{feeAdvanceId}")
    fun printFeeAdvance(@PathVariable feeAdvanceId: UUID): ResponseEntity<ByteArray> {
        val pdfBytes = paymentService.printFeeAdvance(feeAdvanceId)

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=advance.pdf")
            .contentType(MediaType.APPLICATION_PDF)
            .body(pdfBytes)
    }

    @PostMapping("fee/{feeId}")
    fun printFee(
        @PathVariable feeId: UUID,
        @RequestBody request: PrintFee?,
    ): ResponseEntity<ByteArray> {
        val pdfBytes = paymentService.printFee(feeId, request?.registerId, request?.serviceComboCustomerId)

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=fee.pdf")
            .contentType(MediaType.APPLICATION_PDF)
            .body(pdfBytes)
    }

    @PostMapping("fee-return/{feeReturnId}")
    fun printFeeReturn(@PathVariable feeReturnId: UUID): ResponseEntity<ByteArray> {
        val pdfBytes = paymentService.printFeeReturn(feeReturnId)

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=return.pdf")
            .contentType(MediaType.APPLICATION_PDF)
            .body(pdfBytes)
    }

    @PostMapping("fee-cash-other/{feeCashOtherId}")
    fun printFeeCashOther(@PathVariable feeCashOtherId: UUID): ResponseEntity<ByteArray> {
        val pdfBytes = paymentService.printFeeCashOther(feeCashOtherId)

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=cash_other.pdf")
            .contentType(MediaType.APPLICATION_PDF)
            .body(pdfBytes)
    }

    @PostMapping("fee-expense/{feeExpenseId}")
    fun printFeeExpense(@PathVariable feeExpenseId: UUID): ResponseEntity<ByteArray> {
        val pdfBytes = paymentService.printFeeExpense(feeExpenseId)

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=expense.pdf")
            .contentType(MediaType.APPLICATION_PDF)
            .body(pdfBytes)
    }

    @PostMapping("fee-statements/{registerId}")
    fun printFeeStatements(@PathVariable registerId: UUID): ResponseEntity<ByteArray> {
        val pdfBytes = paymentService.printFeeStatement(registerId)

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=fee_statement.pdf")
            .contentType(MediaType.APPLICATION_PDF)
            .body(pdfBytes)
    }

    @GetMapping("bc01-tong-hop-thu-chi/{siteId}")
    fun exportBC01TongHopThuChi(
        @PathVariable siteId: UUID?,
        @RequestParam fromDate: LocalDate?,
        @RequestParam toDate: LocalDate?
    ): ResponseEntity<ByteArray> {
        val excelBytes = paymentService.exportReportBC01TongHopThuChi(siteId, fromDate, toDate)

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=tonghopthuchi.xlsx")
            .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(excelBytes)
    }

    @GetMapping("bc011-tong-thu/{siteId}")
    fun exportBC011TongThu(
        @PathVariable siteId: UUID?,
        @RequestParam fromDate: LocalDate?,
        @RequestParam toDate: LocalDate?
    ): ResponseEntity<ByteArray> {
        val excelBytes = paymentService.exportReportBC011TongThu(siteId, fromDate, toDate)

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=tongthu.xlsx")
            .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(excelBytes)
    }

    @GetMapping("bc012-chi-tiet-phieu-thu/{siteId}")
    fun exportBC012ChiTietPhieuThu(
        @PathVariable siteId: UUID?,
        @RequestParam fromDate: LocalDate?,
        @RequestParam toDate: LocalDate?,
        search: SearchReceiptDetailsRequest
    ): ResponseEntity<ByteArray> {
        val excelBytes = paymentService.exportReportBC012ChiTietPhieuThu(siteId, fromDate, toDate, search.normalize())

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=chitietphieuthu.xlsx")
            .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(excelBytes)
    }

    @GetMapping("bc013-tong-chi/{siteId}")
    fun exportBC013TongChi(
        @PathVariable siteId: UUID?,
        @RequestParam fromDate: LocalDate?,
        @RequestParam toDate: LocalDate?
    ): ResponseEntity<ByteArray> {
        val excelBytes = paymentService.exportReportBC013TongChi(siteId, fromDate, toDate)

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=tongchi.xlsx")
            .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(excelBytes)
    }

    @GetMapping("bc014-chi-tiet-phieu-chi/{siteId}")
    fun exportBC014ChiTietPhieuChi(
        @PathVariable siteId: UUID?,
        @RequestParam fromDate: LocalDate?,
        @RequestParam toDate: LocalDate?,
        search: SearchPaymentDetailsRequest
    ): ResponseEntity<ByteArray> {
        val excelBytes = paymentService.exportReportBC014ChiTietPhieuChi(siteId, fromDate, toDate, search.normalize())

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=chitietphieuchi.xlsx")
            .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(excelBytes)
    }

    @GetMapping("bc-doanh-thu-dv-chi-tiet/{siteId}")
    fun exportBCDoanhThuDVChiTiet(
        @PathVariable siteId: UUID?,
        @RequestParam fromDate: LocalDate?,
        @RequestParam toDate: LocalDate?,
        search: SearchServiceRevenueDetailsRequest
    ): ResponseEntity<ByteArray> {
        val excelBytes = paymentService.exportBCDoanhThuDVChiTiet(siteId, fromDate, toDate, search.normalize())

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=bcdoanhthudvchitiet.xlsx")
            .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(excelBytes)
    }

    @GetMapping("bc-doanh-thu-dv-chua-thuc-hien/{siteId}")
    fun exportBC023DTChuaThucHien(
        @PathVariable siteId: UUID?,
        @RequestParam fromDate: LocalDate?,
        @RequestParam toDate: LocalDate?,
        search: SearchUnearnedRevenueRequest
    ): ResponseEntity<ByteArray> {
        val excelBytes = paymentService.exportBC023DTChuaThucHien(siteId, fromDate, toDate, search.normalize())

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=bcdoanhthudvchitiet.xlsx")
            .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(excelBytes)
    }

    @GetMapping("export-payment-waiting")
    fun exportPaymentWaiting(
        search: PaymentWaitingRequestDTO?
    ): ResponseEntity<ByteArray> {
        val excelBytes = paymentService.exportPaymentWaiting(search)

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=dschothanhtoan.xlsx")
            .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(excelBytes)

    }

    @GetMapping("export-transaction-history")
    fun exportTransactionHistory(
        search: TransactionHistorySearchModel?
    ): ResponseEntity<ByteArray> {
        val excelBytes = paymentService.exportTransactionHistory(search)

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=dslichsugiaodich.xlsx")
            .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(excelBytes)
    }

    @GetMapping("export-service-insurance")
    fun exportServiceInsurance(
        search: ServiceInsuranceSearchModel?
    ): ResponseEntity<ByteArray> {
        val excelBytes = paymentService.exportServiceInsurance(search)

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=dsbaolanh.xlsx")
            .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(excelBytes)
    }

    @GetMapping("lst-fee-return")
    fun exportLstFeeReturn(
        search: FeeReturnSearchModel?
    ): ResponseEntity<ByteArray> {
        val excelBytes = paymentService.exportLstFeeReturn(search)

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=dshoanphi.xlsx")
            .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(excelBytes)
    }

    @GetMapping("lst-fee-discount")
    fun exportLstFeeDiscount(
        search: DiscountSearchModel?
    ): ResponseEntity<ByteArray> {
        val excelBytes = paymentService.exportLstFeeDiscount(search)

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=dsmiengiam.xlsx")
            .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(excelBytes)
    }

    @PostMapping("serviceInsurance/{serviceInsuranceId}")
    fun printServiceInsuranceStatement(@PathVariable serviceInsuranceId: UUID): ResponseEntity<ByteArray> {
        val pdfBytes = paymentService.printServiceInsuranceStatement(serviceInsuranceId)

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=bang_ke_bhtn.pdf")
            .contentType(MediaType.APPLICATION_PDF)
            .body(pdfBytes)
    }

    @PostMapping("serviceInsurance/pending/{registerId}")
    fun printInsuranceStatementPendingConfirm(@PathVariable registerId: UUID): ResponseEntity<ByteArray> {
        val pdfBytes = paymentService.printFeeStatementInsurancePending(registerId)

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=bang_ke_bhtn_cho_xac_nhan.pdf")
            .contentType(MediaType.APPLICATION_PDF)
            .body(pdfBytes)
    }

    @GetMapping("report-promotion-program/export")
    fun exportReportPromotionProgram(
        @ModelAttribute searchPromotionProgramReportRequest: SearchPromotionProgramReportRequest
    ): ResponseEntity<ByteArray> {
        println(searchPromotionProgramReportRequest)
        val excelBytes = paymentService.exportReportPromotionProgram(searchPromotionProgramReportRequest)

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=bc_ct_khuyenmai.xlsx")
            .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(excelBytes)
    }

    @GetMapping("hospital-fee/voucher-usage-summary/export")
    fun exportReportVoucherAggregate(): ResponseEntity<ByteArray> {
        val excelBytes = paymentService.exportReportVoucherAggregate()

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=bc_sd_voucher_tong_hop.xlsx")
            .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(excelBytes)
    }

    @GetMapping("hospital-fee/voucher-usage-detail/export")
    fun exportReportVoucherDetail(): ResponseEntity<ByteArray> {
        val excelBytes = paymentService.exportReportVoucherDetail()

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=bc_sd_voucher_chi_tiet.xlsx")
            .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(excelBytes)
    }

    @GetMapping("report-promotion-program")
    fun searchReportPromotionProgram(searchPromotionProgramReportRequest: SearchPromotionProgramReportRequest, pageable: Pageable)
        = BaseResponse(paymentService.searchReportPromotionProgram(searchPromotionProgramReportRequest, pageable))

    @GetMapping("hospital-fee/payment-details")
    fun searchPaymentReport(search: SearchPaymentDetailsRequest,
                            pageable: Pageable)
            = BaseResponse(paymentService.searchPaymentReport(search.normalize(), pageable))

    @GetMapping("hospital-fee/total-revenue")
    fun searchTotalRevenue(@RequestParam siteId: UUID?,
                                     @RequestParam fromDate: LocalDate?,
                                     @RequestParam toDate: LocalDate?,
                                     pageable: Pageable)
            = BaseResponse(paymentService.searchTotalRevenue(siteId, fromDate, toDate, pageable))

    @GetMapping("hospital-fee/unearned-revenue")
    fun searchUnearnedRevenue(search: SearchUnearnedRevenueRequest,
                           pageable: Pageable)
            = BaseResponse(paymentService.searchUnearnedRevenue(search.normalize(), pageable))

    @GetMapping("hospital-fee/total-expense")
    fun searchTotalExpense(@RequestParam siteId: UUID?,
                              @RequestParam fromDate: LocalDate?,
                              @RequestParam toDate: LocalDate?,
                              pageable: Pageable)
            = BaseResponse(paymentService.searchTotalExpense(siteId, fromDate, toDate, pageable))

    @GetMapping("hospital-fee/revenue-expense-summary")
    fun searchRevenueExpenseSummary(@RequestParam siteId: UUID?,
                           @RequestParam fromDate: LocalDate?,
                           @RequestParam toDate: LocalDate?,
                           pageable: Pageable)
            = BaseResponse(paymentService.searchRevenueExpenseSummary(siteId, fromDate, toDate, pageable))

    @GetMapping("hospital-fee/receipt-details")
    fun searchReceiptDetails(search: SearchReceiptDetailsRequest,
                             pageable: Pageable)
            = BaseResponse(paymentService.searchReceiptDetails(search.normalize(), pageable))

    @GetMapping("hospital-fee/service-revenue-details")
    fun searchServiceRevenueDetails(search: SearchServiceRevenueDetailsRequest,
                                    pageable: Pageable)
            = BaseResponse(paymentService.searchServiceRevenueDetails(search.normalize(), pageable))


    @GetMapping("hospital-fee/category/{groupCode}")
    fun getWorkingShiftCategory(@PathVariable groupCode: String) =
        BaseResponse(paymentService.getListCategoryByGroupCode(groupCode))

    @GetMapping("hospital-fee/voucher-usage-detail")
    fun searchDataReportVoucherDetail(pageable: Pageable)
            = BaseResponse(paymentService.searchDataReportVoucherDetail(pageable))

    @GetMapping("hospital-fee/voucher-usage-summary")
    fun searchDataExportReportVoucherAggregate(pageable: Pageable)
            = BaseResponse(paymentService.searchDataExportReportVoucherAggregate(pageable))
}