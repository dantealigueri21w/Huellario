package pe.appmobile.huellario.data.seed

import pe.appmobile.huellario.data.entity.EspecieEntity
import pe.appmobile.huellario.data.entity.InsigniaEntity
import pe.appmobile.huellario.data.entity.SenderoEntity

object SeedData {

    val senderos = listOf(
        SenderoEntity("bosque_niebla", "El Bosque de Niebla", "Bosque nuboso", 1),
        SenderoEntity("puna_alta", "La Puna Alta", "Puna / altiplano", 2),
        SenderoEntity("valle_verde", "El Valle Verde", "Valle interandino", 3),
        SenderoEntity("costa_rocosa", "La Costa Rocosa", "Litoral", 4),
        SenderoEntity("humedal", "El Humedal", "Humedal costero", 5),
        SenderoEntity("bosque_seco", "El Bosque Seco", "Bosque seco ecuatorial", 6),
        SenderoEntity("quebrada", "La Quebrada", "Quebrada interandina", 7),
        SenderoEntity("paramo_alto", "El Páramo Alto", "Páramo", 8),
    )

    private const val TODO_EL_ANO = "SECA,LLUVIOSA"

    val especies = listOf(
        // 1. El Bosque de Niebla
        EspecieEntity("gallito_rocas", "Gallito de las rocas", "Rupicola peruvianus", "bosque_niebla", "MEDIANO", "Naranja-rojo intenso, cresta en abanico", "ramas bajas de quebradas húmedas", "posado, ave nacional del Perú", TODO_EL_ANO, "AVE"),
        EspecieEntity("tangara_siete_colores", "Tangara de siete colores", "Tangara chilensis", "bosque_niebla", "PEQUENO", "Multicolor: azul, verde, negro, naranja", "ramas altas", "salta buscando frutos", TODO_EL_ANO, "AVE"),
        EspecieEntity("quetzal_cabeza_dorada", "Quetzal de cabeza dorada", "Pharomachrus auriceps", "bosque_niebla", "GRANDE", "Verde iridiscente, pecho amarillo", "dosel del bosque", "posado quieto", TODO_EL_ANO, "AVE"),
        EspecieEntity("rana_cusco", "Rana de Cusco", "Telmatobius ventriflavum", "bosque_niebla", "PEQUENO", "Dorso oscuro, vientre amarillo", "quebradas de agua fría, entre piedras húmedas", "quieta junto al agua", TODO_EL_ANO, "ANFIBIO_REPTIL"),
        EspecieEntity("orquidea_masdevallia", "Orquídea Masdevallia", "Masdevallia sp.", "bosque_niebla", "PEQUENO", "Morado o rojo intenso", "troncos cubiertos de musgo", "crece pegada al tronco", TODO_EL_ANO, "PLANTA"),

        // 2. La Puna Alta
        EspecieEntity("vicuna", "Vicuña", "Vicugna vicugna", "puna_alta", "MEDIANO", "Canela claro, vientre blanco", "pastizales abiertos", "pastando en manadas", TODO_EL_ANO, "MAMIFERO"),
        EspecieEntity("condor_andino", "Cóndor andino", "Vultur gryphus", "puna_alta", "GRANDE", "Negro con collar y alas blancas", "cerca de acantilados", "planeando muy alto", TODO_EL_ANO, "AVE"),
        EspecieEntity("perdiz_puna", "Perdiz de puna", "Nothoprocta ornata", "puna_alta", "PEQUENO", "Pardo moteado", "pastos bajos", "corre, casi no vuela", TODO_EL_ANO, "AVE"),
        EspecieEntity("vizcacha", "Vizcacha", "Lagidium peruanum", "puna_alta", "MEDIANO", "Gris pardo", "sobre rocas", "asoleándose en grupos", TODO_EL_ANO, "MAMIFERO"),
        EspecieEntity("picaflor_puna", "Picaflor de la puna", "Oreotrochilus sp.", "puna_alta", "PEQUENO", "Verde, pecho blanco", "entre flores de altura", "vuelo rápido y directo", TODO_EL_ANO, "AVE"),

        // 3. El Valle Verde
        EspecieEntity("chihuaco", "Chihuaco (zorzal chiguanco)", "Turdus chiguanco", "valle_verde", "MEDIANO", "Gris-oliva pardo, pico y patas amarillas", "suelo de jardines y chacras", "salta buscando comida", TODO_EL_ANO, "AVE"),
        EspecieEntity("cotorra_andina", "Cotorra andina", "Psittacara sp.", "valle_verde", "MEDIANO", "Verde uniforme", "entre árboles", "vuela en bandadas ruidosas", TODO_EL_ANO, "AVE"),
        EspecieEntity("colibri_gigante", "Colibrí gigante", "Patagona gigas", "valle_verde", "PEQUENO", "Pardo, vientre moteado", "entre flores de huerta", "vuelo más lento y planeado", TODO_EL_ANO, "AVE"),
        EspecieEntity("mariposa_andina", "Mariposa andina", "Colias sp. y afines", "valle_verde", "PEQUENO", "Amarillo o blanco con bordes oscuros", "sobre flores de huerta", "revolotea", TODO_EL_ANO, "INSECTO_POLINIZADOR"),
        EspecieEntity("lagartija_andina", "Lagartija andina", "Liolaemus sp.", "valle_verde", "PEQUENO", "Gris o pardo con líneas", "sobre piedras", "inmóvil, asoleándose", TODO_EL_ANO, "ANFIBIO_REPTIL"),

        // 4. La Costa Rocosa
        EspecieEntity("pelicano_peruano", "Pelícano peruano", "Pelecanus thagus", "costa_rocosa", "GRANDE", "Gris pardo, pico muy largo", "sobre las olas", "planea en fila", TODO_EL_ANO, "AVE"),
        EspecieEntity("piquero_peruano", "Piquero peruano", "Sula variegata", "costa_rocosa", "MEDIANO", "Blanco y pardo", "cerca del mar", "se zambulle en picada vertical", TODO_EL_ANO, "AVE"),
        EspecieEntity("gaviota_cocinera", "Gaviota cocinera", "Larus dominicanus", "costa_rocosa", "MEDIANO", "Blanco y gris, alas negras", "la orilla", "camina confiada cerca de la gente", TODO_EL_ANO, "AVE"),
        EspecieEntity("lobo_fino", "Lobo fino", "Arctocephalus australis", "costa_rocosa", "GRANDE", "Pardo oscuro", "rocas costeras", "descansa en grupos", TODO_EL_ANO, "MAMIFERO"),
        EspecieEntity("playero", "Playero", "familia Scolopacidae", "costa_rocosa", "PEQUENO", "Blanco y gris", "la orilla", "corretea rápido siguiendo las olas", TODO_EL_ANO, "AVE"),

        // 5. El Humedal
        EspecieEntity("gaviota_franklin", "Gaviota de Franklin", "Leucophaeus pipixcan", "humedal", "MEDIANO", "Gris claro, cabeza oscura en temporada", "sobre el agua", "migratoria, en bandadas grandes", "LLUVIOSA", "AVE"),
        EspecieEntity("garza_blanca", "Garza blanca", "Ardea alba", "humedal", "GRANDE", "Blanco puro", "aguas bajas", "quieta e inmóvil, cazando", TODO_EL_ANO, "AVE"),
        EspecieEntity("zambullidor", "Zambullidor", "familia Podicipedidae", "humedal", "PEQUENO", "Pardo oscuro", "en el agua", "se sumerge por completo", TODO_EL_ANO, "AVE"),
        EspecieEntity("sapo_humedal", "Sapo de humedal", "Rhinella sp.", "humedal", "PEQUENO", "Pardo verdoso", "entre juncos", "escondido durante el día", TODO_EL_ANO, "ANFIBIO_REPTIL"),
        EspecieEntity("totora", "Totora", "Schoenoplectus californicus", "humedal", "GRANDE", "Verde", "junto al agua", "crece en grupos densos", TODO_EL_ANO, "PLANTA"),

        // 6. El Bosque Seco
        EspecieEntity("cortarrama_peruano", "Cortarrama peruano", "Phytotoma raimondii", "bosque_seco", "PEQUENO", "Pardo, pecho rojizo", "arbustos espinosos", "endémico y escaso", TODO_EL_ANO, "AVE"),
        EspecieEntity("oropendola", "Oropéndola", "Icterus graceannae", "bosque_seco", "MEDIANO", "Amarillo y negro", "árboles altos", "construye nidos colgantes", TODO_EL_ANO, "AVE"),
        EspecieEntity("iguana", "Iguana", "Iguana iguana", "bosque_seco", "GRANDE", "Verde grisáceo", "ramas expuestas al sol", "inmóvil", TODO_EL_ANO, "ANFIBIO_REPTIL"),
        EspecieEntity("falso_tegu", "Falso tegu", "Callopistes flavipunctatus", "bosque_seco", "GRANDE", "Pardo con manchas amarillas", "entre la hojarasca seca", "corre rápido", TODO_EL_ANO, "ANFIBIO_REPTIL"),
        EspecieEntity("estrellita_cola_corta", "Estrellita de cola corta", "Myrmia micrura", "bosque_seco", "PEQUENO", "Verde brillante", "entre flores", "vuelo muy veloz, el colibrí más pequeño de la costa", TODO_EL_ANO, "AVE"),

        // 7. La Quebrada
        EspecieEntity("chuquiragua", "Chuquiragua", "Chuquiraga sp.", "quebrada", "PEQUENO", "Flores anaranjadas", "sobre los 3000 m", "atrae polinizadores", TODO_EL_ANO, "PLANTA"),
        EspecieEntity("puya_raimondi", "Puya de Raimondi", "Puya raimondii", "quebrada", "GRANDE", "Verde, flores blancas", "laderas altas", "florece una sola vez en su vida, tras décadas", TODO_EL_ANO, "PLANTA"),
        EspecieEntity("tarwi_silvestre", "Tarwi silvestre", "Lupinus mutabilis y parientes silvestres", "quebrada", "MEDIANO", "Flores azul-púrpura", "entre otras plantas silvestres", "flores colgantes que atraen insectos", TODO_EL_ANO, "PLANTA"),
        EspecieEntity("abeja_nativa", "Abeja nativa andina", "varias especies", "quebrada", "PEQUENO", "Negra o parda", "de flor en flor", "recolecta polen", TODO_EL_ANO, "INSECTO_POLINIZADOR"),
        EspecieEntity("murcielago_polinizador", "Murciélago polinizador", "especies nectarívoras andinas", "quebrada", "PEQUENO", "Pardo oscuro", "flores grandes", "las visita de noche", TODO_EL_ANO, "MAMIFERO"),

        // 8. El Páramo Alto
        EspecieEntity("oso_anteojos", "Oso de anteojos", "Tremarctos ornatus", "paramo_alto", "GRANDE", "Negro, manchas claras en los ojos", "zonas boscosas de altura", "único oso de Sudamérica, trepa árboles", TODO_EL_ANO, "MAMIFERO"),
        EspecieEntity("sachacabra", "Sachacabra (pudú)", "Pudu mephistophiles", "paramo_alto", "PEQUENO", "Pardo rojizo", "zonas húmedas de altura", "muy tímido, el venado más pequeño del mundo", TODO_EL_ANO, "MAMIFERO"),
        EspecieEntity("tapir_altura", "Tapir de altura", "Tapirus pinchaque", "paramo_alto", "GRANDE", "Pardo oscuro, hocico prolongado", "zonas húmedas y frías", "en peligro, hocico prolongado", TODO_EL_ANO, "MAMIFERO"),
        EspecieEntity("orquidea_paramo", "Orquídea de páramo", "Oncidium sp.", "paramo_alto", "PEQUENO", "Amarillo con manchas", "rocas o troncos", "crece en clima frío", TODO_EL_ANO, "PLANTA"),
        EspecieEntity("pajonal", "Pajonal", "Calamagrostis sp.", "paramo_alto", "GRANDE", "Dorado-verdoso", "extensiones del páramo", "cubre el terreno", TODO_EL_ANO, "PLANTA"),
    )

    val insignias = listOf(
        InsigniaEntity("primer_rastro", "Primer Rastro", "Registrar la primera especie", null),
        InsigniaEntity("buen_ojo", "Buen Ojo", "Describir una especie con las 4 características antes de ver candidatos, 5 veces", null),
        InsigniaEntity("explorador_de_niebla", "Explorador de Niebla", "Completar el sendero de bosque de neblina", null),
        InsigniaEntity("guardian_de_puna", "Guardián de Puna", "Completar el sendero de puna", null),
        InsigniaEntity("ave_rara", "Ave Rara", "Registrar una especie poco común", null),
        InsigniaEntity("huellario_lleno", "Huellario Lleno", "20 especies distintas registradas", null),
        InsigniaEntity("sendero_completo", "Sendero Completo", "Terminar los 8 senderos", null),
        InsigniaEntity("estacion_fiel", "Estación Fiel", "Registrar la misma especie en 2 épocas simuladas distintas", null),
        InsigniaEntity("ojo_entrenado", "Ojo Entrenado", "Acertar la especie con solo 2 candidatos mostrados, 5 veces", null),
        InsigniaEntity("cuaderno_vivo", "Cuaderno Vivo", "Consultar las estadísticas propias del Huellario 3 veces", null),
        InsigniaEntity("racha_del_explorador", "Racha del Explorador", "5 días seguidos con al menos un registro nuevo", null),
    )
}
