package ru.blog.web

import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Controller
import ru.blog.apis.PostsApi
import ru.blog.model.CreatePostRequestDto
import ru.blog.model.PostDto
import ru.blog.model.UpdatePostRequestDto
import ru.blog.service.PostService
import java.util.UUID

@Controller
class PostController(
    private val postService: PostService
) : PostsApi {

    override fun apiPostsAuthorAuthorIdGet(authorId: UUID): ResponseEntity<List<PostDto>> {
        return ResponseEntity.ok(postService.getPostsByAuthor(authorId))
    }

    override fun apiPostsGet(): ResponseEntity<List<PostDto>> {
        return ResponseEntity.ok(postService.getAllPosts())
    }

    override fun apiPostsIdDelete(id: UUID): ResponseEntity<Unit> {
        return ResponseEntity.ok(postService.deletePost(id))
    }

    override fun apiPostsIdGet(id: UUID): ResponseEntity<PostDto> {
        return ResponseEntity.ok(postService.getPostById(id))
    }

    override fun apiPostsIdPut(
        id: UUID,
        updatePostRequestDto: UpdatePostRequestDto
    ): ResponseEntity<PostDto> {
        return ResponseEntity.ok(postService.updatePost(id, updatePostRequestDto))
    }

    override fun apiPostsPost(createPostRequestDto: CreatePostRequestDto): ResponseEntity<PostDto> {
        return ResponseEntity.ok(postService.createPost(createPostRequestDto))
    }

    override fun apiPostsSearchGet(
        query: String
    ): ResponseEntity<List<PostDto>> {
        return ResponseEntity.ok(postService.searchPosts(query))
    }

    override fun apiPostsTagTagNameGet(tagName: String): ResponseEntity<List<PostDto>> {
        return ResponseEntity.ok(postService.getPostsByTag(tagName))
    }
}
