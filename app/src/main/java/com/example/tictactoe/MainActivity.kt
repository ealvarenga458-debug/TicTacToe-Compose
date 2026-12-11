package com.example.tictactoe

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.random.Random

data class EstiloFicha(
    val nombre: String,
    val fichaX: String,
    val fichaO: String
)

data class TemaInfantil(
    val nombre: String,
    val fondoApp: Color,
    val superficieTarjeta: Color,
    val casillaVacia: Color,
    val bordeCasilla: Color,
    val colorJugadorX: Color,
    val colorJugadorO: Color,
    val resaltadoGanador: Color,
    val acentoPrimario: Color,
    val acentoSecundario: Color
)

enum class EstiloTablero(val etiqueta: String) {
    CLASICO("Suave"),
    BURBUJAS("Burbujas"),
    DULCE("Caramelos")
}

enum class ModoJuego(val etiqueta: String) {
    DOS_JUGADORES("2 Jugadores"),
    CONTRA_IA("1 Jugador vs IA")
}

enum class DificultadIA(val etiqueta: String) {
    FACIL("Fácil"),
    NORMAL("Normal"),
    DIFICIL("Difícil")
}

private val ESTILOS_DISPONIBLES = listOf(
    EstiloFicha("Clásico", "X", "O"),
    EstiloFicha("Geométrico", "▲", "●"),
    EstiloFicha("Símbolos", "★", "♥")
)

private val TEMAS_INFANTILES = listOf(
    TemaInfantil(
        nombre = "Chicle y Cielo",
        fondoApp = Color(0xFFFFF8E7),
        superficieTarjeta = Color(0xFFFFFFFF),
        casillaVacia = Color(0xFFE0F2FE),
        bordeCasilla = Color(0xFF38BDF8),
        colorJugadorX = Color(0xFF2563EB),
        colorJugadorO = Color(0xFFF43F5E),
        resaltadoGanador = Color(0xFFFEF08A),
        acentoPrimario = Color(0xFFFF6B6B),
        acentoSecundario = Color(0xFFFFD166)
    ),
    TemaInfantil(
        nombre = "Selva Divertida",
        fondoApp = Color(0xFFF0FDF4),
        superficieTarjeta = Color(0xFFFFFFFF),
        casillaVacia = Color(0xFFDCFCE7),
        bordeCasilla = Color(0xFF22C55E),
        colorJugadorX = Color(0xFF059669),
        colorJugadorO = Color(0xFFF97316),
        resaltadoGanador = Color(0xFFBAE6FD),
        acentoPrimario = Color(0xFF10B981),
        acentoSecundario = Color(0xFFFBBF24)
    ),
    TemaInfantil(
        nombre = "Fiesta Morada",
        fondoApp = Color(0xFFFDF4FF),
        superficieTarjeta = Color(0xFFFFFFFF),
        casillaVacia = Color(0xFFFAE8FF),
        bordeCasilla = Color(0xFFC084FC),
        colorJugadorX = Color(0xFF7C3AED),
        colorJugadorO = Color(0xFFEC4899),
        resaltadoGanador = Color(0xFFBBF7D0),
        acentoPrimario = Color(0xFF9333EA),
        acentoSecundario = Color(0xFFF472B6)
    )
)

private val LINEAS_GANADORAS = listOf(
    listOf(0, 1, 2),
    listOf(3, 4, 5),
    listOf(6, 7, 8),
    listOf(0, 3, 6),
    listOf(1, 4, 7),
    listOf(2, 5, 8),
    listOf(0, 4, 8),
    listOf(2, 4, 6)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                TresEnRayaApp()
            }
        }
    }
}

@Composable
fun TresEnRayaApp() {
    var enPartida by remember { mutableStateOf(false) }

    var modoJuego by remember { mutableStateOf(ModoJuego.DOS_JUGADORES) }
    var dificultadIA by remember { mutableStateOf(DificultadIA.NORMAL) }
    var estiloTablero by remember { mutableStateOf(EstiloTablero.CLASICO) }
    var indiceEstilo by remember { mutableIntStateOf(0) }
    var indiceTema by remember { mutableIntStateOf(0) }

    val estiloFicha = ESTILOS_DISPONIBLES[indiceEstilo]
    val tema = TEMAS_INFANTILES[indiceTema]

    val tablero = remember { mutableStateListOf("", "", "", "", "", "", "", "", "") }
    var turnoActual by remember { mutableStateOf("X") }
    var ganador by remember { mutableStateOf<String?>(null) }
    var esEmpate by remember { mutableStateOf(false) }
    var avisoReinicio by remember { mutableStateOf<String?>(null) }
    var lineaGanadora by remember { mutableStateOf<List<Int>?>(null) }
    var estaPausado by remember { mutableStateOf(false) }
    var iaPensando by remember { mutableStateOf(false) }

    var victoriasX by remember { mutableIntStateOf(0) }
    var victoriasO by remember { mutableIntStateOf(0) }

    fun limpiarRonda(resetMarcador: Boolean = false, limpiarAviso: Boolean = true) {
        for (i in 0..8) {
            tablero[i] = ""
        }
        turnoActual = "X"
        ganador = null
        esEmpate = false
        lineaGanadora = null
        estaPausado = false
        iaPensando = false
        if (limpiarAviso) {
            avisoReinicio = null
        }
        if (resetMarcador) {
            victoriasX = 0
            victoriasO = 0
        }
    }

    fun evaluarGanador(estadoTablero: List<String>): Pair<String?, List<Int>?> {
        for (linea in LINEAS_GANADORAS) {
            val (a, b, c) = linea
            val marca = estadoTablero[a]
            if (marca.isNotEmpty() && marca == estadoTablero[b] && marca == estadoTablero[c]) {
                return Pair(marca, linea)
            }
        }
        return Pair(null, null)
    }

    fun hayMovimientosUtilesRestantes(estadoTablero: List<String>): Boolean {
        val libres = estadoTablero.indices.filter { estadoTablero[it].isEmpty() }
        if (libres.isEmpty()) return false

        val puedeFormarLinea = LINEAS_GANADORAS.any { linea ->
            val fichas = linea.map { estadoTablero[it] }
            !(fichas.contains("X") && fichas.contains("O"))
        }
        return puedeFormarLinea
    }

    fun realizarJugada(indice: Int, porIA: Boolean = false) {
        if (!enPartida || estaPausado) return
        if (ganador != null || esEmpate) return
        if (indice !in 0..8 || tablero[indice].isNotEmpty()) return
        if (modoJuego == ModoJuego.CONTRA_IA && turnoActual == "O" && !porIA) return

        avisoReinicio = null
        val jugadorQueJuega = turnoActual
        tablero[indice] = jugadorQueJuega

        val (ganadorDetectado, lineaDetectada) = evaluarGanador(tablero.toList())
        if (ganadorDetectado != null) {
            ganador = ganadorDetectado
            lineaGanadora = lineaDetectada
            if (ganadorDetectado == "X") {
                victoriasX++
            } else if (ganadorDetectado == "O") {
                victoriasO++
            }
            return
        }

        val sinCasillasLibres = tablero.none { it.isEmpty() }
        val sinMovimientosUtiles = !hayMovimientosUtilesRestantes(tablero.toList())

        if (sinCasillasLibres || sinMovimientosUtiles) {
            esEmpate = true
            avisoReinicio = if (sinCasillasLibres) {
                "¡Empate! No quedan más movimientos. Reiniciando ronda..."
            } else {
                "¡Empate técnico! Ya no es posible completar línea. Reiniciando ronda..."
            }
            return
        }

        turnoActual = if (jugadorQueJuega == "X") "O" else "X"
    }

    LaunchedEffect(esEmpate, enPartida) {
        if (enPartida && esEmpate) {
            delay(1600L)
            if (enPartida && esEmpate) {
                limpiarRonda(resetMarcador = false, limpiarAviso = false)
                delay(1800L)
                avisoReinicio = null
            }
        }
    }

    LaunchedEffect(enPartida, modoJuego, dificultadIA, turnoActual, ganador, esEmpate, estaPausado) {
        if (
            enPartida &&
            modoJuego == ModoJuego.CONTRA_IA &&
            turnoActual == "O" &&
            ganador == null &&
            !esEmpate &&
            !estaPausado
        ) {
            iaPensando = true
            delay(480L)
            if (enPartida && modoJuego == ModoJuego.CONTRA_IA && turnoActual == "O" && ganador == null && !esEmpate && !estaPausado) {
                val casillaElegida = elegirMovimientoIA(tablero.toList(), dificultadIA)
                if (casillaElegida != null) {
                    realizarJugada(casillaElegida, porIA = true)
                }
            }
            iaPensando = false
        } else {
            iaPensando = false
        }
    }

    val textoPrincipal = Color(0xFF1E293B)
    val textoSecundario = Color(0xFF475569)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = tema.fondoApp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(16.dp)
        ) {
            if (!enPartida) {
                MenuConfiguracionInfantil(
                    modoJuego = modoJuego,
                    onModoChange = { modoJuego = it },
                    dificultadIA = dificultadIA,
                    onDificultadChange = { dificultadIA = it },
                    estiloTablero = estiloTablero,
                    onEstiloTableroChange = { estiloTablero = it },
                    indiceEstilo = indiceEstilo,
                    onEstiloChange = { indiceEstilo = it },
                    indiceTema = indiceTema,
                    onTemaChange = { indiceTema = it },
                    textoPrincipal = textoPrincipal,
                    textoSecundario = textoSecundario,
                    tema = tema,
                    onIniciarPartida = {
                        limpiarRonda(resetMarcador = true, limpiarAviso = true)
                        enPartida = true
                    }
                )
            } else {
                PantallaJuegoInfantil(
                    tablero = tablero,
                    turnoActual = turnoActual,
                    ganador = ganador,
                    esEmpate = esEmpate,
                    avisoReinicio = avisoReinicio,
                    lineaGanadora = lineaGanadora,
                    estaPausado = estaPausado,
                    iaPensando = iaPensando,
                    modoJuego = modoJuego,
                    dificultadIA = dificultadIA,
                    estiloTablero = estiloTablero,
                    estilo = estiloFicha,
                    tema = tema,
                    victoriasX = victoriasX,
                    victoriasO = victoriasO,
                    textoPrincipal = textoPrincipal,
                    textoSecundario = textoSecundario,
                    onCasillaClick = { idx -> realizarJugada(idx, porIA = false) },
                    onTogglePausa = {
                        if (ganador == null && !esEmpate) {
                            estaPausado = !estaPausado
                        }
                    },
                    onReiniciarJuego = { limpiarRonda(resetMarcador = false, limpiarAviso = true) },
                    onIrMenu = {
                        estaPausado = false
                        iaPensando = false
                        avisoReinicio = null
                        enPartida = false
                    }
                )
            }
        }
    }
}

@Composable
private fun BotonAnimado(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    relleno: Boolean = true,
    colorFondo: Color = Color(0xFFFF6B6B),
    colorTexto: Color = Color.White,
    colorBorde: Color = Color(0xFF1E293B),
    tamanoTexto: Int = 15,
    forma: Shape = RoundedCornerShape(18.dp)
) {
    val interactionSource = remember { MutableInteractionSource() }
    val presionado by interactionSource.collectIsPressedAsState()
    val escala by animateFloatAsState(
        targetValue = when {
            !enabled -> 1f
            presionado -> 0.90f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "escalaBoton"
    )

    if (relleno) {
        Button(
            onClick = onClick,
            enabled = enabled,
            interactionSource = interactionSource,
            shape = forma,
            border = BorderStroke(2.dp, colorBorde),
            colors = ButtonDefaults.buttonColors(
                containerColor = colorFondo,
                contentColor = colorTexto,
                disabledContainerColor = colorFondo.copy(alpha = 0.55f),
                disabledContentColor = colorTexto.copy(alpha = 0.8f)
            ),
            modifier = modifier.scale(escala)
        ) {
            Text(
                text = texto,
                fontSize = tamanoTexto.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            enabled = enabled,
            interactionSource = interactionSource,
            shape = forma,
            border = BorderStroke(2.dp, colorBorde),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = colorFondo,
                contentColor = colorTexto,
                disabledContainerColor = colorFondo.copy(alpha = 0.55f),
                disabledContentColor = colorTexto.copy(alpha = 0.7f)
            ),
            modifier = modifier.scale(escala)
        ) {
            Text(
                text = texto,
                fontSize = tamanoTexto.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun MenuConfiguracionInfantil(
    modoJuego: ModoJuego,
    onModoChange: (ModoJuego) -> Unit,
    dificultadIA: DificultadIA,
    onDificultadChange: (DificultadIA) -> Unit,
    estiloTablero: EstiloTablero,
    onEstiloTableroChange: (EstiloTablero) -> Unit,
    indiceEstilo: Int,
    onEstiloChange: (Int) -> Unit,
    indiceTema: Int,
    onTemaChange: (Int) -> Unit,
    textoPrincipal: Color,
    textoSecundario: Color,
    tema: TemaInfantil,
    onIniciarPartida: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = tema.acentoSecundario),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(2.5.dp, textoPrincipal),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(tema.superficieTarjeta)
                        .border(2.dp, textoPrincipal, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "X/O",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = tema.colorJugadorX
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Tres en Raya",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = textoPrincipal
                    )
                    Text(
                        text = "¡Elige tu modo, tablero, fichas y colores!",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = textoPrincipal
                    )
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = tema.superficieTarjeta),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(2.dp, tema.bordeCasilla),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "¿Quién juega?",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = textoPrincipal
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ModoJuego.entries.forEach { modo ->
                        val seleccionado = modo == modoJuego
                        BotonAnimado(
                            texto = modo.etiqueta,
                            onClick = { onModoChange(modo) },
                            relleno = seleccionado,
                            colorFondo = if (seleccionado) tema.acentoPrimario else tema.casillaVacia,
                            colorTexto = if (seleccionado) Color.White else textoPrincipal,
                            colorBorde = if (seleccionado) textoPrincipal else tema.bordeCasilla,
                            tamanoTexto = 13,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (modoJuego == ModoJuego.CONTRA_IA) {
                    Text(
                        text = "Nivel de la IA",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = textoSecundario
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        DificultadIA.entries.forEach { nivel ->
                            val activo = nivel == dificultadIA
                            BotonAnimado(
                                texto = nivel.etiqueta,
                                onClick = { onDificultadChange(nivel) },
                                relleno = activo,
                                colorFondo = if (activo) tema.colorJugadorX else tema.casillaVacia,
                                colorTexto = if (activo) Color.White else textoPrincipal,
                                colorBorde = if (activo) textoPrincipal else tema.bordeCasilla,
                                tamanoTexto = 13,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = tema.superficieTarjeta),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(2.dp, tema.bordeCasilla),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Estilo del tablero",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = textoPrincipal
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    EstiloTablero.entries.forEach { estilo ->
                        val seleccionado = estilo == estiloTablero
                        BotonAnimado(
                            texto = estilo.etiqueta,
                            onClick = { onEstiloTableroChange(estilo) },
                            relleno = seleccionado,
                            colorFondo = if (seleccionado) tema.colorJugadorO else tema.casillaVacia,
                            colorTexto = if (seleccionado) Color.White else textoPrincipal,
                            colorBorde = if (seleccionado) textoPrincipal else tema.bordeCasilla,
                            tamanoTexto = 13,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = tema.superficieTarjeta),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(2.dp, tema.bordeCasilla),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Fichas y formas",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = textoPrincipal
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ESTILOS_DISPONIBLES.forEachIndexed { idx, estilo ->
                        val seleccionado = idx == indiceEstilo
                        BotonAnimado(
                            texto = "${estilo.fichaX} / ${estilo.fichaO}",
                            onClick = { onEstiloChange(idx) },
                            relleno = seleccionado,
                            colorFondo = if (seleccionado) tema.acentoSecundario else tema.casillaVacia,
                            colorTexto = textoPrincipal,
                            colorBorde = if (seleccionado) textoPrincipal else tema.bordeCasilla,
                            tamanoTexto = 15,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = tema.superficieTarjeta),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(2.dp, tema.bordeCasilla),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Colores divertidos",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = textoPrincipal
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TEMAS_INFANTILES.forEachIndexed { idx, itemTema ->
                        val seleccionado = idx == indiceTema
                        BotonAnimado(
                            texto = itemTema.nombre,
                            onClick = { onTemaChange(idx) },
                            relleno = seleccionado,
                            colorFondo = if (seleccionado) itemTema.acentoPrimario else itemTema.casillaVacia,
                            colorTexto = if (seleccionado) Color.White else textoPrincipal,
                            colorBorde = if (seleccionado) textoPrincipal else itemTema.bordeCasilla,
                            tamanoTexto = 12,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        BotonAnimado(
            texto = "¡Iniciar Partida!",
            onClick = onIniciarPartida,
            relleno = true,
            colorFondo = tema.acentoPrimario,
            colorTexto = Color.White,
            colorBorde = textoPrincipal,
            tamanoTexto = 18,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(top = 4.dp)
        )
    }
}

@Composable
private fun PantallaJuegoInfantil(
    tablero: List<String>,
    turnoActual: String,
    ganador: String?,
    esEmpate: Boolean,
    avisoReinicio: String?,
    lineaGanadora: List<Int>?,
    estaPausado: Boolean,
    iaPensando: Boolean,
    modoJuego: ModoJuego,
    dificultadIA: DificultadIA,
    estiloTablero: EstiloTablero,
    estilo: EstiloFicha,
    tema: TemaInfantil,
    victoriasX: Int,
    victoriasO: Int,
    textoPrincipal: Color,
    textoSecundario: Color,
    onCasillaClick: (Int) -> Unit,
    onTogglePausa: () -> Unit,
    onReiniciarJuego: () -> Unit,
    onIrMenu: () -> Unit
) {
    val textoEstado = when {
        ganador != null -> "¡Ganó el jugador $ganador!"
        esEmpate -> "¡Empate!"
        estaPausado -> "Partida en pausa"
        modoJuego == ModoJuego.CONTRA_IA && turnoActual == "O" && iaPensando -> "Turno de: O (IA...)"
        else -> "Turno de: $turnoActual"
    }

    val colorEstado = when (ganador) {
        "X" -> tema.colorJugadorX
        "O" -> tema.colorJugadorO
        else -> textoPrincipal
    }

    val formaTablero: Shape = when (estiloTablero) {
        EstiloTablero.CLASICO -> RoundedCornerShape(22.dp)
        EstiloTablero.BURBUJAS -> RoundedCornerShape(32.dp)
        EstiloTablero.DULCE -> RoundedCornerShape(28.dp)
    }

    val formaCasilla: Shape = when (estiloTablero) {
        EstiloTablero.CLASICO -> RoundedCornerShape(16.dp)
        EstiloTablero.BURBUJAS -> CircleShape
        EstiloTablero.DULCE -> RoundedCornerShape(24.dp)
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = tema.superficieTarjeta),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(2.dp, tema.bordeCasilla),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (modoJuego == ModoJuego.CONTRA_IA) {
                        "${modoJuego.etiqueta} (${dificultadIA.etiqueta}) • ${estiloTablero.etiqueta}"
                    } else {
                        "${modoJuego.etiqueta} • ${estiloTablero.etiqueta}"
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = textoSecundario
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Jugador X (${estilo.fichaX})",
                            color = tema.colorJugadorX,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = victoriasX.toString(),
                            color = textoPrincipal,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 24.sp
                        )
                    }
                    Text(
                        text = "VS",
                        color = tema.acentoPrimario,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Jugador O (${estilo.fichaO})",
                            color = tema.colorJugadorO,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = victoriasO.toString(),
                            color = textoPrincipal,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 24.sp
                        )
                    }
                }
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = tema.acentoSecundario.copy(alpha = 0.55f)),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(2.dp, textoPrincipal)
            ) {
                Text(
                    text = textoEstado,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = colorEstado,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                )
            }

            if (avisoReinicio != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = textoPrincipal),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = avisoReinicio,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = tema.superficieTarjeta),
            shape = formaTablero,
            border = BorderStroke(2.5.dp, tema.bordeCasilla),
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (fila in 0..2) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            for (col in 0..2) {
                                val indice = fila * 3 + col
                                val marcaLogica = tablero[indice]
                                val esGanadora = lineaGanadora?.contains(indice) == true

                                val interactionSource = remember { MutableInteractionSource() }
                                val presionada by interactionSource.collectIsPressedAsState()

                                val habilitada = !estaPausado &&
                                        ganador == null &&
                                        !esEmpate &&
                                        marcaLogica.isEmpty() &&
                                        !(modoJuego == ModoJuego.CONTRA_IA && turnoActual == "O")

                                val escalaCasilla by animateFloatAsState(
                                    targetValue = when {
                                        esGanadora -> 1.04f
                                        habilitada && presionada -> 0.88f
                                        else -> 1f
                                    },
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessMediumLow
                                    ),
                                    label = "escalaCasilla"
                                )

                                val fondoCasilla by animateColorAsState(
                                    targetValue = when {
                                        esGanadora -> tema.resaltadoGanador
                                        estiloTablero == EstiloTablero.DULCE && (indice % 2 == 0) -> tema.acentoSecundario.copy(alpha = 0.35f)
                                        else -> tema.casillaVacia
                                    },
                                    label = "fondoCasilla"
                                )

                                val simboloMostrado = when {
                                    marcaLogica == "X" -> estilo.fichaX
                                    marcaLogica == "O" -> estilo.fichaO
                                    else -> ""
                                }

                                val colorSimbolo = when {
                                    marcaLogica == "X" -> tema.colorJugadorX
                                    marcaLogica == "O" -> tema.colorJugadorO
                                    else -> textoPrincipal
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .scale(escalaCasilla)
                                        .clip(formaCasilla)
                                        .background(fondoCasilla)
                                        .border(
                                            BorderStroke(
                                                width = if (esGanadora) 3.dp else 2.dp,
                                                color = if (esGanadora) textoPrincipal else tema.bordeCasilla
                                            ),
                                            shape = formaCasilla
                                        )
                                        .clickable(
                                            enabled = habilitada,
                                            interactionSource = interactionSource,
                                            indication = null
                                        ) {
                                            onCasillaClick(indice)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = simboloMostrado,
                                        fontSize = 42.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = colorSimbolo
                                    )
                                }
                            }
                        }
                    }
                }

                if (estaPausado) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xD90F172A)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.padding(20.dp)
                        ) {
                            Text(
                                text = "⏸",
                                fontSize = 72.sp,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "Juego en pausa",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            BotonAnimado(
                                texto = "Reanudar",
                                onClick = onTogglePausa,
                                relleno = true,
                                colorFondo = tema.acentoPrimario,
                                colorTexto = Color.White,
                                colorBorde = Color.White,
                                tamanoTexto = 16,
                                modifier = Modifier.height(50.dp)
                            )
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BotonAnimado(
                    texto = if (estaPausado) "Pausado" else "Pausar",
                    onClick = onTogglePausa,
                    enabled = !estaPausado && ganador == null && !esEmpate,
                    relleno = false,
                    colorFondo = tema.superficieTarjeta,
                    colorTexto = textoPrincipal,
                    colorBorde = textoPrincipal,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                )

                BotonAnimado(
                    texto = "Menú",
                    onClick = onIrMenu,
                    relleno = false,
                    colorFondo = tema.superficieTarjeta,
                    colorTexto = textoPrincipal,
                    colorBorde = textoPrincipal,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                )
            }

            BotonAnimado(
                texto = "Reiniciar Juego",
                onClick = onReiniciarJuego,
                relleno = true,
                colorFondo = tema.acentoPrimario,
                colorTexto = Color.White,
                colorBorde = textoPrincipal,
                tamanoTexto = 16,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            )
        }
    }
}

private fun elegirMovimientoIA(tablero: List<String>, dificultad: DificultadIA): Int? {
    val libres = tablero.indices.filter { tablero[it].isEmpty() }
    if (libres.isEmpty()) return null

    if (dificultad == DificultadIA.FACIL) {
        return libres[Random.nextInt(libres.size)]
    }

    fun buscarJugadaGanadora(ficha: String): Int? {
        for (linea in LINEAS_GANADORAS) {
            val fichas = linea.map { tablero[it] }
            if (fichas.count { it == ficha } == 2 && fichas.count { it.isEmpty() } == 1) {
                return linea[fichas.indexOfFirst { it.isEmpty() }]
            }
        }
        return null
    }

    buscarJugadaGanadora("O")?.let { return it }
    buscarJugadaGanadora("X")?.let { return it }

    if (dificultad == DificultadIA.DIFICIL) {
        val jugadasBifurcacion = libres.filter { idx ->
            val simulado = tablero.toMutableList().apply { this[idx] = "O" }
            val lineasConDosO = LINEAS_GANADORAS.count { linea ->
                val fichas = linea.map { simulado[it] }
                fichas.count { it == "O" } == 2 && fichas.count { it.isEmpty() } == 1
            }
            lineasConDosO >= 2
        }
        if (jugadasBifurcacion.isNotEmpty()) {
            return jugadasBifurcacion.first()
        }

        val esquinasLibres = listOf(0, 2, 6, 8).filter { tablero[it].isEmpty() }
        if (esquinasLibres.isNotEmpty() && tablero[4] == "X") {
            return esquinasLibres[Random.nextInt(esquinasLibres.size)]
        }
    }

    if (tablero[4].isEmpty()) return 4

    val esquinasLibres = listOf(0, 2, 6, 8).filter { tablero[it].isEmpty() }
    if (esquinasLibres.isNotEmpty()) {
        return esquinasLibres[Random.nextInt(esquinasLibres.size)]
    }

    return libres[Random.nextInt(libres.size)]
}