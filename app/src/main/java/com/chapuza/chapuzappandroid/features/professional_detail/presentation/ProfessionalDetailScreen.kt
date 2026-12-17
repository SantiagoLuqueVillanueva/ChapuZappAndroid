package com.chapuza.chapuzappandroid.features.professional_detail.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chapuza.chapuzappandroid.R
import com.chapuza.chapuzappandroid.core.ui.components.ChapuButton
import com.chapuza.chapuzappandroid.core.ui.components.ChapuSegmentedControl
import com.chapuza.chapuzappandroid.core.ui.components.ChapuTopBar
import com.chapuza.chapuzappandroid.core.ui.theme.ChapuZappAndroidTheme
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.platform.LocalContext
import android.content.ActivityNotFoundException
import android.widget.Toast

@Composable
fun ProfessionalDetailScreen(
    professionalId: String = "1",
    onBack: () -> Unit = {},
    onBookClick: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var isFavorite by remember { mutableStateOf(false) }
    val phone = "952123456" // TODO: sustituir por el teléfono real cuando venga del backend
    val context = LocalContext.current

    // Datos según el id recibido
    val professionalName: String
    val professionalJob: String
    val professionalRating: String
    val professionalReviews: String
    val professionalLocation: String
    val professionalServices: List<Triple<String, String, String>>

    when (professionalId) {
        "2" -> {
            professionalName = "Laura R."
            professionalJob = "Electricidad · 6 años de experiencia"
            professionalRating = "4,8"
            professionalReviews = "(94 reseñas)"
            professionalLocation = "Campanillas, Málaga · a 0,4 km de ti"
            professionalServices = listOf(
                Triple("Instalación de enchufe", "Material incluido · 30 min", "30 €"),
                Triple("Revisión de cuadro eléctrico", "Diagnóstico y boletín", "70 €"),
                Triple("Instalación de lámpara", "Montaje y conexión", "40 €"),
            )
        }
        "3" -> {
            professionalName = "Marta S."
            professionalJob = "Pintura · 5 años de experiencia"
            professionalRating = "4,8"
            professionalReviews = "(76 reseñas)"
            professionalLocation = "Teatinos, Málaga · a 0,9 km de ti"
            professionalServices = listOf(
                Triple("Pintar habitación", "Hasta 12 m² con pintura", "120 €"),
                Triple("Reparar humedades", "Tratamiento y sellado", "80 €"),
                Triple("Alisar pared", "Por metro cuadrado", "20 €"),
            )
        }
        "4" -> {
            professionalName = "Pablo G."
            professionalJob = "Carpintería · 10 años de experiencia"
            professionalRating = "4,7"
            professionalReviews = "(112 reseñas)"
            professionalLocation = "Málaga Centro · a 1,2 km de ti"
            professionalServices = listOf(
                Triple("Montaje de mueble", "Tipo kit / estantería", "45 €"),
                Triple("Ajuste de puerta", "Cepillado y bisagras", "35 €"),
                Triple("Instalación de cerradura", "Cerradura de seguridad", "65 €"),
            )
        }
        else -> {
            professionalName = "Javier Moreno"
            professionalJob = "Fontanero · 8 años de experiencia"
            professionalRating = "4,9"
            professionalReviews = "(128 reseñas)"
            professionalLocation = "Campanillas, Málaga · a 0,4 km de ti"
            professionalServices = listOf(
                Triple("Cambio de grifo", "Instalación · 45–60 min", "45 €"),
                Triple("Reparación de fuga", "Diagnóstico incluido", "55 €"),
                Triple("Desatasco de lavabo", "Limpieza y revisión", "60 €"),
            )
        }
    }
    val tabs = listOf(
        stringResource(R.string.professional_tab_prices),
        stringResource(R.string.professional_tab_reviews),
        stringResource(R.string.professional_tab_schedule),
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // Barra superior con botón volver y favorito
        ChapuTopBar(
            title = stringResource(R.string.professional_detail_title),
            onBack = onBack,
            trailingIcon = {
                IconButton(onClick = { isFavorite = !isFavorite }) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = stringResource(R.string.professional_favorite_content_description),
                        tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    )
                }
            },
        )

        // Contenido con scroll
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Cabecera: Avatar, nombre y valoración
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = null,
                        modifier = Modifier.size(42.dp),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = professionalName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = professionalJob,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp),
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "$professionalRating $professionalReviews",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }

            // Píldora Profesional Verificado
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_verified),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Text(
                        text = stringResource(R.string.professional_verified),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }

            // Tarjeta de ubicación
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = professionalLocation,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Pestañas (esqueleto visual con selección fija en Precios)
            ChapuSegmentedControl(
                options = tabs,
                selectedIndex = 0,
                onSelect = {},
                selectedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                selectedContentColor = MaterialTheme.colorScheme.onSurface,
            )

            // Tarjeta de servicios con filas clickables
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    professionalServices.forEachIndexed { index, (title, description, price) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = {})
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                text = price,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                            )
                        }
                        if (index < professionalServices.lastIndex) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant,
                                thickness = 1.dp,
                            )
                        }
                    }
                }
            }
            ChapuButton(
                text = "Llamar",
                onClick = {
                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
                    try {
                        context.startActivity(intent)
                    } catch (e: ActivityNotFoundException) {
                        Toast.makeText(context, "No hay ninguna app para llamar", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        // Botones inferiores reutilizando ChapuButton
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(top = 16.dp, bottom = 28.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ChapuButton(
                text = stringResource(R.string.professional_action_chat),
                onClick = {},
                modifier = Modifier.weight(1f),
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                leadingIcon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_chat),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                },
            )

            ChapuButton(
                text = stringResource(R.string.professional_action_book),
                onClick = { onBookClick(professionalId) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, locale = "es")
@Composable
private fun ProfessionalDetailScreenPreview() {
    ChapuZappAndroidTheme {
        ProfessionalDetailScreen()
    }
}
