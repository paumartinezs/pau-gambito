package com.example.data

import com.example.model.PuzzleItem

object PuzzleCatalog {

    val puzzles: List<PuzzleItem> = listOf(
        PuzzleItem(
            id = "puz_pasillo_1",
            title = "Mate del Pasillo",
            theme = "Jaque Mate en 1",
            elo = 600,
            fen = "6k1/5ppp/8/8/8/8/5PPP/4R1K1 w - - 0 1",
            solutionUci = listOf("e1e8"),
            hint = "Los peones negros bloquean la huida de su propio rey en la octava fila.",
            explanation = "¡Te8# es jaque mate! La torre controla toda la octava fila y los peones en f7, g7 y h7 impiden que el rey escape."
        ),
        PuzzleItem(
            id = "puz_pastor_2",
            title = "Ataque al Punto f7",
            theme = "Jaque Mate en 1",
            elo = 650,
            fen = "r1bqkbnr/pppp1ppp/2n5/4p2Q/2B1P3/8/PPPP1PPP/RNB1K1NR w KQkq - 4 4",
            solutionUci = listOf("h5f7"),
            hint = "Tu alfil en c4 apunta al peón más débil del enroque negro: f7.",
            explanation = "¡Dxf7#! La dama captura en f7 apoyada por el alfil de c4. El rey negro no puede capturarla ni huir."
        ),
        PuzzleItem(
            id = "puz_horquilla_caballo",
            title = "Horquilla Real y Torre",
            theme = "Ataque Doble",
            elo = 800,
            fen = "r3kb2/pp1ppppp/8/3N4/8/8/PPP2PPP/4K3 w - - 0 1",
            solutionUci = listOf("d5c7", "e8d8", "c7a8"),
            hint = "Busca una casilla desde donde tu caballo ataque al rey y a la torre a la vez.",
            explanation = "¡Cc7+! Es un ataque doble clásico: el rey negro está obligado a moverse a d8 y tu caballo captura la torre limpia en a8."
        ),
        PuzzleItem(
            id = "puz_mate_arabe",
            title = "El Mate Árabe",
            theme = "Patrón de Mate",
            elo = 880,
            fen = "7k/6R1/5N2/8/8/8/8/6K1 w - - 0 1",
            solutionUci = listOf("g7h7"),
            hint = "Tu caballo en f6 protege la casilla g8 y defiende la casilla h7.",
            explanation = "¡Th7#! Es el famoso Mate Árabe: el caballo cubre la casilla de escape g8 y sostiene a la torre en h7."
        ),
        PuzzleItem(
            id = "puz_mate_coz",
            title = "Mate de la Coz",
            theme = "Mate Sofocado",
            elo = 950,
            fen = "6rk/6pp/8/4N3/8/8/8/6K1 w - - 0 1",
            solutionUci = listOf("e5f7"),
            hint = "El rey en h8 no tiene escapatoria por su torre en g8 y sus peones. Salta con el caballo.",
            explanation = "¡Cf7#! El rey queda ahogado por su propia torre y peones, recibiendo jaque mate de caballo."
        ),
        PuzzleItem(
            id = "puz_clavada_dama",
            title = "Clavada Mortal sobre e8",
            theme = "Clavada",
            elo = 1020,
            fen = "4k3/4q3/8/8/8/8/4R3/4K3 w - - 0 1",
            solutionUci = listOf("e2e7"),
            hint = "La dama negra está clavada frente a su propio rey en la columna abierta.",
            explanation = "¡Txe7+! Al estar clavada contra el rey, la dama negra no podía escapar ni defenderse."
        ),
        PuzzleItem(
            id = "puz_promocion_tactica",
            title = "Coronación con Jaque",
            theme = "Promoción",
            elo = 1080,
            fen = "8/4P1k1/8/8/8/8/8/4K3 w - - 0 1",
            solutionUci = listOf("e7e8q"),
            hint = "Corona tu peón en la octava fila convirtiéndolo en la pieza más poderosa.",
            explanation = "¡e8=D! Al promocionar a dama obtienes una ventaja material decisiva."
        ),
        PuzzleItem(
            id = "puz_desviacion_1",
            title = "Sacrificio de Desviación",
            theme = "Desviación y Mate",
            elo = 1200,
            fen = "3r2k1/5ppp/8/8/8/8/4Q3/4R1K1 w - - 0 1",
            solutionUci = listOf("e2e8", "d8e8", "e1e8"),
            hint = "La torre negra en d8 es la única defensora de la octava fila. Oblígala a abandonar su puesto.",
            explanation = "¡De8+!! Sacrificas la dama para desviar la torre defensora. Tras Txe8, Txe8# es jaque mate del pasillo."
        ),
        PuzzleItem(
            id = "puz_anastasia",
            title = "Mate de Anastasia",
            theme = "Sacrificio de Dama",
            elo = 1350,
            fen = "5rk1/4Nppp/8/8/8/4R3/7Q/6K1 w - - 0 1",
            solutionUci = listOf("h2h7", "g8h7", "e3h3"),
            hint = "Tu caballo en e7 controla g8 y g6. Abre la columna h sacrificando tu dama.",
            explanation = "¡Dxh7+!! Rxh7 2. Th3#. La combinación clásica de Anastasia: el caballo cierra todas las casillas de escape del flanco."
        ),
        PuzzleItem(
            id = "puz_filidor_coz",
            title = "Legado de Philidor",
            theme = "Sacrificio y Mate Sofocado",
            elo = 1480,
            fen = "5r1k/6pp/7N/8/8/1Q6/8/6K1 w - - 0 1",
            solutionUci = listOf("b3g8", "f8g8", "h6f7"),
            hint = "Sacrifica la dama en g8 para encerrar al rey negro y rematar con el caballo.",
            explanation = "¡Dg8+!! Txg8 2. Cf7#. El icónico mate sofocado de Philidor: el caballo protege g8 y luego sella el mate en f7."
        ),
        PuzzleItem(
            id = "puz_rayos_x",
            title = "Golpe de Rayos X",
            theme = "Táctica Intermedia",
            elo = 1280,
            fen = "2r1r1k1/5ppp/8/8/8/8/4R1PP/4R1K1 w - - 0 1",
            solutionUci = listOf("e2e8", "c8e8", "e1e8"),
            hint = "Doblar torres en la columna abierta te permite atravesar la doble defensa rival.",
            explanation = "¡Txe8+ Txe8 2. Txe8#! La batería de torres rompe la octava fila gracias al ataque en rayos X."
        ),
        PuzzleItem(
            id = "puz_oposicion_peon",
            title = "Ruptura en el Final",
            theme = "Final de Peones",
            elo = 1600,
            fen = "8/5k2/8/5PK1/8/8/8/8 w - - 0 1",
            solutionUci = listOf("g5h6"),
            hint = "En los finales de peones, tu rey debe abrir paso por delante o al lado del peón, ganando la casilla crítica.",
            explanation = "¡Rh6! El rey blanco flanquea al rey negro (f7->f6/g8) y asegura el camino del peón hasta la coronación."
        ),
        PuzzleItem(
            id = "puz_tenedor_peon",
            title = "Tenedor de Peón",
            theme = "Ataque Doble",
            elo = 720,
            fen = "4k3/8/8/2n1b3/8/3P4/4K3/8 w - - 0 1",
            solutionUci = listOf("d3d4"),
            hint = "Un humilde peón puede atacar dos piezas menores a la vez.",
            explanation = "¡d4! El peón avanza atacando simultáneamente al caballo de c5 y al alfil de e5, ganando material."
        ),
        PuzzleItem(
            id = "puz_descubierta_1",
            title = "Jaque a la Descubierta",
            theme = "Ataque Descubierto",
            elo = 1150,
            fen = "4k3/4n3/8/8/8/8/4B3/4R1K1 w - - 0 1",
            solutionUci = listOf("e2b5"),
            hint = "Mueve el alfil a una casilla desde la que dé jaque al rey negro, descubriendo el ataque de tu torre.",
            explanation = "¡Ab5+! Es un jaque doble en espíritu: el rey negro debe defenderse del alfil en b5 y pierde el caballo en e7."
        )
    )
}
