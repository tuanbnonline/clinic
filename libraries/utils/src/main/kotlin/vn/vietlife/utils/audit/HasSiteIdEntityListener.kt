package vn.vietlife.utils.audit

import jakarta.persistence.PrePersist
import jakarta.persistence.PreUpdate
import org.springframework.stereotype.Component
import vn.vietlife.utils.RequestUtils

@Component
class HasSiteIdEntityListener(
    val requestUtils: RequestUtils,
) {
    @PrePersist
    @PreUpdate
    fun setSiteId(entity: Any) {
        if (entity is HasSiteIdEntity) {
            entity.siteId = requestUtils.getSiteId()
        }
    }
}