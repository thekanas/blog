package ru.blog.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import ru.blog.entity.PostEntity
import java.util.UUID

interface PostRepository : JpaRepository<PostEntity, UUID> {

    @Query(
        value = """
        SELECT * FROM posts p 
        WHERE to_tsvector('russian', p.content) @@ to_tsquery('russian', :query)
        ORDER BY p.publication_date DESC
        """,
        nativeQuery = true
    )
    fun searchPosts(@Param("query") query: String): List<PostEntity>

    fun findByTagsName(tagName: String): List<PostEntity>
    fun findByAuthorId(authorId: UUID): List<PostEntity>
}