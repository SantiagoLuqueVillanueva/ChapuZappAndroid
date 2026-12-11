package com.chapuza.chapuzappandroid.features.booking.presentation

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chapuza.chapuzappandroid.core.ui.components.ChapuButton
import com.chapuza.chapuzappandroid.core.ui.components.ChapuButtonVariant
import com.chapuza.chapuzappandroid.core.ui.components.ChapuChip
import com.chapuza.chapuzappandroid.core.ui.components.ChapuEmptyState
import com.chapuza.chapuzappandroid.core.ui.components.ChapuTopBar
import com.chapuza.chapuzappandroid.core.ui.theme.ChapuZappAndroidTheme
import com.chapuza.chapuzappandroid.features.appointments.data.dto.ProfesionalReservaDto
import com.chapuza.chapuzappandroid.features.appointments.data.dto.ServicioReservaDto
import kotlin.math.roundToInt

@Composable
fun BookingScreen(
    onBack: () -> Unit,
    onViewAppointments: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BookingViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(message) {
        message?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.onMessageShown()
        }
    }

    val confirmation = state.confirmation
    if (confirmation != null) {
        // Paso 3: cita creada
        BookingConfirmationScreen(
            professionalName = confirmation.professionalName,
            service = confirmation.service,
            price = confirmation.price,
            dateTime = confirmation.dateTime,
            address = confirmation.address,
            onViewAppointments = onViewAppointments,
            modifier = modifier,
        )
    } else {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
        ) {
            ChapuTopBar(title = "Reservar cita", onBack = onBack) // TODO: pasar a strings.xml
            when {
                state.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }

                state.loadError != null -> ChapuEmptyState(
                    icon = Icons.Outlined.CloudOff,
                    title = "Algo ha fallado", // TODO: pasar a strings.xml
                    message = state.loadError.orEmpty(),
                    onClick = viewModel::loadProfessional,
                    buttonText = "Reintentar", // TODO: pasar a strings.xml
                )

                else -> BookingContent(
                    state = state,
                    onServicioSelect = viewModel::onServicioSelect,
                    onDaySelect = viewModel::onDaySelect,
                    onSlotSelect = viewModel::onSlotSelect,
                    onRetrySlots = viewModel::retrySlots,
                    onConfirm = viewModel::confirmBooking,
                )
            }
        }
    }
}

@Composable
private fun BookingContent(
    state: BookingUiState,
    onServicioSelect: (ServicioReservaDto) -> Unit,
    onDaySelect: (Int) -> Unit,
    onSlotSelect: (BookingSlot) -> Unit,
    onRetrySlots: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val profesional = state.profesional ?: return
    val servicio = state.selectedServicio ?: return

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            BookingProfessionalHeader(
                name = profesional.nombre,
                service = servicio.nombre,
                duration = "${servicio.duracionMin} min",
                price = servicio.precio.roundToInt(),
            )

            // Paso 1: servicio (solo si hay varios)
            if (profesional.servicios.size > 1) {
                SectionTitle("Servicio") // TODO: pasar a strings.xml
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    profesional.servicios.forEach { s ->
                        ChapuChip(
                            text = "${s.nombre} · ${s.precio.roundToInt()} €",
                            selected = s.idServicio == servicio.idServicio,
                            onClick = { onServicioSelect(s) },
                        )
                    }
                }
            }

            // Paso 2: día y hora
            SectionTitle("Elige el día") // TODO: pasar a strings.xml
            BookingDaySelector(
                monthLabel = state.monthLabel,
                days = state.days,
                selectedDay = state.selectedDay,
                onDaySelect = onDaySelect,
            )

            SectionTitle("Elige la hora") // TODO: pasar a strings.xml
            when {
                state.selectedDay == null -> HintText("Elige un día para ver las horas libres")

                state.isLoadingSlots -> Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }

                state.slotsError != null -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HintText(state.slotsError)
                    ChapuButton(
                        text = "Reintentar", // TODO: pasar a strings.xml
                        onClick = onRetrySlots,
                        variant = ChapuButtonVariant.Secondary,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                state.slots.isEmpty() -> HintText("No hay horas libres este día, prueba con otro")

                else -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.slots.chunked(3).forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            row.forEach { slot ->
                                BookingTimeSlot(
                                    time = slot.label,
                                    isSelected = slot == state.selectedSlot,
                                    onClick = { onSlotSelect(slot) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }
        }

        // Paso 3: confirmar
        ChapuButton(
            text = if (state.isBooking) "Reservando…" else "Confirmar reserva", // TODO: pasar a strings.xml
            onClick = onConfirm,
            enabled = state.selectedSlot != null && !state.isBooking,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium)
}

@Composable
private fun HintText(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun BookingContentPreview() {
    val fugas = ServicioReservaDto(1, "Reparación de fugas", 45.0, 60)
    ChapuZappAndroidTheme {
        BookingContent(
            state = BookingUiState(
                isLoading = false,
                profesional = ProfesionalReservaDto(
                    idProfesional = 1,
                    nombre = "Antonio Ruiz",
                    direccion = "Calle Larios 10, Málaga",
                    servicios = listOf(fugas, ServicioReservaDto(2, "Cambio de grifo", 55.0, 60)),
                ),
                selectedServicio = fugas,
                monthLabel = "Diciembre 2026",
                days = sampleDays,
                selectedDay = 15,
                slots = listOf(
                    BookingSlot("a", "09:00"),
                    BookingSlot("b", "10:00"),
                    BookingSlot("c", "11:00"),
                    BookingSlot("d", "12:00"),
                ),
                selectedSlot = BookingSlot("b", "10:00"),
            ),
            onServicioSelect = {},
            onDaySelect = {},
            onSlotSelect = {},
            onRetrySlots = {},
            onConfirm = {},
        )
    }
}

