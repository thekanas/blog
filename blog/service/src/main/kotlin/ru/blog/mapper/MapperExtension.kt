package ru.blog.mapper

import ru.blog.entity.CommentEntity
import ru.blog.entity.PostAuditLogEntity
import ru.blog.entity.PostEntity
import ru.blog.entity.TagEntity
import ru.blog.entity.UserEntity
import ru.blog.model.CommentDto
import ru.blog.model.PostAuditLogDto
import ru.blog.model.PostDto
import ru.blog.model.TagDto
import ru.blog.model.UserDto
import java.time.ZoneOffset

fun PostEntity.toDto(): PostDto = PostDto().apply {
    id = this@toDto.id
    title = this@toDto.title
    content = this@toDto.content
    publicationDate = this@toDto.publicationDate.atOffset(ZoneOffset.UTC)
    author = this@toDto.author.toDto()
    tags = this@toDto.tags.map { it.toDto() } as MutableList<TagDto>?
    comments = this@toDto.comments.map { it.toDto() } as MutableList<CommentDto>?
}

fun UserEntity.toDto(): UserDto = UserDto().apply {
    id = this@toDto.id
    username = this@toDto.username
    email = this@toDto.email
}

fun TagEntity.toDto(): TagDto = TagDto().apply {
    id = this@toDto.id
    name = this@toDto.name
}

fun CommentEntity.toDto(): CommentDto = CommentDto().apply {
    id = this@toDto.id
    text = this@toDto.text
    commentDate = this@toDto.commentDate.atOffset(ZoneOffset.UTC)
    author = this@toDto.author.toDto()
    postId = this@toDto.post.id
}

fun PostAuditLogEntity.toDto(): PostAuditLogDto = PostAuditLogDto().apply {
    id = this@toDto.id
    postId = this@toDto.postId
    action = PostAuditLogDto.Action.forValue(this@toDto.action)
    oldTitle = this@toDto.oldTitle
    newTitle = this@toDto.newTitle
    changedAt = this@toDto.changedAt.atOffset(ZoneOffset.UTC)
}