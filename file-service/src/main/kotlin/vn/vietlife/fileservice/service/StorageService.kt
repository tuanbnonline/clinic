package vn.vietlife.fileservice.service

import org.springframework.stereotype.Service
import vn.vietlife.fileservice.repository.AttachmentRepository

@Service
class StorageService(
    private val attachmentRepository: AttachmentRepository,

) {
}