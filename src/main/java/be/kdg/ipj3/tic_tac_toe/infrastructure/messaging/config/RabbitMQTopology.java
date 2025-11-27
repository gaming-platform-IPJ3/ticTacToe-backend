package be.kdg.ipj3.tic_tac_toe.infrastructure.messaging.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQTopology {
    // Exchange names
        public static final String GAME_EVENTS_EXCHANGE = "game-events";

        public static final String TIC_TAC_TOE_START_QUEUE = "tictactoe.game-start";
        public static final String TIC_TAC_TOE_START_ROUTING = "tictactoe.game.start";

        @Bean
        TopicExchange gameEventsExchange() {
            return new TopicExchange(GAME_EVENTS_EXCHANGE);
        }

        @Bean
        Queue ticTacToeStartQueue() {
            return new Queue(TIC_TAC_TOE_START_QUEUE, true);
        }

        @Bean
        Binding ticTacToeStartBinding(Queue ticTacToeStartQueue,
                                      TopicExchange gameEventsExchange) {
            return BindingBuilder
                    .bind(ticTacToeStartQueue)
                    .to(gameEventsExchange)
                    .with(TIC_TAC_TOE_START_ROUTING);
        }
}