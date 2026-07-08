package vn.vietlife.minio.services.impl

import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.minio.dto.ObjectFileDTO
import vn.vietlife.minio.services.FileService
import vn.vietlife.minio.services.MinioService
import vn.vietlife.minio.utils.Constants
import vn.vietlife.minio.utils.Utils
import java.io.File

@Service
class FileServiceImpl(
    private val minioService: MinioService
) : FileService {
    private final val logger: Logger = LoggerFactory.getLogger(MinioServiceImpl::class.java)

    override fun uploadFiles(channel: String, files: List<MultipartFile>): List<ObjectFileDTO> {
        val result: MutableList<ObjectFileDTO> = ArrayList<ObjectFileDTO>()
//        val rootPath = minioService.getRootFolder(channel)
        val rootPath = channel
        for (file in files) {
            try {
                val filePath = rootPath + File.separator + file.originalFilename
                minioService.uploadFile(filePath, file.bytes)
                val objectFileDTO: ObjectFileDTO = ObjectFileDTO().apply {
                    linkUrl = Constants.GET_CONTENT_LINK_URL
                    linkUrlPublic = Constants.GET_CONTENT_LINK_URL_PUBLIC
                    fileName = file.originalFilename
                    this.filePath = Utils.encrypt(filePath)
                    fileSize = file.size
                }
                result.add(objectFileDTO)
            } catch (e: Exception) {
                logger.error("Error uploadFiles: ", e)
            }
        }
        return result
    }

    override fun deleteFiles(
        filePaths: List<String>
    ) {
        filePaths.forEach {
            // QC-CRUD #2: path phía client là bản mã hóa (giống getFile) — không decrypt
            // thì removeObject trỏ tên object không tồn tại và "xóa" thành công giả.
            minioService.removeFile(Utils.decrypt(it))
        }
    }

    override fun getFile(filePath: String): ByteArray? {
        try {
            return minioService.getFile(Utils.decrypt(filePath))
        } catch (e: java.lang.Exception) {
            logger.error("Error getFile: ", e)
            return null
        }
    }

    override fun copyFile(sourceFilePath: String, targetFilePath: String): Boolean {
        return minioService.copyFile(sourceFilePath, targetFilePath)
    }
}