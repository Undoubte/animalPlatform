package com.example.animalplatform.data.repository

import com.example.animalplatform.data.local.UserDao
import com.example.animalplatform.data.local.entity.UserEntity

sealed class LoginResult {
    data class Success(val user: UserEntity) : LoginResult()
    object UserNotFound : LoginResult()
    object InvalidPassword : LoginResult()
    data class Error(val message: String) : LoginResult()
}

class AuthRepository(private val userDao: UserDao) {

    suspend fun login(username: String, password_hash: String): LoginResult {
        return try {
            val user = userDao.getUserByUsername(username)
            if (user == null) {
                LoginResult.UserNotFound
            } else if (user.passwordHash != password_hash) {
                LoginResult.InvalidPassword
            } else {
                LoginResult.Success(user)
            }
        } catch (e: Exception) {
            LoginResult.Error(e.message ?: "Unknown error occurred")
        }
    }

    suspend fun register(user: UserEntity): Long {
        return userDao.insertUser(user)
    }
}
