package ru.blog.app

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.delete
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import org.springframework.test.web.servlet.put
import ru.blog.AbstractTest
import ru.blog.entity.UserEntity
import ru.blog.model.CreatePostRequestDto
import ru.blog.model.UpdatePostRequestDto
import ru.blog.repository.PostRepository
import ru.blog.repository.TagRepository
import ru.blog.repository.UserRepository
import java.util.*

class PostsAppTest : AbstractTest() {

    @Autowired
    lateinit var postRepository: PostRepository

    @Autowired
    lateinit var userRepository: UserRepository

    @Autowired
    lateinit var tagRepository: TagRepository

    val objectMapper = jacksonObjectMapper()

    var testAuthor: UserEntity = UserEntity(username = "testuser", email = "test@example.com")

    @BeforeEach
    fun setUp() {
        postRepository.deleteAll()
        tagRepository.deleteAll()
        userRepository.deleteAll()

        testAuthor = userRepository.save(testAuthor)
    }

    @Test
    fun `createPost should create new post`() {
        val createRequest = CreatePostRequestDto(
            title = "Test Post",
            content = "Test Content",
            authorId = testAuthor.id,
            tagNames = mutableListOf("tech", "kotlin")
        )

        mockMvc.post("/api/posts") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(createRequest)
        }.andExpect {
            status { isOk() }
            jsonPath("$.title") { value("Test Post") }
            jsonPath("$.content") { value("Test Content") }
            jsonPath("$.tags.size()") { value(2) }
        }
    }

    @Test
    fun `getPostById should return post when exists`() {
        val createRequest = CreatePostRequestDto(
            title = "Test Post",
            content = "Test Content",
            authorId = testAuthor.id,
            tagNames = mutableListOf("tech")
        )

        val createdPost = objectMapper.readTree(
            mockMvc.post("/api/posts") {
                contentType = MediaType.APPLICATION_JSON
                content = objectMapper.writeValueAsString(createRequest)
            }.andReturn().response.contentAsString
        )

        val postId = UUID.fromString(createdPost["id"].asText())

        mockMvc.get("/api/posts/$postId")
            .andExpect {
                status { isOk() }
                jsonPath("$.id") { value(postId.toString()) }
                jsonPath("$.title") { value("Test Post") }
                jsonPath("$.content") { value("Test Content") }
            }
    }

    @Test
    fun `getPostById should return 404 when post not found`() {
        val nonExistentId = UUID.randomUUID()

        mockMvc.get("/api/posts/$nonExistentId")
            .andExpect {
                status { isNotFound() }
            }
    }

    @Test
    fun `getAllPosts should return all posts`() {
        val post1 = CreatePostRequestDto(
            title = "Post 1",
            content = "Content 1",
            authorId = testAuthor.id,
            tagNames = mutableListOf("tech")
        )

        val post2 = CreatePostRequestDto(
            title = "Post 2",
            content = "Content 2",
            authorId = testAuthor.id,
            tagNames = mutableListOf("design")
        )

        mockMvc.post("/api/posts") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(post1)
        }

        mockMvc.post("/api/posts") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(post2)
        }

        mockMvc.get("/api/posts")
            .andExpect {
                status { isOk() }
                jsonPath("$.size()") { value(2) }
                jsonPath("$[0].title") { value("Post 2") } // Should be ordered by date desc
                jsonPath("$[1].title") { value("Post 1") }
            }
    }

    @Test
    fun `updatePost should update existing post`() {
        val createRequest = CreatePostRequestDto(
            title = "Original Title",
            content = "Original Content",
            authorId = testAuthor.id,
            tagNames = mutableListOf("old-tag")
        )

        val createdPost = objectMapper.readTree(
            mockMvc.post("/api/posts") {
                contentType = MediaType.APPLICATION_JSON
                content = objectMapper.writeValueAsString(createRequest)
            }.andReturn().response.contentAsString
        )

        val postId = UUID.fromString(createdPost["id"].asText())

        val updateRequest = UpdatePostRequestDto(
            title = "Updated Title",
            content = "Updated Content",
            tagNames = mutableListOf("new-tag")
        )

        mockMvc.put("/api/posts/$postId") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(updateRequest)
        }.andExpect {
            status { isOk() }
            jsonPath("$.title") { value("Updated Title") }
            jsonPath("$.content") { value("Updated Content") }
            jsonPath("$.tags[0].name") { value("new-tag") }
        }
    }

    @Test
    fun `deletePost should remove post`() {
        val createRequest = CreatePostRequestDto(
            title = "To Delete",
            content = "Content to delete",
            authorId = testAuthor.id,
            tagNames = mutableListOf()
        )

        val createdPost = objectMapper.readTree(
            mockMvc.post("/api/posts") {
                contentType = MediaType.APPLICATION_JSON
                content = objectMapper.writeValueAsString(createRequest)
            }.andReturn().response.contentAsString
        )

        val postId = UUID.fromString(createdPost["id"].asText())

        mockMvc.delete("/api/posts/$postId")
            .andExpect {
                status { isOk() }
            }

        mockMvc.get("/api/posts/$postId")
            .andExpect {
                status { isNotFound() }
            }
    }

    @Test
    fun `getPostsByAuthor should return author's posts`() {
        val post1 = CreatePostRequestDto(
            title = "Author Post 1",
            content = "Content 1",
            authorId = testAuthor.id,
            tagNames = mutableListOf("tech")
        )

        val post2 = CreatePostRequestDto(
            title = "Author Post 2",
            content = "Content 2",
            authorId = testAuthor.id,
            tagNames = mutableListOf("design")
        )

        mockMvc.post("/api/posts") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(post1)
        }

        mockMvc.post("/api/posts") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(post2)
        }

        mockMvc.get("/api/posts/author/${testAuthor.id}")
            .andExpect {
                status { isOk() }
                jsonPath("$.size()") { value(2) }
                jsonPath("$[0].title") { value("Author Post 1") }
                jsonPath("$[1].title") { value("Author Post 2") }
            }
    }

    @Test
    fun `searchPosts should return matching posts`() {
        val post1 = CreatePostRequestDto(
            title = "Kotlin Programming",
            content = "Learn Kotlin programming language",
            authorId = testAuthor.id,
            tagNames = mutableListOf("kotlin")
        )

        val post2 = CreatePostRequestDto(
            title = "Java Development",
            content = "Java programming tips",
            authorId = testAuthor.id,
            tagNames = mutableListOf("java")
        )

        mockMvc.post("/api/posts") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(post1)
        }

        mockMvc.post("/api/posts") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(post2)
        }

        mockMvc.get("/api/posts/search?query=kotlin")
            .andExpect {
                status { isOk() }
                jsonPath("$.size()") { value(1) }
                jsonPath("$[0].title") { value("Kotlin Programming") }
            }
    }

    @Test
    fun `getPostsByTag should return posts with specific tag`() {
        val post1 = CreatePostRequestDto(
            title = "Kotlin Post",
            content = "Kotlin content",
            authorId = testAuthor.id,
            tagNames = mutableListOf("kotlin", "programming")
        )

        val post2 = CreatePostRequestDto(
            title = "Java Post",
            content = "Java content",
            authorId = testAuthor.id,
            tagNames = mutableListOf("java", "programming")
        )

        mockMvc.post("/api/posts") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(post1)
        }

        mockMvc.post("/api/posts") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(post2)
        }

        mockMvc.get("/api/posts/tag/programming")
            .andExpect {
                status { isOk() }
                jsonPath("$.size()") { value(2) }
            }

        mockMvc.get("/api/posts/tag/kotlin")
            .andExpect {
                status { isOk() }
                jsonPath("$.size()") { value(1) }
                jsonPath("$[0].title") { value("Kotlin Post") }
            }
    }
}