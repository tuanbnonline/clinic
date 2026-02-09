package vn.vietlife.utils

import org.springframework.core.io.ClassPathResource
import java.io.FileNotFoundException
import java.io.InputStream

object FileUtils {
    fun downloadResourceByPath(path: String): InputStream? {
        val resource = ClassPathResource(path)
        if (!resource.exists()) {
            return null
        }
        return resource.inputStream
    }

    fun loadExcelTemplate(path: String): InputStream {
        return this::class.java.getResourceAsStream(path)
            ?: throw FileNotFoundException("Không tìm thấy template: $path")
    }

}