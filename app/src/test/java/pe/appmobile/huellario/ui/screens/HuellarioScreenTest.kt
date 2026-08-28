package pe.appmobile.huellario.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import pe.appmobile.huellario.data.repository.EntradaHuellario
import pe.appmobile.huellario.data.repository.EstadisticasHuellario
import pe.appmobile.huellario.domain.model.Especie
import pe.appmobile.huellario.domain.model.GrupoBiologico
import pe.appmobile.huellario.domain.model.Tamano
import pe.appmobile.huellario.ui.theme.HuellarioTheme
import pe.appmobile.huellario.ui.viewmodel.HuellarioUiState

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class HuellarioScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val vicuna = Especie(
        id = "vicuna", nombreComun = "Vicuña", nombreCientifico = "Vicugna vicugna", senderoId = "puna_alta",
        tamano = Tamano.MEDIANO, colorDominante = "canela", donde = "pastizal", conducta = "pastando",
        grupo = GrupoBiologico.MAMIFERO,
    )

    @Test
    fun `el huellario vacio muestra el mensaje de invitacion, no una lista vacia sin explicar`() {
        compose.setContent {
            HuellarioTheme {
                HuellarioScreen(
                    uiState = HuellarioUiState(entradas = emptyList(), cargando = false),
                    onVolver = {},
                )
            }
        }
        compose.onNodeWithText("Todavía no registraste ninguna especie. Sal a un sendero y encuentra tu primer rastro.").assertIsDisplayed()
    }

    @Test
    fun `una entrada real muestra el nombre de la especie y del sendero`() {
        compose.setContent {
            HuellarioTheme {
                HuellarioScreen(
                    uiState = HuellarioUiState(
                        entradas = listOf(EntradaHuellario(vicuna, "La Puna Alta", 1000L)),
                        estadisticas = EstadisticasHuellario("vicuna", "puna_alta", 1),
                        cargando = false,
                    ),
                    onVolver = {},
                )
            }
        }
        compose.onNodeWithText("Vicuña").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("La Puna Alta").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `tocar volver dispara el callback`() {
        var volvio = false
        compose.setContent {
            HuellarioTheme {
                HuellarioScreen(
                    uiState = HuellarioUiState(entradas = emptyList(), cargando = false),
                    onVolver = { volvio = true },
                )
            }
        }
        compose.onNodeWithContentDescription("Volver al mapa").performClick()
        assertEquals(true, volvio)
    }
}
