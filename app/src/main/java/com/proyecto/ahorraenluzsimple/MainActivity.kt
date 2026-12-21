package com.proyecto.ahorraenluzsimple

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.proyecto.ahorraenluzsimple.ui.HoraPrecioUi
import com.proyecto.ahorraenluzsimple.ui.LuzUiState
import com.proyecto.ahorraenluzsimple.ui.LuzViewModel
import com.proyecto.ahorraenluzsimple.ui.theme.AhorraEnLuzSimpleTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AhorraEnLuzSimpleTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    PantallaLuz(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun PantallaLuz(
    modifier: Modifier = Modifier,
    luzViewModel: LuzViewModel = viewModel()
) {
    val estado = luzViewModel.uiState
    val esHoy = luzViewModel.viendoHoy

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // --- SELECTOR SUPERIOR: BOTONES HOY / MAÑANA ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Botón HOY
            if (esHoy) {
                Button(
                    onClick = { },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Hoy")
                }
            } else {
                OutlinedButton(
                    onClick = { luzViewModel.cargarPrecios(esHoy = true) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Hoy")
                }
            }

            // Botón MAÑANA
            if (!esHoy) {
                Button(
                    onClick = { },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Mañana")
                }
            } else {
                OutlinedButton(
                    onClick = { luzViewModel.cargarPrecios(esHoy = false) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Mañana")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- CONTENIDO DINÁMICO SEGÚN EL ESTADO ---
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            when (estado) {
                is LuzUiState.Cargando -> {
                    CircularProgressIndicator()
                }
                is LuzUiState.Error -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = estado.mensaje,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { luzViewModel.cargarPrecios(esHoy = esHoy) }) {
                            Text("Reintentar")
                        }
                    }
                }
                is LuzUiState.Exito -> {
                    ContenidoExito(estado = estado, esHoy = esHoy)
                }
            }
        }
    }
}

@Composable
fun ContenidoExito(estado: LuzUiState.Exito, esHoy: Boolean) {
    val colorBarato = Color(0xFF2E7D32)
    val colorCaro = Color(0xFFC62828)

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = if (esHoy) "Precio de la Luz Hoy" else "Precio de la Luz Mañana",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        // La tarjeta de "Ahora" solo se pinta si estamos viendo HOY
        if (esHoy) {
            estado.horaActual?.let { actual ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Ahora (${actual.horaTexto})",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = String.format("%.4f €/kWh", actual.precioKwh),
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.Bold,
                            color = if (actual.esBarata) colorBarato else colorCaro
                        )
                        Text(
                            text = if (actual.esBarata) "Tramo económico" else "Tramo elevado",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        // Tarjetas de Mínimo y Máximo (se ven tanto Hoy como Mañana)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            estado.horaMasBarata?.let { min ->
                TarjetaResumen(
                    titulo = "Más barata (${min.horaTexto})",
                    precio = min.precioKwh,
                    colorTexto = colorBarato,
                    modifier = Modifier.weight(1f)
                )
            }
            estado.horaMasCara?.let { max ->
                TarjetaResumen(
                    titulo = "Más cara (${max.horaTexto})",
                    precio = max.precioKwh,
                    colorTexto = colorCaro,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Precios por horas (Media: ${String.format("%.4f", estado.precioMedio)} €)",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Lista con las 24 horas
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(estado.listaHoras) { itemHora ->
                val esAhora = esHoy && (itemHora.horaNumerica == estado.horaActual?.horaNumerica)
                FilaHora(
                    item = itemHora,
                    esHoraActual = esAhora,
                    colorBarato = colorBarato,
                    colorCaro = colorCaro
                )
            }
        }
    }
}

@Composable
fun TarjetaResumen(
    titulo: String,
    precio: Double,
    colorTexto: Color,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = titulo, style = MaterialTheme.typography.labelMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = String.format("%.4f €", precio),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colorTexto
            )
        }
    }
}

@Composable
fun FilaHora(
    item: HoraPrecioUi,
    esHoraActual: Boolean,
    colorBarato: Color,
    colorCaro: Color
) {
    val colorFondo = if (esHoraActual) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = colorFondo)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Agrupamos la hora y la posible etiqueta Top 3 en una sub-fila
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (esHoraActual) "${item.horaTexto} (Ahora)" else item.horaTexto,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (esHoraActual) FontWeight.Bold else FontWeight.Normal
                )

                // Si es una de las 3 más baratas, mostramos una insignia discreta y elegante
                if (item.esTop3Barata) {
                    Surface(
                        color = colorBarato.copy(alpha = 0.15f),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            text = "★ Mínimo",
                            color = colorBarato,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Text(
                text = String.format("%.4f €/kWh", item.precioKwh),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = if (item.esBarata) colorBarato else colorCaro
            )
        }
    }
}