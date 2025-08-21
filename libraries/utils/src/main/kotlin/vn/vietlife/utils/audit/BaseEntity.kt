package vn.vietlife.utils.audit

import jakarta.persistence.Column
import jakarta.persistence.EntityListeners
import jakarta.persistence.MappedSuperclass
import org.springframework.data.annotation.CreatedBy
import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.LastModifiedBy
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.jpa.domain.support.AuditingEntityListener
import java.time.LocalDateTime
import java.util.*

@MappedSuperclass
@EntityListeners(value = [AuditingEntityListener::class])
abstract class BaseEntity(
    @CreatedDate
    @Column(updatable = false)
    open var createdAt: LocalDateTime? = null,
    @CreatedBy
    @Column(updatable = false)
    open var createdBy: UUID? = null,
    @LastModifiedDate
    open var lastUpdatedAt: LocalDateTime? = null,
    @LastModifiedBy
    open var lastUpdatedBy: UUID? = null,
)