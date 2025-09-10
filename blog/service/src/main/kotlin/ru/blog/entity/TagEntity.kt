package ru.blog.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.util.Objects.hash
import java.util.UUID

@Entity
@Table(name = "tags")
data class TagEntity(
    @Id
    @Column(name = "id")
    val id: UUID = UUID.randomUUID(),

    @Column(name = "name", unique = true, nullable = false)
    val name: String,

) {
    override fun equals(other: Any?): Boolean =
        when {
            this === other -> true
            other !is TagEntity -> false
            id != other.id -> false
            else -> true
        }

    override fun hashCode(): Int = hash(id)

    override fun toString(): String {
        return "TagEntity(id=$id, name='$name')"
    }
}