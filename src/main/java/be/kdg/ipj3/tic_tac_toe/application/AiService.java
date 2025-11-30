package be.kdg.ipj3.tic_tac_toe.application;

import be.kdg.ipj3.tic_tac_toe.api.AiMoveResponse;
import be.kdg.ipj3.tic_tac_toe.api.AiRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class AiService {

    private final RestTemplate restTemplate = new RestTemplate();

    // TODO: replace with real AI endpoint
    private static final String AI_URL = "http://localhost:5000/api/ai";

    public AiMoveResponse requestAiMove(AiRequest request) {
        return restTemplate.postForObject(AI_URL, request, AiMoveResponse.class);
    }
}
