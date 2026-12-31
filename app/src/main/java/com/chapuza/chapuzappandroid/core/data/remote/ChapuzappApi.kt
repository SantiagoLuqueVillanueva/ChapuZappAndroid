package com.chapuza.chapuzappandroid.core.data.remote

import com.chapuza.chapuzappandroid.features.appointments.data.remote.CitasApi
import com.chapuza.chapuzappandroid.features.auth.data.remote.AuthApi
import com.chapuza.chapuzappandroid.features.booking.data.remote.BookingApi
import com.chapuza.chapuzappandroid.features.chat.data.remote.ChatApi
import com.chapuza.chapuzappandroid.features.reviews.data.remote.ResenasApi

interface ChapuzappApi: AuthApi, UsersApi, CitasApi, BookingApi, ChatApi, ResenasApi
