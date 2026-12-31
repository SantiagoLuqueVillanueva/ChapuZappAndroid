package com.chapuza.chapuzappandroid.features.appointments.presentation

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.compose.runtime.saveable.rememberSaveable
import com.chapuza.chapuzappandroid.features.reviews.presentation.ReviewFormDialog
import com.chapuza.chapuzappandroid.features.reviews.presentation.ReviewFormViewModel
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chapuza.chapuzappandroid.core.data.local.entity.FavoriteProfessionalEntity
import com.chapuza.chapuzappandroid.core.ui.components.ChapuButton
import com.chapuza.chapuzappandroid.core.ui.components.ChapuButtonVariant
import com.chapuza.chapuzappandroid.core.ui.components.ChapuEmptyState
import com.chapuza.chapuzappandroid.core.ui.components.ChapuSegmentedControl
import com.chapuza.chapuzappandroid.core.ui.theme.ChapuZappAndroidTheme

@Composable
fun AppointmentsRouteScreen(
    onFavoritesClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LocalAppointmentsViewModel = hiltViewModel(),
) {
    val localAppointments by viewModel.appointments.collectAsState()
    val professionals by viewModel.favoriteProfessionals.collectAsState()

    var showCreateDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<LocalAppointmentUi?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        AppointmentsContent(
            appointments = localAppointments.map { it.appointment },
            onAppointmentClick = { clicked ->
                editingItem = localAppointments.firstOrNull { it.id.toInt() == clicked.id }
            },
            onSearchClick = {
                if (professionals.isNotEmpty()) {
                    showCreateDialog = true
                } else {
                    onFavoritesClick()
                }
            },
            onFavoritesClick = onFavoritesClick,
            onDeleteClick = { clicked ->
                viewModel.deleteAppointment(clicked.id.toLong())
            },
        )

        FloatingActionButton(
            onClick = { showCreateDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ) {
            Icon(Icons.Default.Add, contentDescription = "Nueva cita guardada")
        }
    }

    if (showCreateDialog) {
        if (professionals.isEmpty()) {
            AlertDialog(
                onDismissRequest = { showCreateDialog = false },
                title = { Text("Sin profesionales favoritos") },
                text = {
                    Text("Primero añade al menos un profesional favorito para poder asociarle una cita.")
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showCreateDialog = false
                            onFavoritesClick()
                        },
                    ) {
                        Text("Ir a favoritos")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showCreateDialog = false }) {
                        Text("Cerrar")
                    }
                },
            )
        } else {
            AppointmentFormDialog(
                title = "Nueva cita guardada",
                professionals = professionals,
                initialItem = null,
                onDismiss = { showCreateDialog = false },
                onSave = { profId, service, date, price, status, notes ->
                    viewModel.createAppointment(
                        professionalId = profId,
                        service = service,
                        date = date,
                        price = price,
                        status = status,
                        notes = notes,
                    )
                    showCreateDialog = false
                },
            )
        }
    }

    editingItem?.let { item ->
        AppointmentFormDialog(
            title = "Editar cita guardada",
            professionals = professionals,
            initialItem = item,
            onDismiss = { editingItem = null },
            onSave = { profId, service, date, price, status, notes ->
                viewModel.updateAppointment(
                    id = item.id,
                    professionalId = profId,
                    service = service,
                    date = date,
                    price = price,
                    status = status,
                    notes = notes,
                )
                editingItem = null
            },
            onDelete = {
                viewModel.deleteAppointment(item.id)
                editingItem = null
            },
        )
    }
}

@Composable
fun AppointmentsScreen(
    onAppointmentClick: (Appointment) -> Unit,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AppointmentsViewModel = hiltViewModel(),
    reviewViewModel: ReviewFormViewModel = hiltViewModel(),
) {
    val reviewed by reviewViewModel.reviewed.collectAsStateWithLifecycle()
    ReviewFormDialog(reviewViewModel)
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
            onReviewClick = reviewViewModel::open,
            reviewed = reviewed,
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
    onCancelClick: ((Appointment) -> Unit)? = null,
    modifier: Modifier = Modifier,
    onFavoritesClick: (() -> Unit)? = null,
    onDeleteClick: ((Appointment) -> Unit)? = null,
    onReviewClick: ((Int, Int) -> Unit)? = null,
    reviewed: Set<Int> = emptySet(),
) {
    var selectedTab by rememberSaveable { mutableStateOf(0) }
    val shown = appointments.filter { it.isUpcoming == (selectedTab == 0) }
    Column(
        modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Mis citas", style = MaterialTheme.typography.headlineMedium)
            if (onFavoritesClick != null) {
                OutlinedButton(onClick = onFavoritesClick) {
                    Icon(
                        Icons.Outlined.FavoriteBorder,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 6.dp),
                    )
                    Text("Favoritos")
                }
            }
        }
        ChapuSegmentedControl(
            options = listOf("Próximas", "Historial"),
            selectedIndex = selectedTab,
            onSelect = { selectedTab = it },
        )
        if (shown.isEmpty()) {
            ChapuEmptyState(
                icon = Icons.Outlined.DateRange,
                title = if (selectedTab == 0) "No tienes citas próximas" else "Aún no tienes historial",
                message = "Cuando reserves con un profesional, verás tus citas aquí",
                buttonText = "Buscar profesional",
                onClick = onSearchClick,
                modifier = Modifier.fillMaxWidth().padding(top = 48.dp),
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    Text(
                        if (selectedTab == 0) "PRÓXIMAS CITAS" else "ANTERIORES",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                items(shown, key = { it.id }) { appointment ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        val professionalId = appointment.professionalId
                        val reviewAction: (() -> Unit)? = if (
                            appointment.status == AppointmentStatus.Completed &&
                            professionalId != null && onReviewClick != null
                        ) {
                            { onReviewClick(appointment.id, professionalId) }
                        } else null
                        AppointmentCard(
                            appointment = appointment,
                            onClick = reviewAction ?: { onAppointmentClick(appointment) },
                            onReview = reviewAction,
                            reviewed = appointment.id in reviewed,
                            onCancel = if (appointment.isUpcoming && onCancelClick != null) {
                                { onCancelClick(appointment) }
                            } else {
                                null
                            },
                            modifier = Modifier.weight(1f),
                        )
                        if (onDeleteClick != null) {
                            IconButton(onClick = { onDeleteClick(appointment) }) {
                                Icon(
                                    Icons.Outlined.Delete,
                                    contentDescription = "Eliminar cita",
                                    tint = MaterialTheme.colorScheme.error,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppointmentFormDialog(
    title: String,
    professionals: List<FavoriteProfessionalEntity>,
    initialItem: LocalAppointmentUi?,
    onDismiss: () -> Unit,
    onSave: (
        professionalId: Long,
        service: String,
        date: String,
        price: Int,
        status: AppointmentStatus,
        notes: String,
    ) -> Unit,
    onDelete: (() -> Unit)? = null,
) {
    var selectedProfId by remember {
        mutableStateOf(initialItem?.professionalId ?: professionals.firstOrNull()?.id ?: 0L)
    }
    var profMenuExpanded by remember { mutableStateOf(false) }
    var service by remember { mutableStateOf(initialItem?.appointment?.service ?: "") }
    var date by remember { mutableStateOf(initialItem?.appointment?.date ?: "Lun, 2 dic · 10:00") }
    var priceText by remember { mutableStateOf(initialItem?.appointment?.price?.toString() ?: "45") }
    var selectedStatus by remember {
        mutableStateOf(initialItem?.appointment?.status ?: AppointmentStatus.Pending)
    }
    var statusMenuExpanded by remember { mutableStateOf(false) }
    var notes by remember { mutableStateOf(initialItem?.notes ?: "") }

    val selectedProfName = professionals.firstOrNull { it.id == selectedProfId }?.name ?: "Seleccionar"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ExposedDropdownMenuBox(
                    expanded = profMenuExpanded,
                    onExpandedChange = { profMenuExpanded = it },
                ) {
                    OutlinedTextField(
                        value = selectedProfName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Profesional favorito") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = profMenuExpanded) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth(),
                    )
                    ExposedDropdownMenu(
                        expanded = profMenuExpanded,
                        onDismissRequest = { profMenuExpanded = false },
                    ) {
                        professionals.forEach { prof ->
                            DropdownMenuItem(
                                text = { Text("${prof.name} (${prof.sector})") },
                                onClick = {
                                    selectedProfId = prof.id
                                    profMenuExpanded = false
                                },
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = service,
                    onValueChange = { service = it },
                    label = { Text("Servicio") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("Fecha y hora") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Precio (€)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                ExposedDropdownMenuBox(
                    expanded = statusMenuExpanded,
                    onExpandedChange = { statusMenuExpanded = it },
                ) {
                    OutlinedTextField(
                        value = selectedStatus.name,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Estado") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusMenuExpanded) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth(),
                    )
                    ExposedDropdownMenu(
                        expanded = statusMenuExpanded,
                        onDismissRequest = { statusMenuExpanded = false },
                    ) {
                        AppointmentStatus.entries.forEach { st ->
                            DropdownMenuItem(
                                text = { Text(st.name) },
                                onClick = {
                                    selectedStatus = st
                                    statusMenuExpanded = false
                                },
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notas") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val price = priceText.toIntOrNull() ?: 0
                    if (selectedProfId > 0 && service.isNotBlank() && date.isNotBlank()) {
                        onSave(selectedProfId, service, date, price, selectedStatus, notes)
                    }
                },
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            Row {
                if (onDelete != null) {
                    TextButton(onClick = onDelete) {
                        Text("Eliminar", color = MaterialTheme.colorScheme.error)
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancelar")
                }
            }
        },
    )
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
