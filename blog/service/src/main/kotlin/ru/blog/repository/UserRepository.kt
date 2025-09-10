package ru.blog.repository

import org.springframework.data.jpa.repository.JpaRepository
import ru.blog.entity.UserEntity
import java.util.UUID

interface UserRepository : JpaRepository<UserEntity, UUID>