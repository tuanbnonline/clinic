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
import java.util.*

@Service
class FileServiceImpl(
    private val minioService: MinioService
) : FileService {
    private final val logger: Logger = LoggerFactory.getLogger(MinioServiceImpl::class.java)

    override fun uploadFiles(channel: String, files: Array<MultipartFile>): List<ObjectFileDTO> {
        val result: MutableList<ObjectFileDTO> = ArrayList<ObjectFileDTO>()
        val rootPath = minioService.getRootFolder(channel)
        for (file in files) {
            try {
                val filePath = rootPath + File.separator + UUID.randomUUID() + "_" + file.originalFilename
                minioService.uploadFile(filePath, file.bytes)
                ObjectFileDTO().apply {
                    linkUrl = Constants.GET_CONTENT_LINK_URL
                    linkUrlPublic = Constants.GET_CONTENT_LINK_URL_PUBLIC
                    fileName = file.originalFilename
                    fileSize = file.size
                }

                val objectFileDTO: ObjectFileDTO = ObjectFileDTO().apply {
                    linkUrl = Constants.GET_CONTENT_LINK_URL
                    linkUrlPublic = Constants.GET_CONTENT_LINK_URL_PUBLIC
                    fileName = file.originalFilename
                    fileSize = file.size
                }
                result.add(objectFileDTO)
            } catch (e: Exception) {
                logger.error("Error uploadFiles: ", e)
            }
        }
        return result
    }

    override fun getFile(filePath: String): ByteArray? {
        try {
            return minioService.getFile(Utils.decrypt(filePath))
        } catch (e: java.lang.Exception) {
            logger.error("Error getFile: ", e)
            return null
        }
    }
}