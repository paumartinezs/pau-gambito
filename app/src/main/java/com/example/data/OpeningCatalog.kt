package com.example.data

import com.example.model.OpeningCategory
import com.example.model.OpeningItem
import com.example.model.OpeningMoveNote

object OpeningCatalog {

    val openings: List<OpeningItem> = listOf(
        OpeningItem(
            id = "op_italiana",
            name = "Apertura Italiana",
            eco = "C50",
            category = OpeningCategory.OPEN,
            side = "Blancas",
            difficulty = "Principiante",
            tagline = "Desarrollo clásico, ataque rápido sobre f7 y juego armónico.",
            keyIdeas = listOf(
                "Controla el centro con e4 y prepara el golpe d4.",
                "El alfil en c4 presiona directamente la casilla débil f7.",
                "Enroque rápido y maniobra clásica de caballo c3-d2-f1-g3."
            ),
            commonTrap = "Cuidado con el truco 4.Cxe5? si no has protegido e4 tras ...Cxe4; calcula siempre ...Dg5.",
            moves = listOf(
                OpeningMoveNote("e4", "Ocupa el centro y abre líneas para dama y alfil."),
                OpeningMoveNote("e5", "Las negras responden simétricamente por el espacio central."),
                OpeningMoveNote("Nf3", "Desarrolla el caballo atacando el peón de e5."),
                OpeningMoveNote("Nc6", "Defiende e5 y controla d4."),
                OpeningMoveNote("Bc4", "Nace la Italiana: apunta al punto más vulnerable, f7."),
                OpeningMoveNote("Bc5", "Giuoco Piano: las negras buscan desarrollo paralelo."),
                OpeningMoveNote("c3", "Prepara el avance central d4 con apoyo de peón."),
                OpeningMoveNote("Nf6", "Contraataque inmediato sobre el peón de e4."),
                OpeningMoveNote("d4", "Ruptura central temática para ganar espacio y abrir líneas.")
            )
        ),
        OpeningItem(
            id = "op_espanola",
            name = "Apertura Española (Ruy López)",
            eco = "C60",
            category = OpeningCategory.OPEN,
            side = "Blancas",
            difficulty = "Intermedio / Avanzado",
            tagline = "La prueba reina estratégica desde hace 500 años.",
            keyIdeas = listOf(
                "Presión indirecta sobre e5 atacando a su defensor en c6.",
                "Mantener tensión central antes de jugar d4 con c3.",
                "Planes profundos en el flanco de rey tras el enroque."
            ),
            commonTrap = "Tras 3...a6 4.Aa4 Cf6 5.O-O Cxe4 6.d4 b5 7.Ab3 d5 8.dxe5 Ae6 (Defensa Abierta), las blancas deben conocer 9.c3.",
            moves = listOf(
                OpeningMoveNote("e4", "Control clásico del centro."),
                OpeningMoveNote("e5", "Respuesta sólida en el flanco de rey."),
                OpeningMoveNote("Nf3", "Presiona e5."),
                OpeningMoveNote("Nc6", "Defiende e5."),
                OpeningMoveNote("Bb5", "La Ruy López: presiona al defensor de e5."),
                OpeningMoveNote("a6", "Variante Morphy: cuestiona inmediatamente al alfil."),
                OpeningMoveNote("Ba4", "Mantiene la diagonal sobre c6 y e8."),
                OpeningMoveNote("Nf6", "Desarrolla y ataca e4."),
                OpeningMoveNote("O-O", "Seguridad del rey antes de abrir el centro.")
            )
        ),
        OpeningItem(
            id = "op_siciliana_najdorf",
            name = "Defensa Siciliana",
            eco = "B20",
            category = OpeningCategory.SEMI_OPEN,
            side = "Negras",
            difficulty = "Intermedio / Avanzado",
            tagline = "Asimetría dinámica para luchar por la victoria con negras.",
            keyIdeas = listOf(
                "Cambia un peón lateral c por uno central d si las blancas juegan d4.",
                "Columna c semiabierta ideal para torre y dama negra.",
                "Contrajuego rápido en el flanco de dama con ...a6 y ...b5."
            ),
            commonTrap = "No descuides la casilla d5 ni el ataque rápido inglés con f3, Ae3 y Dd2.",
            moves = listOf(
                OpeningMoveNote("e4", "Las blancas buscan partida abierta."),
                OpeningMoveNote("c5", "Siciliana: evita la simetría y controla d4."),
                OpeningMoveNote("Nf3", "Prepara la ruptura d4."),
                OpeningMoveNote("d6", "Controla e5 y prepara desarrollo flexible."),
                OpeningMoveNote("d4", "Siciliana Abierta."),
                OpeningMoveNote("cxd4", "Las negras logran mayoría central (2 peones contra 1)."),
                OpeningMoveNote("Nxd4", "Centraliza el caballo."),
                OpeningMoveNote("Nf6", "Ataca e4 y obliga a defender."),
                OpeningMoveNote("Nc3", "Defiende e4 y completa el desarrollo de caballos."),
                OpeningMoveNote("a6", "Variante Najdorf: controla b5 y prepara ...e5.")
            )
        ),
        OpeningItem(
            id = "op_francesa",
            name = "Defensa Francesa",
            eco = "C00",
            category = OpeningCategory.SEMI_OPEN,
            side = "Negras",
            difficulty = "Intermedio",
            tagline = "Sólida cadena de peones y contraataque implacable a d4.",
            keyIdeas = listOf(
                "Romper la cadena blanca con ...c5 y ...f6.",
                "Presionar constantemente la base del centro blanco en d4.",
                "Activar el alfil malo de c8 vía b7 o a6."
            ),
            commonTrap = "En la Variante del Avance (3.e5 c5 4.c3 Cc6 5.Cf3 Db6), cuidado con el golpe táctico ...cxd4 cxd4 Cxd4.",
            moves = listOf(
                OpeningMoveNote("e4", "Apertura de peón de rey."),
                OpeningMoveNote("e6", "Defensa Francesa: prepara ...d5 con sólido respaldo."),
                OpeningMoveNote("d4", "Las blancas toman el centro completo."),
                OpeningMoveNote("d5", "Desafía de inmediato el peón de e4."),
                OpeningMoveNote("Nc3", "Defiende e4 desarrollando pieza."),
                OpeningMoveNote("Bb4", "Variante Winawer: clava el caballo defensor de e4."),
                OpeningMoveNote("e5", "Gana espacio en el flanco de rey."),
                OpeningMoveNote("c5", "Golpe temático a la base de la cadena blanca en d4.")
            )
        ),
        OpeningItem(
            id = "op_caro_kann",
            name = "Defensa Caro-Kann",
            eco = "B10",
            category = OpeningCategory.SEMI_OPEN,
            side = "Negras",
            difficulty = "Principiante / Intermedio",
            tagline = "Solidez granítica manteniendo libre al alfil de c8.",
            keyIdeas = listOf(
                "Apoyar ...d5 sin encerrar al alfil de casillas blancas.",
                "Estructura de peones sana ideal para llegar con ventaja a los finales.",
                "Contrajuego con ...c5 en el momento oportuno."
            ),
            commonTrap = "Evita el mate ahogado famoso: 1.e4 c6 2.d4 d5 3.Cc3 dxe4 4.Cxe4 Cd7 5.De2 Cgf6?? 6.Cd6#!",
            moves = listOf(
                OpeningMoveNote("e4", "Salida clásica de rey."),
                OpeningMoveNote("c6", "Caro-Kann: prepara ...d5 dejando libre la diagonal c8-h3."),
                OpeningMoveNote("d4", "Centro ideal para blancas."),
                OpeningMoveNote("d5", "Cuestiona el peón de e4."),
                OpeningMoveNote("Nc3", "Defiende e4."),
                OpeningMoveNote("dxe4", "Abre la posición para desarrollar piezas."),
                OpeningMoveNote("Nxe4", "Centraliza el caballo blanco."),
                OpeningMoveNote("Bf5", "Variante Clásica: el alfil sale fuera de la cadena antes de ...e6.")
            )
        ),
        OpeningItem(
            id = "op_gambito_dama",
            name = "Gambito de Dama",
            eco = "D06",
            category = OpeningCategory.CLOSED,
            side = "Blancas",
            difficulty = "Principiante / Intermedio",
            tagline = "Ofrece un peón lateral para dominar el centro y el espacio.",
            keyIdeas = listOf(
                "Presionar el peón negro de d5 con c4 y Cc3.",
                "Si las negras aceptan (2...dxc4), no pueden retenerlo sin arruinar su posición.",
                "Control de la columna c semiabierta y ataque de minorías en el flanco de dama."
            ),
            commonTrap = "Si 2...dxc4 3.e3 b5? 4.a4 c6 5.axb5 cxb5 6.Df3! gana torre o caballo en la gran diagonal.",
            moves = listOf(
                OpeningMoveNote("d4", "Control estratégico del centro."),
                OpeningMoveNote("d5", "Frena el avance e4."),
                OpeningMoveNote("c4", "El Gambito de Dama: desvía el peón central d5."),
                OpeningMoveNote("e6", "Gambito de Dama Rehusado: defiende d5 sólidamente."),
                OpeningMoveNote("Nc3", "Aumenta la presión sobre d5."),
                OpeningMoveNote("Nf6", "Desarrolla y protege d5."),
                OpeningMoveNote("Bg5", "Clava el caballo defensor de d5.")
            )
        ),
        OpeningItem(
            id = "op_londres",
            name = "Sistema Londres",
            eco = "D02",
            category = OpeningCategory.CLOSED,
            side = "Blancas",
            difficulty = "Principiante",
            tagline = "Esquema universal, sólido y fácil de recordar contra casi todo.",
            keyIdeas = listOf(
                "Triángulo de peones c3-d4-e3 muy resistente.",
                "Alfil en f4 fuera de la cadena antes de jugar e3.",
                "Puesto avanzado para el caballo en e5 con ataque al enroque."
            ),
            commonTrap = "Si las negras juegan ...c5 y ...Db6 atacando b2, recuerda defender o contragolpear con Db3.",
            moves = listOf(
                OpeningMoveNote("d4", "Base del Sistema Londres."),
                OpeningMoveNote("d5", "Respuesta clásica."),
                OpeningMoveNote("Bf4", "Saca el alfil a su casilla estrella antes de cerrar con e3."),
                OpeningMoveNote("Nf6", "Desarrollo natural."),
                OpeningMoveNote("e3", "Sostiene d4 y abre paso al alfil de f1."),
                OpeningMoveNote("c5", "Las negras buscan romper el centro blanco."),
                OpeningMoveNote("c3", "Completa la pirámide sólida c3-d4-e3.")
            )
        ),
        OpeningItem(
            id = "op_india_rey",
            name = "Defensa India de Rey",
            eco = "E60",
            category = OpeningCategory.INDIAN,
            side = "Negras",
            difficulty = "Intermedio / Avanzado",
            tagline = "Cede el centro temporalmente para lanzar una tormenta en el flanco de rey.",
            keyIdeas = listOf(
                "Fianchetto del alfil oscuro en g7 apuntando al centro.",
                "Ruptura típica con ...e5 y luego avance de peones con ...f5-f4.",
                "Lucha feroz de flancos opuestos."
            ),
            commonTrap = "No dejes el peón de e5 indefenso ante dxe5 seguido de cambio de damas si pierdes el enroque.",
            moves = listOf(
                OpeningMoveNote("d4", "Salida de peón de dama."),
                OpeningMoveNote("Nf6", "Evita 2.e4 inmediato."),
                OpeningMoveNote("c4", "Gana espacio en el flanco de dama."),
                OpeningMoveNote("g6", "Prepara el fianchetto del alfil en g7."),
                OpeningMoveNote("Nc3", "Controla e4 y d5."),
                OpeningMoveNote("Bg7", "El alfil dragón domina la diagonal h8-a1."),
                OpeningMoveNote("e4", "Las blancas erigen un gran centro."),
                OpeningMoveNote("d6", "Controla e5 para preparar la ruptura ...e5.")
            )
        ),
        OpeningItem(
            id = "op_gambito_rey",
            name = "Gambito de Rey",
            eco = "C30",
            category = OpeningCategory.GAMBIT,
            side = "Blancas",
            difficulty = "Intermedio / Avanzado",
            tagline = "Romanticismo puro: sacrifica un peón en la jugada 2 para atacar f7.",
            keyIdeas = listOf(
                "Abrir la columna f para la torre tras el enroque.",
                "Desviar el peón negro de e5 para tomar el centro con d4.",
                "Iniciativa rápida sobre el punto f7."
            ),
            commonTrap = "Si 2...exf4 3.Cf3 g5 4.Ac4 g4 5.O-O (Gambito Muzio), ¡sacrificas hasta el caballo por un ataque feroz!",
            moves = listOf(
                OpeningMoveNote("e4", "Apertura abierta."),
                OpeningMoveNote("e5", "Simetría."),
                OpeningMoveNote("f4", "Gambito de Rey: desafía e5 desde el flanco."),
                OpeningMoveNote("exf4", "Gambito aceptado."),
                OpeningMoveNote("Nf3", "Evita ...Dh4+ y desarrolla."),
                OpeningMoveNote("g5", "Intenta aferrarse al peón extra.")
            )
        ),
        OpeningItem(
            id = "op_escandinava",
            name = "Defensa Escandinava",
            eco = "B01",
            category = OpeningCategory.SEMI_OPEN,
            side = "Negras",
            difficulty = "Principiante",
            tagline = "Desafía 1.e4 desde el primer movimiento para llevar el juego a tu terreno.",
            keyIdeas = listOf(
                "Eliminar el peón de e4 de inmediato.",
                "Estructura de peones muy sólida con ...c6 y ...e6.",
                "Sacar el alfil de c8 antes de jugar ...e6."
            ),
            commonTrap = "Tras 2.exd5 Dxd5 3.Cc3, retira la dama a a5 o d6 (evita perder tiempos innecesarios).",
            moves = listOf(
                OpeningMoveNote("e4", "Peón de rey."),
                OpeningMoveNote("d5", "Escandinava: ataque inmediato sobre e4."),
                OpeningMoveNote("exd5", "Captura casi obligada."),
                OpeningMoveNote("Qxd5", "Retoma con la dama."),
                OpeningMoveNote("Nc3", "Gana un tiempo atacando la dama."),
                OpeningMoveNote("Qa5", "Casilla clásica: clava el caballo si ...d4.")
            )
        )
    )
}
