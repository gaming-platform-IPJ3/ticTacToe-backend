package be.kdg.ipj3.tic_tac_toe.application;

import be.kdg.ipj3.tic_tac_toe.api.AiMoveResponse;
import be.kdg.ipj3.tic_tac_toe.api.AiRequest;
import be.kdg.ipj3.tic_tac_toe.api.AiRequestToString;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class AiService {

    private final RestClient restClient;

    private static final String AI_URL = "http://localhost:8000/api/tictactoe";

    public AiService(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder
                .baseUrl(AI_URL)
                .build();
    }

    public AiMoveResponse requestAiMove(AiRequest request) {
        AiRequestToString simple = convertToSimpleRequest(request);

        return restClient.post()
                .uri("/ai-move")
                .body(simple)
                .retrieve()
                .body(AiMoveResponse.class);
    }

    private AiRequestToString convertToSimpleRequest(AiRequest request) {
        String[][] board = new String[3][3];
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                board[r][c] = String.valueOf(request.boardState()[r][c]);
            }
        }
        String currentPlayer = request.currentPlayer().symbol().equals("X") ? "1" : "-1";

        return new AiRequestToString(board, currentPlayer);
    }
}
