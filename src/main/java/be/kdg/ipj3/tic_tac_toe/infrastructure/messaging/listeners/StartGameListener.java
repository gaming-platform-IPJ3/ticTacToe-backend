package be.kdg.ipj3.tic_tac_toe.infrastructure.messaging.listeners;

import be.kdg.ipj3.tic_tac_toe.application.GameService;
import be.kdg.ipj3.tic_tac_toe.domain.events.GameStartEvent;
import be.kdg.ipj3.tic_tac_toe.domain.player.Player;
import be.kdg.ipj3.tic_tac_toe.domain.player.PlayerId;
import be.kdg.ipj3.tic_tac_toe.infrastructure.messaging.config.RabbitMQTopology;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
@Slf4j
@Component
public class StartGameListener {
    private final RabbitMQTopology rabbitMQTopology;
    private final GameService gameService;

    public StartGameListener(RabbitMQTopology rabbitMQTopology, GameService gameService) {
        this.rabbitMQTopology = rabbitMQTopology;
        this.gameService = gameService;
    }

    @RabbitListener(queues = RabbitMQTopology.TIC_TAC_TOE_START_QUEUE)
    public void gameStartEvent(GameStartEvent event) {
       // log.info("Received GameStarted event");

        gameService.createGame(new Player(new PlayerId(event.playerId())));
    }
}
