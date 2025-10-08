//package vn.vietlife.reportservice.paraclinical.controller
//
//import org.springframework.http.HttpHeaders
//import org.springframework.http.MediaType
//import org.springframework.http.ResponseEntity
//import org.springframework.web.bind.annotation.GetMapping
//import org.springframework.web.bind.annotation.PathVariable
//import org.springframework.web.bind.annotation.RequestMapping
//import org.springframework.web.bind.annotation.RestController
//import vn.vietlife.reportservice.paraclinical.service.ParaclinicalService
//import java.util.*
//
//@RestController
//@RequestMapping("/api/v1/paraclinical/print")
//class ParacilicalController(
//    private val paraclinicalService: ParaclinicalService
//) {
//
//    @GetMapping("radiology/{serviceResultRadiologyId}")
//    fun printRadiology(@PathVariable serviceResultRadiologyId: UUID): ResponseEntity<ByteArray> {
//        // 1. Lấy PDF bytes trực tiếp từ service
//        val pdfBytes = paraclinicalService.printRadiology(serviceResultRadiologyId)
//
//        // 2. Trả về ResponseEntity
//        return ResponseEntity.ok()
//            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=radiology.pdf")
//            .contentType(MediaType.APPLICATION_PDF)
//            .body(pdfBytes)
//    }
//
//    @GetMapping("advance/{serviceResultFunctionTestId}")
//    fun printFunctionTest(@PathVariable serviceResultFunctionTestId: UUID): ResponseEntity<ByteArray> {
//        val pdfBytes = paraclinicalService.printFunctionTest(serviceResultFunctionTestId)
//
//        return ResponseEntity.ok()
//            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=function-test.pdf")
//            .contentType(MediaType.APPLICATION_PDF)
//            .body(pdfBytes)
//    }
//}