package vn.vietlife.outpatientservice.business.cls

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.outpatientservice.business.cls.entity.ServiceResultAttachment
import java.util.*

@Repository
interface ClsServiceResultAttachmentRepository : JpaRepository<ServiceResultAttachment, UUID> {
    fun findAllByResultHeaderId(resultHeaderId: UUID): List<ServiceResultAttachment>

}
