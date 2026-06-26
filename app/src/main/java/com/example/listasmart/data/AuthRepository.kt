package com.example.listasmart.data

import android.content.Context
import com.example.listasmart.model.User

sealed interface RegisterResult {
    data class Success(val user: User) : RegisterResult

    data object EmailAlreadyExists : RegisterResult
}

sealed interface LoginResult {
    data class Success(val user: User) : LoginResult

    data object InvalidCredentials : LoginResult
}

interface AuthRepository {

    fun register(name: String, email: String, password: String): RegisterResult

    fun login(email: String, password: String): LoginResult

    fun userById(id: Long): User?
}

class SqliteAuthRepository(
    private val database: Database,
    private val clock: () -> Long = System::currentTimeMillis,
) : AuthRepository {

    override fun register(name: String, email: String, password: String): RegisterResult {
        val normalized = normalizeEmail(email)
        if (UserDao.findByEmail(database, normalized) != null) {
            return RegisterResult.EmailAlreadyExists
        }
        val displayName = name.trim()
        val id = UserDao.insert(
            db = database,
            name = displayName,
            email = normalized,
            passwordHash = PasswordHasher.hash(password),
            createdAt = clock(),
        )
        return RegisterResult.Success(
            User(id = id, email = normalized, createdAt = clock(), name = displayName),
        )
    }

    override fun login(email: String, password: String): LoginResult {
        val stored = UserDao.findByEmail(database, normalizeEmail(email))
            ?: return LoginResult.InvalidCredentials
        if (!PasswordHasher.verify(password, stored.passwordHash)) {
            return LoginResult.InvalidCredentials
        }
        return LoginResult.Success(
            User(id = stored.id, email = stored.email, createdAt = stored.createdAt, name = stored.name),
        )
    }

    override fun userById(id: Long): User? =
        UserDao.findById(database, id)?.let {
            User(id = it.id, email = it.email, createdAt = it.createdAt, name = it.name)
        }

    private fun normalizeEmail(email: String): String = email.trim().lowercase()

    companion object {
        fun create(context: Context): SqliteAuthRepository =
            SqliteAuthRepository(
                AndroidDatabase(DatabaseHelper(context.applicationContext).writableDatabase),
            )
    }
}
