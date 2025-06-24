package vn.vietlife.fileservice.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.fileservice.entity.Attachment

interface AttachmentRepository : JpaRepository<Attachment, Long> {

}