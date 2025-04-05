package vn.vietlife.minio.service

import io.minio.*
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import java.io.InputStream

@Service
class MinioService(
    private val minioClient: MinioClient,
) {
    //    @Value("\${minio.bucket:bucket}")
    private val bucket: String? = "bucket"


    fun upload(file: MultipartFile): String {
        val filename = file.originalFilename ?: "unknown"

        // Kiểm tra bucket tồn tại
        if (!minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucket).build())) {
            minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucket).build())
        }

        val uploadResult = minioClient.putObject(
            PutObjectArgs.builder()
                .bucket(bucket)
                .`object`(filename)
                .stream(file.inputStream, file.size, -1)
                .contentType(file.contentType)
                .build()
        )

        return uploadResult.versionId() ?: "no-version"
    }

    fun download(filename: String, versionId: String? = null): InputStream {
        val argsBuilder = GetObjectArgs.builder()
            .bucket(bucket)
            .`object`(filename)

        versionId?.let {
            argsBuilder.versionId(it)
        }

        return minioClient.getObject(argsBuilder.build())
    }

    fun delete(filename: String, versionId: String? = null) {
        val argsBuilder = RemoveObjectArgs.builder()
            .bucket(bucket)
            .`object`(filename)

        versionId?.let {
            argsBuilder.versionId(it)
        }

        minioClient.removeObject(argsBuilder.build())
    }
}