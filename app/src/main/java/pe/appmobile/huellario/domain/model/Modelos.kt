package pe.appmobile.huellario.domain.model

enum class Tamano { PEQUENO, MEDIANO, GRANDE }

enum class Epoca { SECA, LLUVIOSA }

data class Especie(
    val id: String,
    val nombreComun: String,
    val senderoId: String,
    val tamano: Tamano,
    val colorDominante: String,
    val donde: String,
    val conducta: String,
    val epocasDisponibles: Set<Epoca> = setOf(Epoca.SECA, Epoca.LLUVIOSA),
)

data class DescripcionNino(
    val tamano: Tamano? = null,
    val colorDominante: String? = null,
    val donde: String? = null,
    val conducta: String? = null,
)

data class RegistroHuellario(
    val especieId: String,
    val senderoId: String,
    val fecha: Long,
    val confirmado: Boolean,
)
