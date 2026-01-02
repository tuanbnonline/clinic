package vn.vietlife.reportservice.form.service

import org.springframework.stereotype.Service
import vn.vietlife.reportservice.form.payload.projection.EmployeeProjection
import vn.vietlife.reportservice.form.repository.CategoryRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.mapper.toMapParams
import java.awt.Image
import javax.imageio.ImageIO


@Service
class CategoryReportService(
    private val requestUtils: RequestUtils,
    private val categoryRepository: CategoryRepository,
) {
    fun site(): MutableMap<String, Any?> {
        val siteParams = categoryRepository.findSiteInfo(requestUtils.getSiteId()!!).toMapParams().toMutableMap()
        siteParams["LOGO"] = getLogo()
        return siteParams
    }

    fun findEmployeeById(): MutableMap<String, Any?> {
        val employee: EmployeeProjection? =
            categoryRepository.getEmployeeById(requestUtils.getEmployeeId()!!).firstOrNull()
        val params: MutableMap<String, Any?> = employee?.toMapParams()?.toMutableMap() ?: mutableMapOf()
        return params
    }

    fun qr(): MutableMap<String, Any?> {
        val qrParams = mutableMapOf<String, Any?>()
        qrParams["IOS_QR"] = javaClass.getResourceAsStream("/assets/ios-qr.png")
        qrParams["ANDROID_QR"] = javaClass.getResourceAsStream("/assets/android-qr.png")
        return qrParams
    }

    fun getLogo(): Image? {
        val fileUrl = javaClass.getResource("/assets/logo-vietlife-clinic.png")
        return fileUrl?.let { ImageIO.read(it) }
    }

}