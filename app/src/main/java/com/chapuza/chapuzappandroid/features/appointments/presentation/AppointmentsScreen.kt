package com.chapuza.chapuzappandroid.features.appointments.presentation

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chapuza.chapuzappandroid.core.ui.components.ChapuButton
import com.chapuza.chapuzappandroid.core.ui.components.ChapuButtonVariant
import com.chapuza.chapuzappandroid.core.ui.components.ChapuEmptyState
import com.chapuza.chapuzappandroid.core.ui.components.ChapuSegmentedControl
import com.chapuza.chapuzappandroid.core.ui.theme.ChapuZappAndroidTheme

@Composable
fun AppointmentsScreen(
    onAppointmentClick: (Appointment) -> Unit,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AppointmentsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val appointmentToCancel by viewModel.appointmentToCancel.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refresh()
    }

    LaunchedEffect(message) {
        message?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.onMessageShown()
        }
    }

    when (val state = uiState) {
        AppointmentsUiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }

        is AppointmentsUiState.Error -> ChapuEmptyState(
            icon = Icons.Outlined.CloudOff,
            title = "Algo ha fallado", // TODO: pasar a strings.xml
            message = state.message,
            onClick = viewModel::loadAppointments,
            buttonText = "Reintentar", // TODO: pasar a strings.xml
        )

        is AppointmentsUiState.Success -> AppointmentsContent(
            appointments = state.appointments,
            onAppointmentClick = onAppointmentClick,
            onSearchClick = onSearchClick,
            onCancelClick = viewModel::onCancelClick,
            modifier = modifier,
        )
    }

    appointmentToCancel?.let { appointment ->
        AlertDialog(
            onDismissRequest = viewModel::onCancelDismiss,
            title = { Text("¿Cancelar la cita?") }, // TODO: pasar a strings.xml
            text = {
                Text(
                    "Se cancelará «${appointment.service}» con ${appointment.professionalName} " +
                            "(${appointment.date}). Esta acción no se puede deshacer.", // TODO: pasar a strings.xml
                )
            },
            confirmButton = {
                ChapuButton(
                    text = "Sí, cancelar", // TODO: pasar a strings.xml
                    onClick = viewModel::confirmCancel,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            dismissButton = {
                ChapuButton(
                    text = "Volver", // TODO: pasar a strings.xml
                    onClick = viewModel::onCancelDismiss,
                    variant = ChapuButtonVariant.Secondary,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
        )
    }
}

@Composable
fun AppointmentsContent(
    appointments: List<Appointment>,
    onAppointmentClick: (Appointment) -> Unit,
    onSearchClick: () -> Unit,
    onCancelClick: (Appointment) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedTab by remember { mutableStateOf(0) }
    val shown = appointments.filter { it.isUpcoming == (selectedTab == 0) }
    Column(
        modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Mis citas", style = MaterialTheme.typography.headlineMedium)
        ChapuSegmentedControl(
            options = listOf("Próximas", "Historial"),
            selectedIndex = selectedTab,
            onSelect = { selectedTab = it })
        if (shown.isEmpty()) {
            ChapuEmptyState(
                icon = Icons.Outlined.DateRange,
                title = if (selectedTab == 0) "No tienes citas próximas" else "Aún no tienes historial",
                message = "Cuando reserves con un profesional, verás tus citas aquí",
                buttonText = "Buscar profesional",
                onClick = onSearchClick,
                modifier = Modifier.fillMaxWidth().padding(top = 48.dp)
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    Text(
                        if (selectedTab == 0) "PRÓXIMAS CITAS" else "ANTERIORES",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                items(shown) { appointment ->
                    AppointmentCard(
                        appointment = appointment,
                        onClick = { onAppointmentClick(appointment) },
                        onCancel = if (appointment.isUpcoming) ({ onCancelClick(appointment) }) else null,
                    )
                }
            }
        }
    }
}


@Preview(showBackground = true, showSystemUi = true)
@Composable
fun AppointmentsScreenPreview() {
    ChapuZappAndroidTheme {
        AppointmentsContent(
            appointments = sampleAppointments,
            onAppointmentClick = {},
            onSearchClick = {},
            onCancelClick = {},
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun AppointmentsScreenEmptyPreview() {
    ChapuZappAndroidTheme {
        AppointmentsContent(
            appointments = emptyList(),
            onAppointmentClick = {},
            onSearchClick = {},
            onCancelClick = {},
        )
    }
}