package ru.blog.web

import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Controller
import ru.blog.apis.CommentsApi
import ru.blog.model.CommentDto
import ru.blog.model.CreateCommentRequestDto
import ru.blog.model.UpdateCommentRequestDto
import ru.blog.service.CommentService
import java.util.UUID

@Controller
class CommentController(
    private val commentService: CommentService
) : CommentsApi {

    override fun apiCommentsGet(): ResponseEntity<List<CommentDto>> {
        return ResponseEntity.ok(commentService.getAllComments())
    }

    override fun apiCommentsIdDelete(id: UUID): ResponseEntity<Unit> {
        return ResponseEntity.ok(commentService.deleteComment(id))
    }

    override fun apiCommentsIdGet(id: UUID): ResponseEntity<CommentDto> {
        return ResponseEntity.ok(commentService.getCommentById(id))
    }

    override fun apiCommentsIdPut(
        id: UUID,
        updateCommentRequestDto: UpdateCommentRequestDto
    ): ResponseEntity<CommentDto> {
        return ResponseEntity.ok(commentService.updateComment(id, updateCommentRequestDto))
    }

    override fun apiCommentsPost(createCommentRequestDto: CreateCommentRequestDto): ResponseEntity<CommentDto> {
        return ResponseEntity.ok(commentService.createComment(createCommentRequestDto))
    }

    override fun apiCommentsPostPostIdGet(postId: UUID): ResponseEntity<List<CommentDto>> {
        return ResponseEntity.ok(commentService.getCommentsByPostId(postId))
    }

    override fun apiCommentsUserUserIdGet(userId: UUID): ResponseEntity<List<CommentDto>> {
        return ResponseEntity.ok(commentService.getCommentsByUserId(userId))
    }
}