package br.unisanta.tpapproom.model

import androidx.room.ColumnInfo
import androidx.room.Entity

import androidx.room.PrimaryKey

// IMPORTANTE: mantive tableName = "user" porque seu DAO atual fazia SELECT * FROM user
@Entity(tableName = "user")
data class User(
    @PrimaryKey(autoGenerate = true)
    val uid: Int = 0,

    @ColumnInfo(name = "username")
    val username: String,

    @ColumnInfo(name = "password")
    val password: String,

    @ColumnInfo(name = "first_name")
    val firstName: String,

    @ColumnInfo(name = "age")
    val age: Int,

    @ColumnInfo(name = "phone")
    val phone: String,

    @ColumnInfo(name = "course")
    val course: String
)
