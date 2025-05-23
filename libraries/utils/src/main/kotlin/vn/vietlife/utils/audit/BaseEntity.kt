package vn.vietlife.utils.audit

import jakarta.persistence.Column
import jakarta.persistence.EntityListeners
import jakarta.persistence.MappedSuperclass
import org.springframework.data.annotation.CreatedBy
import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.LastModifiedBy
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.domain.AuditorAware
import org.springframework.data.jpa.domain.support.AuditingEntityListener
import org.springframework.stereotype.Component
import java.time.LocalDateTime
import java.util.*
import kotlin.random.Random

@MappedSuperclass
@EntityListeners(AuditingEntityListener::class)
abstract class BaseEntity(
    @CreatedDate
    @Column(updatable = false)
    open var createdAt: LocalDateTime? = null,
    @CreatedBy
    @Column(updatable = false)
    open var createdBy: String? = null,
    @LastModifiedDate
    open var lastUpdatedAt: LocalDateTime? = null,
    @LastModifiedBy
    open var lastUpdatedBy: String? = null,
)

@Component
class EntityAuditing() : AuditorAware<String> {
    override fun getCurrentAuditor(): Optional<String> {
        return try {
            Optional.of(Random(1000).nextLong().toString())
        } catch (e: Exception) {
            Optional.of("")
        }
    }
}