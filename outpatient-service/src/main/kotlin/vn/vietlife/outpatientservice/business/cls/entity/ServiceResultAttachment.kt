package vn.vietlife.outpatientservice.business.cls.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.SQLRestriction
import vn.vietlife.utils.audit.SoftDeletableEntity
import java.util.*

@Entity
@Table(name = "cls_service_result_attachment")
@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
class ServiceResultAttachment : SoftDeletableEntity() {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null

    var resultHeaderId: UUID? = null

    var orderDetailId: UUID? = null

    var fileExtension: String? = null

    var filePath: String? = null

    var url: String? = null //url pacs view

}
