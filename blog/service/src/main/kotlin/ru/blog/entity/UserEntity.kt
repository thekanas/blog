package ru.blog.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.util.Objects.hash
import java.util.UUID

@Entity
@Table(name = "users")
data class UserEntity(
    @Id
    @Column(columnDefinition = "UUID")
    val id: UUID = UUID.randomUUID(),

    @Column(unique = true, nullable = false)
    val username: String,

    @Column(unique = true, nullable = false)
    val email: String,

    ) {
    override fun equals(other: Any?): Boolean =
        when {
            this === other -> true
            other !is UserEntity -> false
            id != other.id -> false
            else -> true
        }

    override fun hashCode(): Int = hash(id)

    override fun toString(): String {
        return "UserEntity(id=$id, username='$username', email='$email')"
    }
}