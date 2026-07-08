package vn.vietlife.reportservice.form.service

import org.springframework.transaction.annotation.Transactional
import org.springframework.stereotype.Service
import vn.vietlife.reportservice.form.payload.projection.EmployeeProjection
import vn.vietlife.reportservice.form.repository.CategoryRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.mapper.toMapParams
import java.awt.Image
import javax.imageio.ImageIO


@Service
@Transactional(readOnly = true) // P4: bao cao chi doc -> chay tren read-replica
class CategoryReportService(
    private val requestUtils: RequestUtils,
    private val categoryRepository: CategoryRepository,
) {
    fun site(): MutableMap<String, Any?> {
        val siteParams = categoryRepository.findSiteInfo(requestUtils.getSiteId()!!).toMapParams().toMutableMap()
        siteParams["LOGO"] = getLogo()
        return siteParams
    }

    fun headerParams(): MutableMap<String, Any?> {
        return mutableMapOf(
            "A4_PORTRAIT_HEADER" to getA4PortraitHeader(),
            "A4_LANDSCAPE_HEADER" to getA4LandscapeHeader(),
            "A5_PORTRAIT_HEADER" to getA5PortraitHeader(),
            "A5_LANDSCAPE_HEADER" to getA5LandscapeHeader()
        )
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

    fun getA4PortraitHeader(): Image? {
        val fileUrl = javaClass.getResource("/assets/header/A4_PORTRAIT_HEADER.jpeg")
        return fileUrl?.let { ImageIO.read(it) }
    }

    fun getA4LandscapeHeader(): Image? {
        val fileUrl = javaClass.getResource("/assets/header/A4_LANDSCAPE_HEADER.jpeg")
        return fileUrl?.let { ImageIO.read(it) }
    }

    fun getA5PortraitHeader(): Image? {
        val fileUrl = javaClass.getResource("/assets/header/A5_PORTRAIT_HEADER.jpeg")
        return fileUrl?.let { ImageIO.read(it) }
    }

    fun getA5LandscapeHeader(): Image? {
        val fileUrl = javaClass.getResource("/assets/header/A5_LANDSCAPE_HEADER.jpeg")
        return fileUrl?.let { ImageIO.read(it) }
    }

}