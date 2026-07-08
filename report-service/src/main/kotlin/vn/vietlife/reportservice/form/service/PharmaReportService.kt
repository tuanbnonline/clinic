package vn.vietlife.reportservice.form.service

import org.springframework.transaction.annotation.Transactional
import net.sf.jasperreports.engine.JasperCompileManager
import net.sf.jasperreports.engine.JasperExportManager
import net.sf.jasperreports.engine.JasperFillManager
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource
import org.jooq.DSLContext
import org.springframework.stereotype.Service
//import vn.vietlife.jooq.hms.tables.references.PATIENT

@Service
@Transactional(readOnly = true) // P4: bao cao chi doc -> chay tren read-replica
class PharmaReportService(
    private val dslContext: DSLContext
) {
//    fun getAllCustomers(): List<Map<String, Any>> {
//        return dslContext.select()
//            .from(PATIENT)
//            .fetchMaps()
//    }

    fun exportJasperPdf(): ByteArray {
        val jrxml = this::class.java.getResourceAsStream("/jasper-templates/register-order.jrxml")
        val jasperReport = JasperCompileManager.compileReport(jrxml)

        val items: List<Map<String, Any?>> = listOf(
            mapOf("categoryName" to "Huyết học", "serviceCode" to "HH001", "testName" to "Công thức máu", "note" to ""),
            mapOf(
                "categoryName" to "Huyết học",
                "serviceCode" to "HH010",
                "testName" to "Định nhóm máu",
                "note" to "ABO"
            ),
            mapOf("categoryName" to "Sinh hóa", "serviceCode" to "SH002", "testName" to "Glucose máu", "note" to "")
        )
        val dataSource = JRBeanCollectionDataSource(items)

        val params = hashMapOf<String, Any?>(
            "P_HOSPITAL_NAME" to "BỆNH VIỆN TỈNH X",
            "P_DEPARTMENT" to "KHOA XÉT NGHIỆM",
            "P_ADDRESS" to "123 Đường Y, TP. Z",
            "P_LOGO" to null, // hoặc BufferedImage
            "P_PATIENT_NAME" to "Nguyễn Văn A",
            "P_GENDER" to "Nam",
            "P_GENDER" to "Nam",
            "P_BIRTH_YEAR" to "1985",
            "P_AGE" to "40",
            "P_PATIENT_ADDRESS" to "Phường 1, Quận 1",
            "P_PATIENT_CODE" to "BN000123",
            "P_VISIT_CODE" to "LK2025-0001",
            "P_INSURANCE_NO" to "HT123456789",
            "P_ORDER_CODE" to "CDXN-000567",
            "P_ORDER_DATETIME" to java.util.Date(),
            "P_DOCTOR_NAME" to "BS. Trần B",
            "P_NOTES" to "Nhịn ăn 8 giờ trước khi lấy mẫu"
        )

        val jasperPrint = JasperFillManager.fillReport(jasperReport, params, dataSource)
        return JasperExportManager.exportReportToPdf(jasperPrint)
    }
}