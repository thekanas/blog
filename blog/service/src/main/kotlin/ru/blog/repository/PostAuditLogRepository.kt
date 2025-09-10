package ru.blog.repository

import org.springframework.data.jpa.repository.JpaRepository
import ru.blog.entity.PostAuditLogEntity
import java.util.UUID

interface PostAuditLogRepository : JpaRepository<PostAuditLogEntity, UUID> {
    fun findByPostIdOrderByChangedAtDesc(postId: UUID): List<PostAuditLogEntity>
}