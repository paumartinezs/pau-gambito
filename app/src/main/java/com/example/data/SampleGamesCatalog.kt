package com.example.data

data class SampleGame(
    val id: String,
    val title: String,
    val subtitle: String,
    val pgn: String
)

object SampleGamesCatalog {
    val games: List<SampleGame> = listOf(
        SampleGame(
            id = "sample_opera",
            title = "La Ópera de París (Morphy, 1858)",
            subtitle = "Sacrificios brillantes y desarrollo perfecto",
            pgn = """
[Event "Ópera de París"]
[White "Paul Morphy"]
[Black "Duque de Brunswick y Conde Isouard"]
[Result "1-0"]

1. e4 e5 2. Nf3 d6 3. d4 Bg4 4. dxe5 Bxf3 5. Qxf3 dxe5 6. Bc4 Nf6 7. Qb3 Qe7 8. Nc3 c6 9. Bg5 b5 10. Nxb5 cxb5 11. Bxb5+ Nbd7 12. O-O-O Rd8 13. Rxd7 Rxd7 14. Rd1 Qe6 15. Bxd7+ Nxd7 16. Qb8+ Nxb8 17. Rd8# 1-0
            """.trimIndent()
        ),
        SampleGame(
            id = "sample_blunder_club",
            title = "Trampa de Club con Blunder",
            subtitle = "Ejemplo didáctico de imprecisión y blunder táctico",
            pgn = """
[Event "Partida de Práctica"]
[White "Jugador Club"]
[Black "Rival Imprudente"]
[Result "1-0"]

1. e4 e5 2. Nf3 Nc6 3. Bc4 Nd4 4. Nxe5 Qg5 5. Nxf7 Qxg2 6. Rf1 Qxe4+ 7. Be2 Nf3# 0-1
            """.trimIndent()
        ),
        SampleGame(
            id = "sample_mate_legal",
            title = "El Mate de Légal (1750)",
            subtitle = "Sacrificio de dama brillante contra clavada",
            pgn = """
[Event "Café de la Régence"]
[White "Kermur Sire de Légal"]
[Black "Saint Brie"]
[Result "1-0"]

1. e4 e5 2. Nf3 d6 3. Bc4 Bg4 4. Nc3 g6 5. Nxe5 Bxd1 6. Bxf7+ Ke7 7. Nd5# 1-0
            """.trimIndent()
        )
    )
}
