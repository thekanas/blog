package ru.blog.service

import jakarta.persistence.EntityNotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.blog.entity.CommentEntity
import ru.blog.mapper.toDto
import ru.blog.model.CommentAuthorStatsDto
import ru.blog.model.CommentDto
import ru.blog.model.CreateCommentRequestDto
import ru.blog.model.UpdateCommentRequestDto
import ru.blog.repository.CommentRepository
import ru.blog.repository.PostRepository
import ru.blog.repository.UserRepository
import java.util.UUID

@Service
@Transactional
class CommentService(
    private val commentRepository: CommentRepository,
    private val userRepository: UserRepository,
    private val postRepository: PostRepository,
) {

    fun getAllComments(): List<CommentDto> {
        return commentRepository.findAll().map { it.toDto() }
    }

    fun getCommentById(id: UUID): CommentDto {
        val comment = commentRepository.findById(id)
            .orElseThrow { EntityNotFoundException("Comment not found with id: $id") }
        return comment.toDto()
    }

    fun getCommentsByPostId(postId: UUID): List<CommentDto> {
        return commentRepository.findByPostId(postId).map { it.toDto() }
    }

    fun getCommentsByUserId(userId: UUID): List<CommentDto> {
        return commentRepository.findByAuthorId(userId).map { it.toDto() }
    }

    fun createComment(request: CreateCommentRequestDto): CommentDto {
        val author = userRepository.findById(request.authorId)
            .orElseThrow { EntityNotFoundException("User not found with id: ${request.authorId}") }

        val post = postRepository.findById(request.postId)
            .orElseThrow { EntityNotFoundException("Post not found with id: ${request.postId}") }

        val comment = CommentEntity(
            text = request.text,
            author = author,
            post = post
        )

        val savedComment = commentRepository.save(comment)
        return savedComment.toDto()
    }

    fun updateComment(id: UUID, request: UpdateCommentRequestDto): CommentDto {
        val comment = commentRepository.findById(id)
            .orElseThrow { EntityNotFoundException("Comment not found with id: $id") }

        comment.text = request.text.toString()

        return comment.toDto()
    }

    fun deleteComment(id: UUID) {
        if (!commentRepository.existsById(id)) {
            throw EntityNotFoundException("Comment not found with id: $id")
        }
        commentRepository.deleteById(id)
    }

    fun getTopCommentators(): List<CommentAuthorStatsDto> {
        return commentRepository.findTopCommentAuthorsLast10Days().map { projection ->
            CommentAuthorStatsDto(
                authorId = projection.getAuthorId(),
                username = projection.getUsername(),
                commentsCount = projection.getCommentsCount().toString()
            )
        }
    }
}