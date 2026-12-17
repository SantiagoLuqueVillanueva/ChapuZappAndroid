package com.chapuza.chapuzappandroid.features.profile.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chapuza.chapuzappandroid.R
import com.chapuza.chapuzappandroid.core.ui.components.ChapuAvatar
import com.chapuza.chapuzappandroid.core.ui.components.ChapuEmptyState
import com.chapuza.chapuzappandroid.core.ui.components.ChapuListItem
import com.chapuza.chapuzappandroid.core.ui.components.ChapuStatCard
import com.chapuza.chapuzappandroid.core.ui.theme.ChapuZappAndroidTheme
import com.chapuza.chapuzappandroid.features.auth.data.dto.UsuarioDto

@Composable
fun ProfileScreen(
    onSettingsClick: () -> Unit,
    onFavoritesClick: () -> Unit = {},
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    when (val state = uiState) {
        ProfileUiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        is ProfileUiState.Error -> ChapuEmptyState(
            icon = Icons.Outlined.CloudOff,
            title = "Algo ha fallado",
            message = state.message,
            onClick = viewModel::loadProfile,
            buttonText = "Reintentar",
        )
        is ProfileUiState.Success -> ProfileContent(
            usuario = state.usuario,
            onSettingsClick = onSettingsClick,
            onFavoritesClick = onFavoritesClick,
        )
    }
}

@Composable
private fun ProfileContent(
    usuario: UsuarioDto,
    onSettingsClick: () -> Unit,
    onFavoritesClick: () -> Unit = {},
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Perfil", style = MaterialTheme.typography.headlineMedium)
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                ChapuAvatar(
                    name = usuario.nombre,
                    size = 56.dp,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(usuario.nombre, style = MaterialTheme.typography.titleLarge)
                    Text(
                        usuario.email,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                ) {
                    IconButton(onClick = {}) {
                        Icon(Icons.Outlined.Edit, contentDescription = "Editar perfil")
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ChapuStatCard("12", "Citas", Modifier.weight(1f))
            ChapuStatCard("5", "Favoritos", Modifier.weight(1f))
            ChapuStatCard("8", "Reseñas", Modifier.weight(1f))
        }
        Text("Tu cuenta", style = MaterialTheme.typography.titleMedium)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column {
                ChapuListItem(
                    icon = rememberVectorPainter(Icons.Outlined.FavoriteBorder),
                    title = "Profesionales favoritos",
                    onClick = onFavoritesClick,
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                ChapuListItem(
                    icon = painterResource(R.drawable.ic_tune),
                    title = "Ajustes",
                    onClick = onSettingsClick,
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                ChapuListItem(
                    icon = rememberVectorPainter(Icons.Outlined.Place),
                    title = "Direcciones",
                    trailingText = "2 guardadas",
                    onClick = {},
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                ChapuListItem(
                    icon = rememberVectorPainter(Icons.Outlined.Notifications),
                    title = "Notificaciones",
                    onClick = {},
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                ChapuListItem(
                    icon = painterResource(R.drawable.ic_help),
                    title = "Ayuda",
                    onClick = {},
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun ProfileScreenPreview() {
    ChapuZappAndroidTheme {
        ProfileContent(
            usuario = UsuarioDto(1, "Adrián Gutiérrez", "guti@correo.com", "CLIENTE", "2026-12-11"),
            onSettingsClick = {},
        )
    }
}