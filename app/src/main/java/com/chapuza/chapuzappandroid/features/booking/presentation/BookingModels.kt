package com.chapuza.chapuzappandroid.features.booking.presentation

// TODO Los modelos estan enterrados en la presentación y debería tener su propio paquete en data

data class BookingService(
    val id: Int,
    val name: String,
    val price: Int,
    val durationMin: Int,
)

data class BookingProfessional(
    val id: Int,
    val name: String,
    val address: String,
    val services: List<BookingService>,
)

data class BookingSlot(
    val start: String,
    val label: String,
)

data class BookingConfirmation(
    val professionalName: String,
    val service: String,
    val price: Int,
    val dateTime: String,
    val address: String,
)

data class BookingDay(
    val dayName: String,
    val dayNumber: Int,
    val isAvailable: Boolean,
)

val sampleDays: List<BookingDay> = listOf(
    BookingDay(dayName = "Lun", dayNumber = 12, isAvailable = false),
    BookingDay(dayName = "Mar", dayNumber = 13, isAvailable = true),
    BookingDay(dayName = "Mié", dayNumber = 14, isAvailable = true),
    BookingDay(dayName = "Jue", dayNumber = 15, isAvailable = true),
    BookingDay(dayName = "Vie", dayNumber = 16, isAvailable = true),
    BookingDay(dayName = "Sáb", dayNumber = 17, isAvailable = false),
    BookingDay(dayName = "Dom", dayNumber = 18, isAvailable = false),
)
