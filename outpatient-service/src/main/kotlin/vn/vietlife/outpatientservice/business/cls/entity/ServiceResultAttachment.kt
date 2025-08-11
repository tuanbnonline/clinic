package vn.vietlife.outpatientservice.business.cls.entity

import jakarta.persistence.*
import org.hibernate.annotations.SQLRestriction
import vn.vietlife.utils.audit.SoftDeletableEntity

@Entity
@Table(name = "cls_service_result_attachment")
@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
class ServiceResultAttachment : SoftDeletableEntity() {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null

    var resultHeaderId: Long? = null

    var orderDetailId: Long? = null

    var fileExtension: String? = null

    var filePath: String? = null

    var url: String? = null //url pacs view

}
