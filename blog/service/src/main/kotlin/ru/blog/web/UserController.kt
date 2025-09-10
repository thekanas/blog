package ru.blog.web

import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Controller
import ru.blog.apis.UsersApi
import ru.blog.model.CreateUserRequestDto
import ru.blog.model.UpdateUserRequestDto
import ru.blog.model.UserDto
import ru.blog.service.UserService
import java.util.UUID

@Controller
class UserController(private val userService: UserService) : UsersApi {

    override fun apiUsersGet(): ResponseEntity<List<UserDto>> {
        return ResponseEntity.ok(userService.getAllUsers())
    }

    override fun apiUsersIdDelete(id: UUID): ResponseEntity<Unit> {
        return ResponseEntity.ok(userService.deleteUser(id))
    }

    override fun apiUsersIdGet(id: UUID): ResponseEntity<UserDto> {
        return ResponseEntity.ok(userService.getUserById(id))
    }

    override fun apiUsersIdPut(
        id: UUID,
        updateUserRequestDto: UpdateUserRequestDto
    ): ResponseEntity<UserDto> {
        return ResponseEntity.ok(userService.updateUser(id, updateUserRequestDto))
    }

    override fun apiUsersPost(createUserRequestDto: CreateUserRequestDto): ResponseEntity<UserDto> {
        return ResponseEntity.ok(userService.createUser(createUserRequestDto))
    }
}