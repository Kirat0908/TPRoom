package br.unisanta.tpapproom.db

import androidx.room.Database
import androidx.room.RoomDatabase
import br.unisanta.tpapproom.dao.UserDao
import br.unisanta.tpapproom.model.User

// Versão atualizada para 2 (se já houver banco antigo, fallbackToDestructiveMigration usado no builder)
@Database(entities = [User::class], version = 2)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
}
