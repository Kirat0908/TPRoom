package br.unisanta.tpapproom.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import br.unisanta.tpapproom.model.User

@Dao
interface UserDao {
    @Query("SELECT * FROM user")
    suspend fun getAll(): List<User>

    @Insert
    suspend fun insertUser(vararg user: User)

    @Query("SELECT * FROM user WHERE username = :username LIMIT 1")
    suspend fun findByUsername(username: String): User?

    @Query("SELECT * FROM user WHERE uid = :id LIMIT 1")
    suspend fun getById(id: Int): User?

    @Update
    suspend fun updateUser(user: User)
}
