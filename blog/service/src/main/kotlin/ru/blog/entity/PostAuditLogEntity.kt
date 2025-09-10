package ru.blog.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.LocalDateTime
import java.util.Objects.hash
import java.util.UUID

@Entity
@Table(name = "post_audit_log")
data class PostAuditLogEntity(
    @Id
    @Column(name = "id")
    val id: UUID = UUID.randomUUID(),

    @Column(name = "post_id", nullable = false)
    val postId: UUID,

    @Column(name = "action", nullable = false)
    val action: String,

    @Column(name = "old_title")
    val oldTitle: String? = null,

    @Column(name = "new_title")
    val newTitle: String? = null,

    @Column(name = "changed_at", nullable = false)
    val changedAt: LocalDateTime = LocalDateTime.now(),
) {
    override fun equals(other: Any?): Boolean =
        when {
            this === other -> true
            other !is PostAuditLogEntity -> false
            id != other.id -> false
            else -> true
        }

    override fun hashCode(): Int = hash(id)

    override fun toString(): String {
        return "PostAuditLogEntity(id=$id, postId='$postId')"
    }
}