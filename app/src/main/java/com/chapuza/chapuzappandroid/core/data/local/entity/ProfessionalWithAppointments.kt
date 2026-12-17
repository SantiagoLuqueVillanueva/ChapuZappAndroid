package com.chapuza.chapuzappandroid.core.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation

data class ProfessionalWithAppointments(
    @Embedded
    val professional: FavoriteProfessionalEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "professionalId",
    )
    val appointments: List<SavedAppointmentEntity>,
)

data class SavedAppointmentWithProfessional(
    @Embedded
    val appointment: SavedAppointmentEntity,
    @Relation(
        parentColumn = "professionalId",
        entityColumn = "id",
    )
    val professional: FavoriteProfessionalEntity,
)
