package vn.vietlife.minio.services

import org.springframework.web.multipart.MultipartFile
import vn.vietlife.minio.dto.ObjectFileDTO

interface FileService {
    fun uploadFiles(channel: String, files: Array<MultipartFile>): List<ObjectFileDTO>?

    fun getFile(filePath: String): ByteArray?
}