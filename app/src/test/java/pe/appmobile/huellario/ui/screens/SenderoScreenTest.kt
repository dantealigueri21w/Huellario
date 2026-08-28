package pe.appmobile.huellario.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import pe.appmobile.huellario.data.repository.OpcionesDeRasgos
import pe.appmobile.huellario.domain.model.Especie
import pe.appmobile.huellario.domain.model.GrupoBiologico
import pe.appmobile.huellario.domain.model.Rasgo
import pe.appmobile.huellario.domain.model.Tamano
import pe.appmobile.huellario.ui.theme.HuellarioTheme
import pe.appmobile.huellario.ui.viewmodel.ResultadoIdentificacion
import pe.appmobile.huellario.ui.viewmodel.SenderoUiState

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SenderoScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val vicuna = Especie(
        id = "vicuna", nombreComun = "Vicuña", nombreCientifico = "Vicugna vicugna", senderoId = "puna_alta",
        tamano = Tamano.MEDIANO, colorDominante = "Canela claro, vientre blanco",
        donde = "pastizales abiertos", conducta = "pastando en manadas", grupo = GrupoBiologico.MAMIFERO,
    )
    private val opciones = OpcionesDeRasgos(
        colores = listOf("Canela claro, vientre blanco", "Negro con collar y alas blancas"),
        dondes = listOf("pastizales abiertos", "cerca de acantilados"),
        conductas = listOf("pastando en manadas", "planeando muy alto"),
    )

    @Test
    fun `la pantalla de sendero no revienta con datos reales`() {
        compose.setContent {
            HuellarioTheme {
                SenderoScreen(
                    uiState = SenderoUiState(especieObjetivo = vicuna, opciones = opciones, cargando = false),
                    onElegirTamano = {}, onElegirColor = {}, onElegirDonde = {}, onElegirConducta = {},
                    onElegirCandidato = {}, onCerrarFallo = {}, onContinuar = {},
                )
            }
        }
    }

    @Test
    fun `el estado inicial no muestra candidatos hasta que el nino describe algo`() {
        compose.setContent {
            HuellarioTheme {
                SenderoScreen(
                    uiState = SenderoUiState(especieObjetivo = vicuna, opciones = opciones, cargando = false),
                    onElegirTamano = {}, onElegirColor = {}, onElegirDonde = {}, onElegirConducta = {},
                    onElegirCandidato = {}, onCerrarFallo = {}, onContinuar = {},
                )
            }
        }
        // sin candidatos = emptyList() (estado neutro), el titulo de la lista no se muestra
        compose.onNodeWithText("¿Cuál de estas especies viste?").assertDoesNotExist()
    }

    @Test
    fun `elegir un tamano dispara el callback con el valor correcto`() {
        var tamanoElegido: Tamano? = null
        compose.setContent {
            HuellarioTheme {
                SenderoScreen(
                    uiState = SenderoUiState(especieObjetivo = vicuna, opciones = opciones, cargando = false),
                    onElegirTamano = { tamanoElegido = it }, onElegirColor = {}, onElegirDonde = {}, onElegirConducta = {},
                    onElegirCandidato = {}, onCerrarFallo = {}, onContinuar = {},
                )
            }
        }
        compose.onNodeWithContentDescription("Mediano").performClick()
        assertEquals(Tamano.MEDIANO, tamanoElegido)
    }

    @Test
    fun `tocar un candidato mostrado dispara el callback con esa especie`() {
        var especieElegida: Especie? = null
        compose.setContent {
            HuellarioTheme {
                SenderoScreen(
                    uiState = SenderoUiState(
                        especieObjetivo = vicuna, opciones = opciones, cargando = false,
                        candidatos = listOf(vicuna),
                    ),
                    onElegirTamano = {}, onElegirColor = {}, onElegirDonde = {}, onElegirConducta = {},
                    onElegirCandidato = { especieElegida = it }, onCerrarFallo = {}, onContinuar = {},
                )
            }
        }
        compose.onNodeWithContentDescription("Elegir Vicuña como la especie observada").performScrollTo().performClick()
        assertEquals(vicuna, especieElegida)
    }

    @Test
    fun `deseleccionar un tamano ya elegido lo vuelve a null`() {
        var tamanoElegido: Tamano? = Tamano.MEDIANO
        compose.setContent {
            HuellarioTheme {
                SenderoScreen(
                    uiState = SenderoUiState(
                        especieObjetivo = vicuna, opciones = opciones, cargando = false,
                        descripcion = pe.appmobile.huellario.domain.model.DescripcionNino(tamano = Tamano.MEDIANO),
                    ),
                    onElegirTamano = { tamanoElegido = it }, onElegirColor = {}, onElegirDonde = {}, onElegirConducta = {},
                    onElegirCandidato = {}, onCerrarFallo = {}, onContinuar = {},
                )
            }
        }
        compose.onNodeWithContentDescription("Mediano").performClick()
        assertNull(tamanoElegido)
    }

    @Test
    fun `un fallo por tamano muestra la explicacion especifica del tamano, no un mensaje generico`() {
        compose.setContent {
            HuellarioTheme {
                SenderoScreen(
                    uiState = SenderoUiState(
                        especieObjetivo = vicuna, opciones = opciones, cargando = false,
                        resultado = ResultadoIdentificacion.Fallo(Rasgo.TAMANO),
                    ),
                    onElegirTamano = {}, onElegirColor = {}, onElegirDonde = {}, onElegirConducta = {},
                    onElegirCandidato = {}, onCerrarFallo = {}, onContinuar = {},
                )
            }
        }
        compose.onNodeWithText("Wayra menea la cabeza: el tamaño que describiste no coincide con lo que dejó este rastro.").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `tocar volver a describir tras un fallo dispara el callback de cerrar fallo`() {
        var cerrado = false
        compose.setContent {
            HuellarioTheme {
                SenderoScreen(
                    uiState = SenderoUiState(
                        especieObjetivo = vicuna, opciones = opciones, cargando = false,
                        resultado = ResultadoIdentificacion.Fallo(null),
                    ),
                    onElegirTamano = {}, onElegirColor = {}, onElegirDonde = {}, onElegirConducta = {},
                    onElegirCandidato = {}, onCerrarFallo = { cerrado = true }, onContinuar = {},
                )
            }
        }
        compose.onNodeWithText("Volver a describir").performScrollTo().performClick()
        assertEquals(true, cerrado)
    }

    @Test
    fun `un acierto muestra el nombre real y el dato de la especie, no la huella generica`() {
        compose.setContent {
            HuellarioTheme {
                SenderoScreen(
                    uiState = SenderoUiState(
                        especieObjetivo = vicuna, opciones = opciones, cargando = false,
                        resultado = ResultadoIdentificacion.Acierto(vicuna),
                    ),
                    onElegirTamano = {}, onElegirColor = {}, onElegirDonde = {}, onElegirConducta = {},
                    onElegirCandidato = {}, onCerrarFallo = {}, onContinuar = {},
                )
            }
        }
        compose.onNodeWithText("¡Era Vicuña!").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Vicugna vicugna").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `tocar seguir explorando tras un acierto dispara el callback de continuar`() {
        var continuo = false
        compose.setContent {
            HuellarioTheme {
                SenderoScreen(
                    uiState = SenderoUiState(
                        especieObjetivo = vicuna, opciones = opciones, cargando = false,
                        resultado = ResultadoIdentificacion.Acierto(vicuna),
                    ),
                    onElegirTamano = {}, onElegirColor = {}, onElegirDonde = {}, onElegirConducta = {},
                    onElegirCandidato = {}, onCerrarFallo = {}, onContinuar = { continuo = true },
                )
            }
        }
        compose.onNodeWithText("Seguir explorando").performScrollTo().performClick()
        assertEquals(true, continuo)
    }
}
