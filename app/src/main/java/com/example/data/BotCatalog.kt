package com.example.data

import com.example.R
import com.example.model.BotOpponent

object BotCatalog {
    val bots: List<BotOpponent> = listOf(
        BotOpponent(
            id = "bot_lucia_450",
            name = "Lucía",
            elo = 450,
            title = "Aprendiz del Club",
            style = "Natural y amigable",
            description = "Ideal para tus primeras partidas. A veces deja piezas indefensas para que practiques capturas.",
            avatarRes = R.drawable.img_bot_novice
        ),
        BotOpponent(
            id = "bot_mateo_800",
            name = "Mateo",
            elo = 800,
            title = "Jugador de Parque",
            style = "Directo y táctico",
            description = "Ve capturas sencillas y jaques directos, pero aún cae en ataques dobles y clavadas.",
            avatarRes = R.drawable.img_bot_novice
        ),
        BotOpponent(
            id = "bot_sofia_1150",
            name = "Sofía",
            elo = 1150,
            title = "Táctica de Club",
            style = "Equilibrada",
            description = "Juega aperturas clásicas y calcula dos jugadas adelante. Un gran reto intermedio.",
            avatarRes = R.drawable.img_bot_club
        ),
        BotOpponent(
            id = "bot_carlos_1500",
            name = "Carlos",
            elo = 1500,
            title = "Estratega FIDE",
            style = "Posicional y sólido",
            description = "Castiga errores tácticos al instante y defiende bien su estructura de peones.",
            avatarRes = R.drawable.img_bot_club
        ),
        BotOpponent(
            id = "bot_elena_1850",
            name = "Elena",
            elo = 1850,
            title = "Maestra Nacional",
            style = "Agresiva y precisa",
            description = "Calcula variantes forzadas con capturas encadenadas y aprovecha la mínima imprecisión.",
            avatarRes = R.drawable.img_bot_master
        ),
        BotOpponent(
            id = "bot_aurelio_2200",
            name = "Aurelio X",
            elo = 2200,
            title = "Autómata Gran Maestro",
            style = "Implacable",
            description = "Libro de aperturas completo y cálculo profundo. Solo para jugadores avanzados.",
            avatarRes = R.drawable.img_bot_master
        )
    )
}
