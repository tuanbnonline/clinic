//package vn.vietlife.reportservice.paraclinical.service
//
//import net.sf.jasperreports.engine.JasperCompileManager
//import net.sf.jasperreports.engine.JasperExportManager
//import net.sf.jasperreports.engine.JasperFillManager
//import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource
//import org.springframework.stereotype.Service
//import vn.vietlife.reportservice.paraclinical.repository.ParaclinicalRepository
//import java.time.format.DateTimeFormatter
//import java.util.*
//
//@Service
//class ParaclinicalService(
//    private val paraclinicalRepository: ParaclinicalRepository
//) {
//    fun printRadiology(serviceResultRadiologyId: UUID): ByteArray {
//        val radiologyItem = paraclinicalRepository.getDataPrintRadiology(serviceResultRadiologyId)
//        val reportStream =
//            this::class.java.getResourceAsStream("/jasper-templates/paraclinical/radiology_template.jrxml")
//                ?: throw RuntimeException("Không tìm thấy file radiology_template.jrxml")
//        val jasperReport = JasperCompileManager.compileReport(reportStream)
//
//        val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
//        val orderAt = radiologyItem.orderAt?.format(dateFormatter) ?: ""
//
//        val params = hashMapOf<String, Any>(
//            "siteName" to radiologyItem.siteName.toString(),
//            "siteAddress" to radiologyItem.siteAddress.toString(),
//            "sitePhone" to radiologyItem.sitePhone.toString(),
//            "siteEmail" to radiologyItem.siteEmail.toString(),
//            "customerCode" to radiologyItem.customerCode.toString(),
//            "registerCode" to radiologyItem.registerCode.toString(),
//            "customerName" to radiologyItem.customerName.toString(),
//            "gender" to radiologyItem.gender.toString(),
//            "age" to radiologyItem.age.toString(),
//            "userOrder" to radiologyItem.userOrder.toString(),
//            "orderAt" to orderAt,
//            "serviceName" to radiologyItem.serviceName.toString(),
//            "description" to radiologyItem.description.toString(),
//            "conclusion" to radiologyItem.conclusion.toString(),
//        )
//
//        val dataSource = JRBeanCollectionDataSource(null)
//
//        val jasperPrint = JasperFillManager.fillReport(
//            jasperReport,
//            params,
//            dataSource
//        )
//        return JasperExportManager.exportReportToPdf(jasperPrint)
//    }
//
//    fun printFunctionTest(serviceResultFunctionTestId: UUID): ByteArray {
//        val functionTestItem = paraclinicalRepository.getDataPrintFunctionTest(serviceResultFunctionTestId)
//        val reportStream = this::class.java.getResourceAsStream("/jasper-templates/payment/discount_template.jrxml")
//            ?: throw RuntimeException("Không tìm thấy file invoice_template.jrxml")
//        val jasperReport = JasperCompileManager.compileReport(reportStream)
//
//        val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
//        val orderAt = functionTestItem.orderAt?.format(dateFormatter) ?: ""
//
//        val params = hashMapOf<String, Any>(
//            "siteName" to functionTestItem.siteName.toString(),
//            "siteAddress" to functionTestItem.siteAddress.toString(),
//            "sitePhone" to functionTestItem.sitePhone.toString(),
//            "siteEmail" to functionTestItem.siteEmail.toString(),
//            "customerCode" to functionTestItem.customerCode.toString(),
//            "registerCode" to functionTestItem.registerCode.toString(),
//            "customerName" to functionTestItem.customerName.toString(),
//            "gender" to functionTestItem.gender.toString(),
//            "age" to functionTestItem.age.toString(),
//            "userOrder" to functionTestItem.userOrder.toString(),
//            "orderAt" to orderAt,
//            "serviceName" to functionTestItem.serviceName.toString(),
//            "description" to functionTestItem.description.toString(),
//            "conclusion" to functionTestItem.conclusion.toString(),
//        )
//
//        val dataSource = JRBeanCollectionDataSource(null)
//
//        val jasperPrint = JasperFillManager.fillReport(
//            jasperReport,
//            params,
//            dataSource
//        )
//        return JasperExportManager.exportReportToPdf(jasperPrint)
//    }
//}