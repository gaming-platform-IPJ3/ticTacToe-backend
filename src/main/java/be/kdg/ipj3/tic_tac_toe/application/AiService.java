package be.kdg.ipj3.tic_tac_toe.application;

import be.kdg.ipj3.tic_tac_toe.api.AiMoveResponse;
import be.kdg.ipj3.tic_tac_toe.api.AiRequest;
import be.kdg.ipj3.tic_tac_toe.api.AiRequestToString;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class AiService {
    private static final Logger log = LoggerFactory.getLogger(AiService.class);

    private final RestClient restClient;

    public AiService(RestClient.Builder restClientBuilder,
                     @Value("${ai.service.url}") String aiServiceUrl) {
        log.info("🤖 AI Service configured with URL: {}", aiServiceUrl);
        this.restClient = restClientBuilder
                .baseUrl(aiServiceUrl)
                .build();
    }

    public AiMoveResponse requestAiMove(AiRequest request) {
        AiRequestToString simple = convertToSimpleRequest(request);

        log.debug("📤 Sending AI request: {}", simple);

        return restClient.post()
                .uri("/ai-move")
                .contentType(MediaType.APPLICATION_JSON)  // Zet Content-Type header
                .body(simple)                              // VOEG DE BODY TOE!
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