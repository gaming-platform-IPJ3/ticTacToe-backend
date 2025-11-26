package be.kdg.ipj3.tic_tac_toe.infrastructure.messaging.publishers;

import be.kdg.ipj3.tic_tac_toe.domain.events.GameStartEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class GameStartPublisher {

    private static final Logger log = LoggerFactory.getLogger(GameStartPublisher.class);

    private final RabbitTemplate rabbitTemplate;

    public GameStartPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishStartGame(GameStartEvent startEvent){
        log.info("game met id {} started",startEvent.gameId());
    }
}
