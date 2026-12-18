package com.example.data

import com.example.model.LessonItem
import com.example.model.LessonStep
import com.example.model.LessonTier

object LessonCatalog {

    val lessons: List<LessonItem> = listOf(
        // --- PRINCIPIANTE ---
        LessonItem(
            id = "les_beg_center",
            title = "El Control del Centro",
            subtitle = "Domina e4, d4, e5 y d5 desde la jugada 1",
            tier = LessonTier.BEGINNER,
            durationMinutes = 4,
            steps = listOf(
                LessonStep(
                    title = "1. Ocupa el centro con el peón",
                    instruction = "Las cuatro casillas centrales (d4, e4, d5, e5) son el corazón del tablero. Mueve el peón de rey dos pasos para controlar d5 y f5 y abrir paso a tu dama y alfil.",
                    fen = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1",
                    expectedMoveUci = "e2e4",
                    hintText = "Toca el peón de e2 y llévalo a e4.",
                    successFeedback = "¡Exacto! 1.e4 controla el centro y libera inmediatamente a tu alfil de f1 y a tu dama."
                ),
                LessonStep(
                    title = "2. Desarrolla los caballos hacia el centro",
                    instruction = "Los caballos rinden mucho mejor en el centro que en los bordes ('caballo en banda, caballo que anda'). Desarrolla tu caballo de rey atacando e5.",
                    fen = "rnbqkbnr/pppp1ppp/8/4p3/4P3/8/PPPP1PPP/RNBQKBNR w KQkq - 0 2",
                    expectedMoveUci = "g1f3",
                    hintText = "Lleva el caballo de g1 a f3.",
                    successFeedback = "¡Muy bien! Cf3 desarrolla una pieza menor, presiona el peón de e5 y prepara el enroque corto."
                ),
                LessonStep(
                    title = "3. Saca el alfil a una diagonal activa",
                    instruction = "Ahora desarrolla tu alfil de casillas claras apuntando al punto débil f7 del rival.",
                    fen = "r1bqkbnr/pppp1ppp/2n5/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R w KQkq - 2 3",
                    expectedMoveUci = "f1c4",
                    hintText = "Mueve el alfil de f1 a c4.",
                    successFeedback = "¡Genial! Ac4 apunta directo a f7 y deja el camino libre para enrocar."
                )
            )
        ),
        LessonItem(
            id = "les_beg_castling",
            title = "Seguridad del Rey y Enroque",
            subtitle = "Protege a tu rey y conecta las torres",
            tier = LessonTier.BEGINNER,
            durationMinutes = 3,
            steps = listOf(
                LessonStep(
                    title = "1. Enroque corto (O-O)",
                    instruction = "Cuando el camino entre el rey y la torre está despejado, el enroque pone al rey a salvo tras los peones y activa la torre hacia el centro. ¡Enrócate en corto!",
                    fen = "r1bqk1nr/pppp1ppp/2n5/2b1p3/2B1P3/5N2/PPPP1PPP/RNBQK2R w KQkq - 4 4",
                    expectedMoveUci = "e1g1",
                    hintText = "Toca tu rey en e1 y muévelo dos casillas hacia g1.",
                    successFeedback = "¡Perfecto! El rey queda resguardado en g1 y la torre entra en juego por f1."
                ),
                LessonStep(
                    title = "2. Detecta la debilidad en el pasillo",
                    instruction = "Si un rey enrocado queda encerrado por sus propios peones sin casilla de escape, una torre puede dar mate en la octava fila. ¡Ejecuta el mate!",
                    fen = "6k1/5ppp/8/8/8/8/5PPP/3R2K1 w - - 0 1",
                    expectedMoveUci = "d1d8",
                    hintText = "Sube tu torre de d1 hasta d8.",
                    successFeedback = "¡Td8#! Por eso siempre conviene abrir un 'aire' (como h3) más adelante en la partida."
                )
            )
        ),
        LessonItem(
            id = "les_beg_value",
            title = "Capturas y Valor de Piezas",
            subtitle = "Gana material atacando piezas indefensas",
            tier = LessonTier.BEGINNER,
            durationMinutes = 4,
            steps = listOf(
                LessonStep(
                    title = "1. Elimina la pieza sin defensa",
                    instruction = "El alfil (3 puntos) vale menos que una torre (5 puntos) y las piezas indefensas son un regalo. Captura el caballo negro indefenso en c5.",
                    fen = "4k3/8/8/2n5/8/4B3/8/4K3 w - - 0 1",
                    expectedMoveUci = "e3c5",
                    hintText = "Tu alfil en e3 puede capturar en c5.",
                    successFeedback = "¡Axc5! Ganas 3 puntos de material limpios."
                ),
                LessonStep(
                    title = "2. Gana la calidad (Alfil por Torre)",
                    instruction = "Una torre vale 5 puntos y un alfil vale 3. Captura la torre negra con tu alfil para ganar la llamada 'calidad'.",
                    fen = "r3k3/8/8/8/4B3/8/8/4K3 w - - 0 1",
                    expectedMoveUci = "e4a8",
                    hintText = "El alfil de e4 domina la gran diagonal hasta a8.",
                    successFeedback = "¡Axa8! Acabas de ganar una torre entera."
                )
            )
        ),

        // --- INTERMEDIO ---
        LessonItem(
            id = "les_int_fork",
            title = "El Ataque Doble (Horquilla)",
            subtitle = "Ataca dos objetivos a la vez con caballo o dama",
            tier = LessonTier.INTERMEDIATE,
            durationMinutes = 5,
            steps = listOf(
                LessonStep(
                    title = "1. Horquilla Real con Caballo",
                    instruction = "Encuentra la casilla donde tu caballo da jaque al rey en e8 y al mismo tiempo ataca a la dama negra en d5.",
                    fen = "4k3/8/8/3q4/4N3/8/8/4K3 w - - 0 1",
                    expectedMoveUci = "e4f6",
                    hintText = "Salta con el caballo de e4 hacia f6.",
                    successFeedback = "¡Cf6+! Un golpe letal: el rey debe retirarse del jaque y la dama en d5 cae."
                ),
                LessonStep(
                    title = "2. Horquilla Geométrica de Dama",
                    instruction = "La dama domina todas las diagonales. Llévala al centro para dar jaque al rey en g8 y atacar la torre indefensa en a2 simultáneamente.",
                    fen = "6k1/6pp/8/8/8/8/r7/3Q2K1 w - - 0 1",
                    expectedMoveUci = "d1d5",
                    hintText = "Coloca tu dama en la casilla central d5.",
                    successFeedback = "¡Dd5+! En una sola diagonal das jaque en g8 y capturas la torre en a2 en la siguiente jugada."
                )
            )
        ),
        LessonItem(
            id = "les_int_pin",
            title = "La Clavada y la Presión",
            subtitle = "Inmoviliza defensores y acumula atacantes",
            tier = LessonTier.INTERMEDIATE,
            durationMinutes = 5,
            steps = listOf(
                LessonStep(
                    title = "1. Crea la clavada absoluta",
                    instruction = "El caballo en f7 está en la misma diagonal que su rey en e8. Lleva tu alfil desde d1 hasta h5 para clavarlo.",
                    fen = "4k3/5n2/8/8/8/8/8/3BK3 w - - 0 1",
                    expectedMoveUci = "d1h5",
                    hintText = "Mueve el alfil de d1 a h5.",
                    successFeedback = "¡Ah5! El caballo en f7 ya no puede moverse legalmente porque expondría a su rey."
                ),
                LessonStep(
                    title = "2. Ataca la pieza clavada ('PP on the PP')",
                    instruction = "Una pieza clavada no puede huir: ¡atácala con una pieza de menor valor o suma otro atacante! Aprovecha la columna abierta para presionar el caballo clavado en e7.",
                    fen = "4k3/4n3/8/8/8/8/8/3R2K1 w - - 0 1",
                    expectedMoveUci = "d1e1",
                    hintText = "Sitúa tu torre en la columna e, frente al caballo y al rey.",
                    successFeedback = "¡Te1! El caballo en e7 queda inmovilizado contra su rey."
                )
            )
        ),

        // --- AVANZADO ("GENTE BUENA") ---
        LessonItem(
            id = "les_adv_opposition",
            title = "Oposición y Casillas Críticas",
            subtitle = "Domina los finales de reyes y peones con precisión",
            tier = LessonTier.ADVANCED,
            durationMinutes = 6,
            steps = listOf(
                LessonStep(
                    title = "1. Toma la oposición directa",
                    instruction = "Con el rey negro en e7, coloca tu rey en e5 para tomar la oposición directa (una casilla de distancia) y obligarlo a ceder terreno.",
                    fen = "8/4k3/8/3K4/4P3/8/8/8 w - - 0 1",
                    expectedMoveUci = "d5e5",
                    hintText = "Mueve tu rey de d5 a e5, frente al rey negro.",
                    successFeedback = "¡Re5! Ahora las negras deben ceder hacia d7 o f7, permitiendo que tu rey invada las casillas críticas de sexta fila."
                ),
                LessonStep(
                    title = "2. Flanquea hacia la casilla crítica",
                    instruction = "El rey negro retrocedió a d7. Ahora invade la casilla crítica f6 por el flanco contrario para garantizar la coronación del peón.",
                    fen = "8/3k4/8/4K3/4P3/8/8/8 w - - 0 1",
                    expectedMoveUci = "e5f6",
                    hintText = "Avanza en diagonal hacia f6.",
                    successFeedback = "¡Rf6! Controlas e7 y f7 por delante de tu peón: victoria técnica asegurada."
                )
            )
        ),
        LessonItem(
            id = "les_adv_exchange_sac",
            title = "Sacrificio de Calidad y Profilaxis",
            subtitle = "Rompe bloqueos estratégicos entregando material por iniciativa",
            tier = LessonTier.ADVANCED,
            durationMinutes = 6,
            steps = listOf(
                LessonStep(
                    title = "1. Sacrificio de calidad en f6",
                    instruction = "El caballo en f6 sostiene todo el enroque negro. Sacrifica tu torre capturando en f6 para destruir la estructura rival y liberar tus casillas blancas.",
                    fen = "2rq1rk1/pp3pbp/3p1np1/3Pp3/4P3/2N2R2/PPP1Q1PP/2KR4 w - - 0 1",
                    expectedMoveUci = "f3f6",
                    hintText = "Captura el caballo de f6 con tu torre de f3.",
                    successFeedback = "¡Txf6! Tras Axf6, tu caballo de c3 saltará a las casillas débiles y tu dama entrará por la columna f o h con compensación aplastante."
                ),
                LessonStep(
                    title = "2. Golpe de cálculo en el centro",
                    instruction = "En posiciones abiertas, el tiempo vale más que un peón. Aprovecha el rey sin enrocar en e8 con un sacrificio táctico que abre la columna central.",
                    fen = "r1bqk2r/pppp1ppp/2n2n2/2b1p3/2B1P3/2NP1N2/PPP2PPP/R1BQ1RK1 w kq - 0 6",
                    expectedMoveUci = "c1g5",
                    hintText = "Clava el caballo de f6 con tu alfil de c1.",
                    successFeedback = "¡Ag5! Aumentas la presión sobre el centro y preparas Cd5 aprovechando la clavada."
                )
            )
        )
    )
}
