package ru.blog.repository

import org.hibernate.validator.constraints.UUID
import org.springframework.data.jpa.repository.JpaRepository
import ru.blog.entity.TagEntity

interface TagRepository : JpaRepository<TagEntity, UUID> {
    fun findByName(tagName: String): TagEntity?
}