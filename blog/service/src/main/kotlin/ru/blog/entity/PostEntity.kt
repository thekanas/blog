package ru.blog.entity

import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.JoinTable
import jakarta.persistence.ManyToMany
import jakarta.persistence.ManyToOne
import jakarta.persistence.OneToMany
import jakarta.persistence.Table
import java.time.LocalDateTime
import java.util.Objects.hash
import java.util.UUID

@Entity
@Table(name = "posts")
data class PostEntity(
    @Id
    @Column(name = "id")
    val id: UUID = UUID.randomUUID(),

    @Column(name = "title", nullable = false)
    var title: String,

    @Column(name = "content", nullable = false)
    var content: String,

    @Column(name = "publication_date",nullable = false)
    val publicationDate: LocalDateTime = LocalDateTime.now(),

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    val author: UserEntity,

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "post_tags",
        joinColumns = [JoinColumn(name = "post_id")],
        inverseJoinColumns = [JoinColumn(name = "tag_id")]
    )
    val tags: MutableSet<TagEntity> = mutableSetOf(),

    @OneToMany(mappedBy = "post", cascade = [CascadeType.ALL])
    val comments: List<CommentEntity> = emptyList()
) {
    override fun equals(other: Any?): Boolean =
        when {
            this === other -> true
            other !is PostEntity -> false
            id != other.id -> false
            else -> true
        }

    override fun hashCode(): Int = hash(id)

    override fun toString(): String {
        return "PostEntity(id=$id, title='$title')"
    }
}