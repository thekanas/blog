package ru.blog.service

import jakarta.persistence.EntityNotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.blog.entity.UserEntity
import ru.blog.mapper.toDto
import ru.blog.model.CreateUserRequestDto
import ru.blog.model.UpdateUserRequestDto
import ru.blog.model.UserDto
import ru.blog.repository.UserRepository
import java.util.UUID

@Service
@Transactional
class UserService(
    private val userRepository: UserRepository
) {

    fun getAllUsers(): List<UserDto> {
        return userRepository.findAll().map { it.toDto() }
    }

    fun getUserById(id: UUID): UserDto {
        val user = userRepository.findById(id)
            .orElseThrow { EntityNotFoundException("User not found with id: $id") }
        return user.toDto()
    }

    fun createUser(request: CreateUserRequestDto): UserDto {

        val user = UserEntity(
            username = request.username,
            email = request.email
        )

        val savedUser = userRepository.save(user)
        return savedUser.toDto()
    }

    fun updateUser(id: UUID, request: UpdateUserRequestDto): UserDto {
        val user = userRepository.findById(id)
            .orElseThrow { EntityNotFoundException("User not found with id: $id") }

        val updatedUser = user.copy(
            username = request.username ?: user.username,
            email = request.email ?: user.email
        )

        val savedUser = userRepository.save(updatedUser)
        return savedUser.toDto()
    }

    fun deleteUser(id: UUID) {
        if (!userRepository.existsById(id)) {
            throw EntityNotFoundException("User not found with id: $id")
        }
        userRepository.deleteById(id)
    }
}
