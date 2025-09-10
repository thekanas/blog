package ru.blog.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import ru.blog.entity.CommentEntity
import java.util.UUID

interface CommentRepository : JpaRepository<CommentEntity, UUID> {
    fun findByPostId(postId: UUID): List<CommentEntity>
    fun findByAuthorId(userId: UUID): List<CommentEntity>

    @Query(value = """
        SELECT
            c.author_id as authorId,
            u.username as username,
            COUNT(c.id) as commentsCount
        FROM comments c
        INNER JOIN users u ON u.id = c.author_id
        WHERE c.comment_date >= NOW() - INTERVAL '10 days'
        GROUP BY c.author_id, u.username
        ORDER BY COUNT(c.id) DESC
        LIMIT 10
    """, nativeQuery = true)
    fun findTopCommentAuthorsLast10Days(): List<CommentAuthorStatsProjection>

    interface CommentAuthorStatsProjection {
        fun getAuthorId(): UUID
        fun getUsername(): String
        fun getCommentsCount(): Long
    }
}