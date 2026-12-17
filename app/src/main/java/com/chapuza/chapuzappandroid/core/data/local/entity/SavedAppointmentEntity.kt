package com.chapuza.chapuzappandroid.core.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "saved_appointments",
    foreignKeys = [
        ForeignKey(
            entity = FavoriteProfessionalEntity::class,
            parentColumns = ["id"],
            childColumns = ["professionalId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["professionalId"])],
)
data class SavedAppointmentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val professionalId: Long,
    val service: String,
    val date: String,
    val price: Int,
    val status: String,
    val isUpcoming: Boolean = true,
    val notes: String = "",
)
