package ru.blog.service

import jakarta.persistence.EntityNotFoundException
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.blog.entity.PostEntity
import ru.blog.entity.TagEntity
import ru.blog.mapper.toDto
import ru.blog.model.CreatePostRequestDto
import ru.blog.model.PostDto
import ru.blog.model.UpdatePostRequestDto
import ru.blog.repository.PostRepository
import ru.blog.repository.TagRepository
import ru.blog.repository.UserRepository
import java.util.UUID

@Service
@Transactional
class PostService(
    private val postRepository: PostRepository,
    private val userRepository: UserRepository,
    private val tagRepository: TagRepository
) {

    fun getPostsByAuthor(authorId: UUID): List<PostDto> {
        val postEntities = postRepository.findByAuthorId(authorId)
        return postEntities.map { it.toDto() }
    }

    fun getAllPosts(): List<PostDto> {
        val postEntities = postRepository.findAll(Sort.by(Sort.Direction.DESC, "publicationDate"))
        return postEntities.map { it.toDto() }
    }

    fun deletePost(id: UUID) {
        if (!postRepository.existsById(id)) {
            throw EntityNotFoundException("Post not found with id: $id")
        }
        postRepository.deleteById(id)
    }

    fun getPostById(id: UUID): PostDto {
        val postEntity = postRepository.findById(id)
            .orElseThrow { EntityNotFoundException("Post not found with id: $id") }
        return postEntity.toDto()
    }

    fun updatePost(id: UUID, updateRequest: UpdatePostRequestDto): PostDto {
        val post = postRepository.findById(id)
            .orElseThrow { EntityNotFoundException("Post not found with id: $id") }

        updateRequest.title?.let { post.title = it }
        updateRequest.content?.let { post.content = it }

        updateRequest.tagNames?.let { tagNames ->
            post.tags.clear()
            tagNames.forEach { tagName ->
                val tag = tagRepository.findByName(tagName) ?: tagRepository.save(TagEntity(name = tagName))
                post.tags.add(tag)
            }
        }

        return postRepository.save(post).toDto()
    }

    fun createPost(createRequest: CreatePostRequestDto): PostDto {
        val author = userRepository.findById(createRequest.authorId)
            .orElseThrow { EntityNotFoundException("User not found with id: ${createRequest.authorId}") }

        val post = PostEntity(
            title = createRequest.title,
            content = createRequest.content,
            author = author
        )

        createRequest.tagNames?.forEach { tagName ->
            val tag = tagRepository.findByName(tagName) ?: tagRepository.save(TagEntity(name = tagName))
            post.tags.add(tag)
        }

        val postEntity = postRepository.save(post)
        return postEntity.toDto()
    }

    fun searchPosts(query: String): List<PostDto> {
        return postRepository.searchPosts(query).map { it.toDto() }
    }

    fun getPostsByTag(tagName: String): List<PostDto> {
        return postRepository.findByTagsName(tagName).map { it.toDto() }
    }
}