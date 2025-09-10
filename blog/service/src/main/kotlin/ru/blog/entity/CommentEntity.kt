package ru.blog.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.time.LocalDateTime
import java.util.Objects.hash
import java.util.UUID

@Entity
@Table(name = "comments")
data class CommentEntity(
    @Id
    @Column(name = "id")
    val id: UUID = UUID.randomUUID(),

    @Column(name = "text", nullable = false)
    var text: String = "",

    @Column(name = "comment_date", nullable = false)
    val commentDate: LocalDateTime = LocalDateTime.now(),

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    val author: UserEntity,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "post_id", nullable = false)
    val post: PostEntity
) {
    override fun equals(other: Any?): Boolean =
        when {
            this === other -> true
            other !is PostAuditLogEntity -> false
            id != other.id -> false
            else -> true
        }

    override fun hashCode(): Int = hash(id)

    override fun toString(): String {
        return "CommentEntity(id=$id, text='$text')"
    }
}