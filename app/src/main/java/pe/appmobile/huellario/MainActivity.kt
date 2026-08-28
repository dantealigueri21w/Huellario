package pe.appmobile.huellario

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import pe.appmobile.huellario.ui.navigation.NavGraph
import pe.appmobile.huellario.ui.theme.HuellarioTheme

/**
 * El primer-lanzamiento se decide de forma asíncrona (LaunchedEffect), nunca con runBlocking en
 * onCreate: bloquear el hilo principal esperando a Room (que además puede tener que crear el
 * archivo de la base de datos la primera vez) es la causa clásica de ANR al arrancar en frío.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as HuellarioApplication
        setContent {
            HuellarioTheme {
                var esPrimerLanzamiento by remember { mutableStateOf<Boolean?>(null) }
                LaunchedEffect(Unit) {
                    // No siembra la base de datos aquí -- HomeViewModel.init ya lo hace la
                    // primera vez que se entra al Home. Antes de esa siembra, la lista de
                    // senderos está vacía de verdad, así que .isEmpty() basta para decidir.
                    esPrimerLanzamiento = app.repository.obtenerSenderosConProgreso().isEmpty()
                }
                esPrimerLanzamiento?.let { primero ->
                    NavGraph(repository = app.repository, esPrimerLanzamiento = primero)
                }
            }
        }
    }
}
