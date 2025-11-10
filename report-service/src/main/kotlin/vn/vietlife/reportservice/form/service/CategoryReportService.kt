package vn.vietlife.reportservice.form.service

import org.springframework.stereotype.Service
import vn.vietlife.reportservice.form.repository.CategoryRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.mapper.toMapParams


@Service
class CategoryReportService(
    private val requestUtils: RequestUtils,
    private val categoryRepository: CategoryRepository,
) {
    fun site(): MutableMap<String, Any?> {
        val siteParams = categoryRepository.findSiteInfo(requestUtils.getSiteId()!!).toMapParams().toMutableMap()
        siteParams["LOGO"] = javaClass.getResourceAsStream("/assets/logo-vietlife-clinic.png")
        return siteParams
    }

    fun qr(): MutableMap<String, Any?> {
        val qrParams = mutableMapOf<String, Any?>()
        qrParams["IOS_QR"] = javaClass.getResourceAsStream("/assets/ios-qr.png")
        qrParams["ANDROID_QR"] = javaClass.getResourceAsStream("/assets/android-qr.png")
        return qrParams
    }
}