package vn.vietlife.minio.services

import org.springframework.web.multipart.MultipartFile
import vn.vietlife.minio.dto.ObjectFileDTO

interface FileService {
    fun uploadFiles(channel: String, files: List<MultipartFile>): List<ObjectFileDTO>
    fun deleteFiles(filePaths: List<String>)
    fun getFile(filePath: String): ByteArray?
    fun copyFile(sourceFilePath: String, targetFilePath: String): Boolean
}