package pe.appmobile.huellario.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import pe.appmobile.huellario.data.entity.SenderoEntity
import pe.appmobile.huellario.data.repository.SenderoConProgreso
import pe.appmobile.huellario.ui.theme.HuellarioTheme
import pe.appmobile.huellario.ui.viewmodel.HomeUiState

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class HomeScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val senderoDePrueba = SenderoConProgreso(
        sendero = SenderoEntity("bosque_niebla", "El Bosque de Niebla", "Bosque nuboso", orden = 1),
        especiesRegistradas = 2,
        totalEspecies = 5,
    )

    @Test
    fun `la pantalla de inicio no revienta con datos reales`() {
        compose.setContent {
            HuellarioTheme {
                HomeScreen(
                    uiState = HomeUiState(senderos = listOf(senderoDePrueba), totalEspeciesRegistradas = 2, cargando = false),
                    onSenderoClick = {}, onHuellarioClick = {}, onPerfilClick = {},
                )
            }
        }
    }

    @Test
    fun `tocar un marcador de sendero dispara la navegacion con su id`() {
        var idTocado: String? = null
        compose.setContent {
            HuellarioTheme {
                HomeScreen(
                    uiState = HomeUiState(senderos = listOf(senderoDePrueba), totalEspeciesRegistradas = 2, cargando = false),
                    onSenderoClick = { idTocado = it }, onHuellarioClick = {}, onPerfilClick = {},
                )
            }
        }
        compose.onNodeWithContentDescription("El Bosque de Niebla, 2 de 5 especies").performClick()
        assertEquals("bosque_niebla", idTocado)
    }

    @Test
    fun `un sendero completo se marca en su descripcion, no solo por color`() {
        val senderoCompleto = senderoDePrueba.copy(especiesRegistradas = 5)
        compose.setContent {
            HuellarioTheme {
                HomeScreen(
                    uiState = HomeUiState(senderos = listOf(senderoCompleto), totalEspeciesRegistradas = 5, cargando = false),
                    onSenderoClick = {}, onHuellarioClick = {}, onPerfilClick = {},
                )
            }
        }
        compose.onNodeWithContentDescription("El Bosque de Niebla, 5 de 5 especies, sendero completo").assertIsDisplayed()
    }

    @Test
    fun `tocar a Wayra muestra la ayuda pedida`() {
        compose.setContent {
            HuellarioTheme {
                HomeScreen(
                    uiState = HomeUiState(senderos = listOf(senderoDePrueba), totalEspeciesRegistradas = 2, cargando = false),
                    onSenderoClick = {}, onHuellarioClick = {}, onPerfilClick = {},
                )
            }
        }
        compose.onNodeWithContentDescription("Wayra, tu guía").performClick()
        compose.onNodeWithText("Toca un sendero del mapa para explorarlo. Todos están abiertos: empieza por el que quieras.").assertIsDisplayed()
    }
}
