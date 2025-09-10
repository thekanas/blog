package ru.blog.web

import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Controller
import ru.blog.apis.AuditApi
import ru.blog.mapper.toDto
import ru.blog.model.CommentAuthorStatsDto
import ru.blog.model.PostAuditLogDto
import ru.blog.repository.PostAuditLogRepository
import ru.blog.service.CommentService
import java.util.*

@Controller
class AuditController(
    private val postAuditLogRepository: PostAuditLogRepository,
    private val commentService: CommentService,
) : AuditApi {

    override fun privateAuditInfoPostIdGet(postId: UUID): ResponseEntity<List<PostAuditLogDto>> {
        val auditLogs = postAuditLogRepository.findByPostIdOrderByChangedAtDesc(postId)
        return ResponseEntity.ok(auditLogs.map { it.toDto() })
    }

    override fun privateTopComentatorsInfoGet(): ResponseEntity<List<CommentAuthorStatsDto>> {
        return ResponseEntity.ok(commentService.getTopCommentators())
    }
}