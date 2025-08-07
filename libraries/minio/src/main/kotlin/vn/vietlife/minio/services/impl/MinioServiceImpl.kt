//package vn.vietlife.minio.services.impl
//
//import io.minio.*
//import org.slf4j.Logger
//import org.slf4j.LoggerFactory
//import org.springframework.beans.factory.annotation.Autowired
//import org.springframework.stereotype.Service
//import vn.vietlife.minio.config.MinioClientProperties
//import vn.vietlife.minio.services.MinioService
//import java.io.ByteArrayInputStream
//import java.io.File
//import java.util.*
//
//@Service
//class MinioServiceImpl @Autowired constructor(
//    config: MinioClientProperties
//) : MinioService {
//    private final val logger: Logger = LoggerFactory.getLogger(MinioServiceImpl::class.java)
//    private var minioClient: MinioClient = MinioClient.builder()
//        .endpoint(config.endpoint)
//        .credentials(config.accessKey, config.secretKey)
//        .build()
//
//    private val defaultBucket: String = config.bucket
//
//    init {
//        createBucketIfNotExist(defaultBucket)
//    }
//
//    override fun uploadFile(filePath: String, file: ByteArray): Boolean {
//        var path = filePath
//        try {
//            if (path.startsWith("/")) {
//                path = filePath.substring(1)
//            }
//            minioClient.putObject(
//                PutObjectArgs.builder()
//                    .bucket(defaultBucket)
//                    .`object`(path)
//                    .stream(ByteArrayInputStream(file), file.size.toLong(), -1)
//                    .build()
//            )
//        } catch (e: Exception) {
//            logger.error("Error uploadFile: ", e)
//            return false
//        }
//        return true
//    }
//
//    @Throws(Exception::class)
//    private fun createBucketIfNotExist(bucketName: String) {
//        val isExist = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build())
//        if (!isExist) {
//            minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).objectLock(false).build())
//        }
//    }
//
//    override fun removeFile(filePath: String): Boolean {
//        try {
//            minioClient.removeObject(RemoveObjectArgs.builder().bucket(defaultBucket).`object`(filePath).build())
//        } catch (e: Exception) {
//            logger.error("Error removeFile: ", e)
//            return false
//        }
//        return true
//    }
//
//    override fun getFile(filePath: String): ByteArray? {
//        try {
//            minioClient.getObject(
//                GetObjectArgs.builder()
//                    .bucket(defaultBucket)
//                    .`object`(filePath)
//                    .build()
//            ).use { stream ->
//                return stream.readAllBytes()
//            }
//        } catch (e: Exception) {
//            logger.error("Error getFile: ", e)
//        }
//        return null
//    }
//
//    override fun getRootFolder(channel: String): String {
//        val calendar = Calendar.getInstance()
//        return channel + File.separator + calendar[Calendar.YEAR] + File.separator + (calendar[Calendar.MONTH] + 1) + File.separator + calendar[Calendar.DAY_OF_MONTH]
//    }
//
//    override fun copyFile(sourceFilePath: String, targetFilePath: String): Boolean {
//        try {
//            minioClient.copyObject(
//                CopyObjectArgs.builder()
//                    .bucket(defaultBucket)
//                    .`object`(targetFilePath)
//                    .source(CopySource.builder().bucket(defaultBucket).`object`(sourceFilePath).build())
//                    .build()
//            )
//            return true
//        } catch (e: Exception) {
//            return false
//        }
//    }
//}