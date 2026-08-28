package pe.appmobile.huellario.ui.art

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke

private val VerdeBosque = Color(0xFF2D5F4C)
private val MoradoFlor = Color(0xFF8B5FA3)
private val VerdeNegro = Color(0xFF1F3B32)
private val NaranjaAtardecer = Color(0xFFE8935C)
private val Neblina = Color(0xFFF2F7F0)

/**
 * Fondo del sendero activo, 5 capas por hábitat (arte/52-HUELLARIO-ESPECIFICACION-CANVAS.md,
 * sección 3): cielo, silueta de vegetación, suelo, elemento central del hábitat, luz ambiental.
 * Comparten el mismo tratamiento de luz de media mañana para que los 8 se sientan del mismo mundo.
 */
@Composable
fun FondoSendero(senderoId: String, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        when (senderoId) {
            "bosque_niebla" -> fondoBosqueNiebla()
            "puna_alta" -> fondoPunaAlta()
            "valle_verde" -> fondoValleVerde()
            "costa_rocosa" -> fondoCostaRocosa()
            "humedal" -> fondoHumedal()
            "bosque_seco" -> fondoBosqueSeco()
            "quebrada" -> fondoQuebrada()
            "paramo_alto" -> fondoParamoAlto()
            else -> fondoBosqueNiebla()
        }
        dibujarLuzAmbiental()
    }
}

private fun DrawScope.dibujarCielo(colores: List<Color>) {
    drawRect(brush = Brush.verticalGradient(colores))
}

private fun DrawScope.dibujarSuelo(colorAlto: Color, colorBajo: Color) {
    val camino = Path().apply {
        moveTo(0f, size.height * 0.78f)
        cubicTo(
            size.width * 0.3f, size.height * 0.7f,
            size.width * 0.6f, size.height * 0.86f,
            size.width, size.height * 0.76f,
        )
        lineTo(size.width, size.height)
        lineTo(0f, size.height)
        close()
    }
    drawPath(camino, brush = Brush.verticalGradient(listOf(colorAlto, colorBajo)))
}

private fun DrawScope.dibujarLuzAmbiental() {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(NaranjaAtardecer.copy(alpha = 0.22f), Color.Transparent),
            center = Offset(size.width * 0.88f, size.height * 0.08f),
            radius = size.width * 0.4f,
        ),
        radius = size.width * 0.4f,
        center = Offset(size.width * 0.88f, size.height * 0.08f),
    )
}

private fun DrawScope.dibujarSiluetaFondo(color: Color) {
    val silueta = Path().apply {
        moveTo(0f, size.height * 0.62f)
        cubicTo(
            size.width * 0.2f, size.height * 0.5f,
            size.width * 0.35f, size.height * 0.58f,
            size.width * 0.5f, size.height * 0.5f,
        )
        cubicTo(
            size.width * 0.7f, size.height * 0.4f,
            size.width * 0.85f, size.height * 0.55f,
            size.width, size.height * 0.46f,
        )
        lineTo(size.width, size.height * 0.8f)
        lineTo(0f, size.height * 0.8f)
        close()
    }
    drawPath(silueta, color = color.copy(alpha = 0.18f))
}

private fun DrawScope.fondoBosqueNiebla() {
    dibujarCielo(listOf(VerdeBosque.copy(alpha = 0.55f), Neblina))
    dibujarSiluetaFondo(VerdeNegro)
    dibujarSuelo(VerdeBosque.copy(alpha = 0.5f), VerdeNegro.copy(alpha = 0.35f))
    val cx = size.width * 0.5f
    val base = size.height * 0.72f
    val tallo = Path().apply {
        moveTo(cx, base)
        cubicTo(cx - 10, base - 60, cx + 6, base - 110, cx - 4, base - 170)
    }
    drawPath(tallo, color = VerdeNegro, style = Stroke(width = 10f))
    for (i in 0 until 6) {
        val t = i / 6f
        val hx = cx - 4 - 20 * t
        val hy = base - 40 - t * 130
        val hoja = Path().apply {
            moveTo(hx, hy)
            quadraticTo(hx - 30 - t * 10, hy - 10, hx - 46, hy + 10)
            quadraticTo(hx - 20, hy + 16, hx, hy)
        }
        drawPath(hoja, color = VerdeBosque.copy(alpha = 0.85f))
    }
    listOf(0.3f to 0.3f, 0.62f to 0.42f, 0.45f to 0.55f).forEach { (px, py) ->
        drawCircle(Neblina.copy(alpha = 0.5f), radius = size.width * 0.015f, center = Offset(size.width * px, size.height * py))
    }
}

private fun DrawScope.fondoPunaAlta() {
    dibujarCielo(listOf(Color(0xFFAEC6D8), Color(0xFFE4D9A8)))
    dibujarSiluetaFondo(MoradoFlor)
    dibujarSuelo(Color(0xFFC9B27C), Color(0xFF9A8156))
    val roca = Path().apply {
        moveTo(size.width * 0.15f, size.height * 0.76f)
        lineTo(size.width * 0.32f, size.height * 0.5f)
        lineTo(size.width * 0.46f, size.height * 0.62f)
        lineTo(size.width * 0.6f, size.height * 0.38f)
        lineTo(size.width * 0.78f, size.height * 0.76f)
        close()
    }
    drawPath(roca, brush = Brush.linearGradient(listOf(MoradoFlor, VerdeNegro.copy(alpha = 0.8f))))
    val nieve = Path().apply {
        moveTo(size.width * 0.6f, size.height * 0.38f)
        lineTo(size.width * 0.66f, size.height * 0.48f)
        lineTo(size.width * 0.54f, size.height * 0.48f)
        close()
    }
    drawPath(nieve, color = Neblina)
}

private fun DrawScope.fondoValleVerde() {
    dibujarCielo(listOf(Color(0xFFCFE7C0), Color(0xFFE8DDA0)))
    dibujarSiluetaFondo(VerdeBosque)
    dibujarSuelo(Color(0xFFB8CC7A), Color(0xFF8FA054))
    for (i in 0 until 4) {
        val y = size.height * (0.8f + i * 0.04f)
        val surco = Path().apply {
            moveTo(0f, y)
            cubicTo(size.width * 0.3f, y - 10, size.width * 0.6f, y + 10, size.width, y)
        }
        drawPath(surco, color = Color(0xFF8FA054), style = Stroke(width = 3f))
    }
    val troncoX = size.width * 0.7f
    val base = size.height * 0.78f
    drawRect(color = Color(0xFF453729), topLeft = Offset(troncoX - 5f, base - 40f), size = Size(10f, 40f))
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFF6FA85C), VerdeBosque), center = Offset(troncoX, base - 60f), radius = 40f),
        radius = 38f,
        center = Offset(troncoX, base - 60f),
    )
}

private fun DrawScope.fondoCostaRocosa() {
    dibujarCielo(listOf(Color(0xFFAFC2CE), Neblina))
    dibujarSiluetaFondo(VerdeNegro)
    dibujarSuelo(Color(0xFF8C9AA0), VerdeNegro.copy(alpha = 0.5f))
    val roca = Path().apply {
        moveTo(size.width * 0.2f, size.height * 0.8f)
        cubicTo(size.width * 0.25f, size.height * 0.6f, size.width * 0.45f, size.height * 0.58f, size.width * 0.5f, size.height * 0.7f)
        cubicTo(size.width * 0.6f, size.height * 0.62f, size.width * 0.72f, size.height * 0.68f, size.width * 0.7f, size.height * 0.8f)
        close()
    }
    drawPath(roca, color = VerdeNegro)
    val espuma = Path().apply {
        moveTo(size.width * 0.1f, size.height * 0.72f)
        cubicTo(size.width * 0.25f, size.height * 0.66f, size.width * 0.35f, size.height * 0.78f, size.width * 0.5f, size.height * 0.7f)
        cubicTo(size.width * 0.65f, size.height * 0.62f, size.width * 0.8f, size.height * 0.76f, size.width * 0.95f, size.height * 0.68f)
    }
    drawPath(espuma, color = Neblina.copy(alpha = 0.7f), style = Stroke(width = 8f))
}

private fun DrawScope.fondoHumedal() {
    dibujarCielo(listOf(Color(0xFFBFE0D6), Color(0xFFDCE4E0)))
    dibujarSiluetaFondo(VerdeBosque)
    dibujarSuelo(Color(0xFF8FBFAE), Color(0xFF4E7D6C).copy(alpha = 0.6f))
    val baseY = size.height * 0.78f
    for (i in 0 until 5) {
        val x = size.width * (0.35f + i * 0.08f)
        val tallo = Path().apply {
            moveTo(x, baseY)
            cubicTo(x - 4, baseY - 40, x + 6, baseY - 80, x, baseY - 120)
        }
        drawPath(tallo, color = VerdeBosque, style = Stroke(width = 6f))
        drawPath(tallo, color = VerdeBosque.copy(alpha = 0.22f), style = Stroke(width = 6f))
    }
}

private fun DrawScope.fondoBosqueSeco() {
    dibujarCielo(listOf(Color(0xFFE3C68C), Color(0xFFF3E7D0)))
    dibujarSiluetaFondo(Color(0xFF8A6A3D))
    dibujarSuelo(Color(0xFFD8B87E), Color(0xFFAE8A52))
    for (i in 0 until 4) {
        val x = size.width * (0.2f + i * 0.22f)
        val y = size.height * 0.82f
        drawLine(Color(0xFFAE8A52), Offset(x - 20, y), Offset(x + 24, y - 4), strokeWidth = 2f, alpha = 0.5f)
    }
    val cx = size.width * 0.55f
    val base = size.height * 0.76f
    val arbusto = Path().apply {
        moveTo(cx, base)
        lineTo(cx, base - 40)
        lineTo(cx - 20, base - 56)
        moveTo(cx, base - 40)
        lineTo(cx + 22, base - 50)
        moveTo(cx, base - 20)
        lineTo(cx - 18, base - 32)
        moveTo(cx, base - 20)
        lineTo(cx + 18, base - 34)
    }
    drawPath(arbusto, color = Color(0xFF453729), style = Stroke(width = 4f))
}

private fun DrawScope.fondoQuebrada() {
    dibujarCielo(listOf(Color(0xFFC9B7D6), Color(0xFFCBC7C2)))
    dibujarSiluetaFondo(MoradoFlor)
    dibujarSuelo(Color(0xFFB0A6AE), Color(0xFF7C7079))
    val pared = Path().apply {
        moveTo(size.width * 0.1f, size.height * 0.8f)
        cubicTo(size.width * 0.18f, size.height * 0.5f, size.width * 0.4f, size.height * 0.46f, size.width * 0.55f, size.height * 0.58f)
        cubicTo(size.width * 0.72f, size.height * 0.44f, size.width * 0.85f, size.height * 0.6f, size.width * 0.9f, size.height * 0.8f)
        close()
    }
    drawPath(pared, color = VerdeNegro.copy(alpha = 0.7f))
    val cx = size.width * 0.5f
    val cy = size.height * 0.66f
    for (ang in listOf(-40, -20, 0, 20, 40)) {
        val rad = Math.toRadians(ang.toDouble())
        val ex = cx + (kotlin.math.sin(rad) * 30).toFloat()
        val ey = cy - (kotlin.math.cos(rad) * 30).toFloat()
        drawLine(MoradoFlor, Offset(cx, cy), Offset(ex, ey), strokeWidth = 10f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
    }
    drawCircle(NaranjaAtardecer, radius = 8f, center = Offset(cx, cy))
}

private fun DrawScope.fondoParamoAlto() {
    dibujarCielo(listOf(Color(0xFFC6CBCE), Color(0xFFE6C97A)))
    dibujarSiluetaFondo(VerdeNegro)
    dibujarSuelo(Color(0xFFD8B95F), Color(0xFFB08F3E))
    for (i in 0 until 8) {
        val x = size.width * (0.15f + i * 0.09f)
        val base = size.height * 0.8f
        val pasto = Path().apply {
            moveTo(x, base)
            cubicTo(x - 4, base - 30, x + 6, base - 50, x + (if (i % 2 == 0) -8f else 8f), base - 80)
        }
        drawPath(pasto, color = NaranjaAtardecer.copy(alpha = 0.7f + 0.03f * i), style = Stroke(width = 4f))
    }
    drawOval(
        color = Neblina.copy(alpha = 0.4f),
        topLeft = Offset(0f, size.height * 0.72f),
        size = Size(size.width, size.height * 0.1f),
    )
}
