package com.example.lobachevazon

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val login: String,
    val password: String,
    val fullName: String,
    val isAdmin: Boolean = false,
    val avatarBase64: String? = null //аватар
)