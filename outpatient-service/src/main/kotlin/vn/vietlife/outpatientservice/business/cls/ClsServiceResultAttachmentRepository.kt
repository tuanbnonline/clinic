package vn.vietlife.outpatientservice.business.cls

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.outpatientservice.business.cls.entity.ServiceResultAttachment
import vn.vietlife.outpatientservice.business.cls.entity.ServiceResultHeader
import java.util.*

@Repository
interface ClsServiceResultAttachmentRepository : JpaRepository<ServiceResultAttachment, Long> {
    fun findAllByResultHeaderId(resultHeaderId: Long): List<ServiceResultAttachment>

}
