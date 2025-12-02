package be.kdg.ipj3.tic_tac_toe.api;

import org.springframework.web.bind.annotation.*;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * TIJDELIJKE Fake AI voor testen - verwijder wanneer echte AI beschikbaar is!
 *
 * Deze controller simuleert de IAI AI service en maakt random maar geldige zetten.
 * Start je applicatie en deze endpoint is beschikbaar op:
 * POST http://localhost:8080/api/tictactoe/ai-move
 */
@RestController
@RequestMapping("/api/tictactoe")
@Slf4j
public class FakeAiController {

    private final Random random = new Random();

    @PostMapping("/ai-move")
    public AiMoveResponse getAiMove(@RequestBody AiMoveRequest request) {
        log.info("🤖 Fake AI received request");
        log.info("Board state: {}", (Object) request.boardState());
        log.info("Current player: {}", request.currentPlayer());

        // Vind alle lege vakjes
        List<Position> emptyPositions = new ArrayList<>();
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (request.boardState()[r][c] == 0) {
                    emptyPositions.add(new Position(r, c));
                }
            }
        }

        if (emptyPositions.isEmpty()) {
            log.error("❌ No empty positions available!");
            throw new IllegalStateException("Board is full");
        }

        // Kies een random leeg vakje
        Position chosen = emptyPositions.get(random.nextInt(emptyPositions.size()));

        // Bereken best_move volgens contract (row * 3 + col)
        int bestMove = chosen.row() * 3 + chosen.col();

        log.info("✅ Fake AI chose position ({}, {}) = move {}",
                chosen.row(), chosen.col(), bestMove);

        return new AiMoveResponse(bestMove, chosen.row(), chosen.col());
    }

    private record Position(int row, int col) {}
}