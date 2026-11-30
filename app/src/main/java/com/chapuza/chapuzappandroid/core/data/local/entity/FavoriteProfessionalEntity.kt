package com.chapuza.chapuzappandroid.core.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_professionals")
data class FavoriteProfessionalEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val sector: String,
    val rating: Double,
    val location: String,
    val phone: String,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)
