package com.chapuza.chapuzappandroid.features.messages.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chapuza.chapuzappandroid.core.ui.components.ChapuAvatar
import com.chapuza.chapuzappandroid.core.ui.components.ChapuBadge
import com.chapuza.chapuzappandroid.core.ui.components.ChapuEmptyState
import com.chapuza.chapuzappandroid.core.ui.components.ChapuTextField
import com.chapuza.chapuzappandroid.features.chat.data.dto.ConversacionDto
import com.chapuza.chapuzappandroid.features.chat.presentation.formatHoraBandeja

@Composable
fun MessagesScreen(
    onConversationClick: (ConversacionDto) -> Unit,
    onSearchProfessionals: () -> Unit,
    viewModel: MessagesViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.load() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Mensajes",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(16.dp))
        ChapuTextField(
            value = query,
            onValueChange = viewModel::onQueryChange,
            label = "Buscar una conversación",
            leadingIcon = Icons.Outlined.Search
        )
        Spacer(modifier = Modifier.height(16.dp))

        when (val state = uiState) {
            is MessagesUiState.Loading -> Box(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }

            is MessagesUiState.Error -> Box(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.Center
            ) {
                ChapuEmptyState(
                    icon = Icons.Outlined.Warning,
                    title = "No se han podido cargar los mensajes",
                    message = state.message,
                    buttonText = "Reintentar",
                    onClick = viewModel::load
                )
            }

            is MessagesUiState.Success -> {
                val filtradas = state.conversaciones.filter {
                    it.nombre.contains(query.trim(), ignoreCase = true)
                }
                if (state.conversaciones.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        ChapuEmptyState(
                            icon = Icons.Outlined.Email,
                            title = "Todavía no hay mensajes",
                            message = "Cuando hables con un profesional, verás aquí la conversación",
                            buttonText = "Buscar profesionales",
                            onClick = onSearchProfessionals
                        )
                    }
                } else {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "TUS CONVERSACIONES",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        val sinLeer = state.conversaciones.sumOf { it.noLeidos }
                        if (sinLeer > 0) {
                            Text(
                                text = "$sinLeer sin leer",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filtradas, key = { it.idConversacion }) { conversacion ->
                            ConversationCard(
                                conversacion = conversacion,
                                onClick = { onConversationClick(conversacion) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ConversationCard(
    conversacion: ConversacionDto,
    onClick: () -> Unit,
) {
    val ultimo = conversacion.ultimoMensaje
    val esMio = ultimo != null && ultimo.emisorId != conversacion.interlocutorId

    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ChapuAvatar(name = conversacion.nombre, size = 56.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = conversacion.nombre,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (ultimo != null) {
                        Text(
                            text = formatHoraBandeja(ultimo.creadoEn),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = when {
                            ultimo == null -> "Aún no hay mensajes"
                            esMio -> "Tú: ${ultimo.texto}"
                            else -> ultimo.texto
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (conversacion.noLeidos > 0) {
                        Spacer(modifier = Modifier.width(8.dp))
                        ChapuBadge(
                            text = conversacion.noLeidos.toString(),
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }
    }
}